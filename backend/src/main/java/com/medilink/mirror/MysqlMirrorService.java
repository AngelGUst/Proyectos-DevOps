package com.medilink.mirror;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

/**
 * Replica los datos de PostgreSQL (base principal) hacia MySQL (segunda base).
 * - Crea en MySQL las tablas equivalentes leyendo los metadatos de PostgreSQL.
 * - Cada ciclo hace upsert (REPLACE) de todas las filas y borra las que ya no existen.
 * Se activa con mirror.mysql.enabled=true.
 */
@Service
@ConditionalOnProperty(name = "mirror.mysql.enabled", havingValue = "true")
public class MysqlMirrorService {
    private static final Logger log = LoggerFactory.getLogger(MysqlMirrorService.class);
    private static final Set<String> SKIP = Set.of("flyway_schema_history");

    private final DataSource pg;
    private final HikariDataSource mysql;
    private final Set<String> created = new HashSet<>();

    public MysqlMirrorService(DataSource pg,
                              @Value("${mirror.mysql.url}") String url,
                              @Value("${mirror.mysql.user}") String user,
                              @Value("${mirror.mysql.password}") String pass) {
        this.pg = pg;
        this.mysql = new HikariDataSource();
        mysql.setJdbcUrl(url);
        mysql.setUsername(user);
        mysql.setPassword(pass);
        mysql.setMaximumPoolSize(2);
        mysql.setPoolName("mysql-mirror");
        mysql.setInitializationFailTimeout(-1); // no tumba la app si MySQL aún no está listo
    }

    @PreDestroy
    void close() { mysql.close(); }

    @Scheduled(initialDelayString = "${mirror.mysql.initial-delay-ms:30000}",
               fixedDelayString = "${mirror.mysql.interval-ms:15000}")
    public void sync() {
        try (Connection src = pg.getConnection(); Connection dst = mysql.getConnection()) {
            for (String table : listTables(src)) {
                try { syncTable(src, dst, table); }
                catch (Exception e) { log.warn("Espejo MySQL: error en tabla {}: {}", table, e.getMessage()); }
            }
        } catch (Exception e) {
            log.warn("Espejo MySQL no disponible: {}", e.getMessage());
        }
    }

    private List<String> listTables(Connection c) throws SQLException {
        List<String> out = new ArrayList<>();
        try (ResultSet rs = c.getMetaData().getTables(null, "public", "%", new String[]{"TABLE"})) {
            while (rs.next()) {
                String t = rs.getString("TABLE_NAME");
                if (!SKIP.contains(t)) out.add(t);
            }
        }
        return out;
    }

    private record Col(String name, String mysqlType) {}

    private void syncTable(Connection src, Connection dst, String table) throws SQLException {
        List<Col> cols = new ArrayList<>();
        try (ResultSet rs = src.getMetaData().getColumns(null, "public", table, "%")) {
            while (rs.next()) cols.add(new Col(rs.getString("COLUMN_NAME"), mapType(rs.getString("TYPE_NAME"), rs.getInt("COLUMN_SIZE"))));
        }
        List<String> pk = new ArrayList<>();
        try (ResultSet rs = src.getMetaData().getPrimaryKeys(null, "public", table)) {
            while (rs.next()) pk.add(rs.getString("COLUMN_NAME"));
        }
        if (cols.isEmpty()) return;

        if (!created.contains(table)) { createTable(dst, table, cols, pk); created.add(table); }

        String colList = String.join(",", cols.stream().map(c -> "`" + c.name() + "`").toList());
        String marks = String.join(",", Collections.nCopies(cols.size(), "?"));
        String upsert = "REPLACE INTO `" + table + "` (" + colList + ") VALUES (" + marks + ")";

        Set<String> keysSeen = new HashSet<>();
        dst.setAutoCommit(false);
        try (Statement st = src.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM \"" + table + "\"");
             PreparedStatement ps = dst.prepareStatement(upsert)) {
            int n = 0;
            while (rs.next()) {
                StringBuilder key = new StringBuilder();
                for (int i = 0; i < cols.size(); i++) {
                    Object v = rs.getObject(i + 1);
                    if (v instanceof java.time.OffsetDateTime odt) v = Timestamp.from(odt.toInstant());
                    else if (v instanceof java.util.UUID u) v = u.toString();
                    else if (v instanceof java.sql.Array) v = String.valueOf(v);
                    ps.setObject(i + 1, v);
                    if (pk.contains(cols.get(i).name())) key.append(v).append('|');
                }
                if (!pk.isEmpty()) keysSeen.add(key.toString());
                ps.addBatch();
                if (++n % 500 == 0) ps.executeBatch();
            }
            ps.executeBatch();
        }
        // Borrar en MySQL filas eliminadas en PostgreSQL (solo tablas con PK simple)
        if (pk.size() == 1) deleteMissing(dst, table, pk.get(0), keysSeen);
        dst.commit();
        dst.setAutoCommit(true);
    }

    private void deleteMissing(Connection dst, String table, String pkCol, Set<String> keysSeen) throws SQLException {
        List<String> toDelete = new ArrayList<>();
        try (Statement st = dst.createStatement();
             ResultSet rs = st.executeQuery("SELECT `" + pkCol + "` FROM `" + table + "`")) {
            while (rs.next()) {
                String k = rs.getObject(1) + "|";
                if (!keysSeen.contains(k)) toDelete.add(rs.getString(1));
            }
        }
        if (toDelete.isEmpty()) return;
        try (PreparedStatement ps = dst.prepareStatement("DELETE FROM `" + table + "` WHERE `" + pkCol + "`=?")) {
            for (String id : toDelete) { ps.setString(1, id); ps.addBatch(); }
            ps.executeBatch();
        }
    }

    private void createTable(Connection dst, String table, List<Col> cols, List<String> pk) throws SQLException {
        StringBuilder sb = new StringBuilder("CREATE TABLE IF NOT EXISTS `" + table + "` (");
        for (Col c : cols) sb.append('`').append(c.name()).append("` ").append(c.mysqlType()).append(',');
        if (!pk.isEmpty()) sb.append("PRIMARY KEY (").append(String.join(",", pk.stream().map(p -> "`" + p + "`").toList())).append(')');
        else sb.setLength(sb.length() - 1);
        sb.append(") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        try (Statement st = dst.createStatement()) { st.execute(sb.toString()); }
        log.info("Espejo MySQL: tabla {} lista", table);
    }

    private String mapType(String pgType, int size) {
        return switch (pgType.toLowerCase()) {
            case "uuid" -> "CHAR(36)";
            case "varchar" -> "VARCHAR(" + Math.min(Math.max(size, 1), 1000) + ")";
            case "text" -> "LONGTEXT";
            case "bool", "boolean" -> "TINYINT(1)";
            case "int2", "int4", "serial" -> "INT";
            case "int8", "bigserial" -> "BIGINT";
            case "float4", "float8", "numeric" -> "DOUBLE";
            case "date" -> "DATE";
            case "timestamptz", "timestamp" -> "DATETIME(6)";
            case "bytea" -> "LONGBLOB";
            default -> "LONGTEXT";
        };
    }
}
