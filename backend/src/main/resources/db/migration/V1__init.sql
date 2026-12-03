-- V1: schema inicial MediLink MX (MySQL 8)

CREATE TABLE tenant (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    nombre VARCHAR(200) NOT NULL,
    rfc VARCHAR(20) UNIQUE,
    logo_url VARCHAR(500),
    plan VARCHAR(50),
    modulos_activos TEXT,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sucursal (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    tenant_id CHAR(36) NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    direccion VARCHAR(500),
    FOREIGN KEY (tenant_id) REFERENCES tenant(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_sucursal_tenant ON sucursal(tenant_id);

CREATE TABLE usuario (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    tenant_id CHAR(36) NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    correo VARCHAR(200) NOT NULL,
    password_hash VARCHAR(200) NOT NULL,
    rol VARCHAR(30) NOT NULL,
    cedula VARCHAR(50),
    two_fa_enabled BOOLEAN DEFAULT FALSE,
    two_fa_secret VARCHAR(100),
    failed_attempts INT DEFAULT 0,
    locked_until DATETIME(6),
    activo BOOLEAN DEFAULT TRUE,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    UNIQUE (tenant_id, correo),
    FOREIGN KEY (tenant_id) REFERENCES tenant(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_usuario_tenant ON usuario(tenant_id);

CREATE TABLE paciente (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    tenant_id CHAR(36) NOT NULL,
    curp VARCHAR(18) UNIQUE,
    nombre VARCHAR(200) NOT NULL,
    apellido_paterno VARCHAR(200),
    apellido_materno VARCHAR(200),
    fecha_nacimiento DATE,
    sexo VARCHAR(10),
    telefono VARCHAR(30),
    correo VARCHAR(200),
    direccion VARCHAR(500),
    tipo_sangre VARCHAR(5),
    alergias TEXT,
    medicamentos_actuales TEXT,
    consentimiento_id CHAR(36),
    activo BOOLEAN DEFAULT TRUE,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (tenant_id) REFERENCES tenant(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_paciente_tenant ON paciente(tenant_id);

CREATE TABLE expediente (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    tenant_id CHAR(36) NOT NULL,
    paciente_id CHAR(36) NOT NULL,
    fecha_apertura DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    fecha_cierre DATETIME(6),
    activo BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (tenant_id) REFERENCES tenant(id),
    FOREIGN KEY (paciente_id) REFERENCES paciente(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_expediente_tenant ON expediente(tenant_id);
CREATE INDEX idx_expediente_paciente ON expediente(paciente_id);

CREATE TABLE nota_clinica (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    tenant_id CHAR(36) NOT NULL,
    expediente_id CHAR(36) NOT NULL,
    version INT NOT NULL DEFAULT 1,
    version_previa_id CHAR(36),
    autor_id CHAR(36) NOT NULL,
    motivo_consulta TEXT,
    antecedentes TEXT,
    exploracion TEXT,
    diagnostico TEXT,
    plan TEXT,
    tratamiento TEXT,
    firmada BOOLEAN DEFAULT FALSE,
    firmada_en DATETIME(6),
    activo BOOLEAN DEFAULT TRUE,
    motivo_baja TEXT,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (tenant_id) REFERENCES tenant(id),
    FOREIGN KEY (expediente_id) REFERENCES expediente(id),
    FOREIGN KEY (autor_id) REFERENCES usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_nota_tenant ON nota_clinica(tenant_id);

CREATE TABLE signo_vital (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    tenant_id CHAR(36) NOT NULL,
    expediente_id CHAR(36) NOT NULL,
    nota_id CHAR(36),
    temperatura DOUBLE,
    presion_sistolica INT,
    presion_diastolica INT,
    frecuencia_cardiaca INT,
    frecuencia_respiratoria INT,
    saturacion_o2 DOUBLE,
    peso DOUBLE,
    talla DOUBLE,
    imc DOUBLE,
    tomado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    tomado_por CHAR(36) NOT NULL,
    FOREIGN KEY (tenant_id) REFERENCES tenant(id),
    FOREIGN KEY (expediente_id) REFERENCES expediente(id),
    FOREIGN KEY (nota_id) REFERENCES nota_clinica(id),
    FOREIGN KEY (tomado_por) REFERENCES usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_sv_tenant ON signo_vital(tenant_id);

CREATE TABLE diagnostico (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    tenant_id CHAR(36) NOT NULL,
    nota_id CHAR(36) NOT NULL,
    codigo_cie10 VARCHAR(20),
    codigo_snomed VARCHAR(30),
    descripcion TEXT,
    tipo VARCHAR(20),
    FOREIGN KEY (tenant_id) REFERENCES tenant(id),
    FOREIGN KEY (nota_id) REFERENCES nota_clinica(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_diag_tenant ON diagnostico(tenant_id);

CREATE TABLE receta (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    tenant_id CHAR(36) NOT NULL,
    nota_id CHAR(36) NOT NULL,
    folio VARCHAR(50) UNIQUE,
    medicamentos TEXT,
    vigencia DATETIME(6),
    emitido_por CHAR(36),
    activo BOOLEAN DEFAULT TRUE,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (tenant_id) REFERENCES tenant(id),
    FOREIGN KEY (nota_id) REFERENCES nota_clinica(id),
    FOREIGN KEY (emitido_por) REFERENCES usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_receta_tenant ON receta(tenant_id);

CREATE TABLE adjunto (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    tenant_id CHAR(36) NOT NULL,
    nota_id CHAR(36),
    tipo VARCHAR(50),
    nombre_archivo VARCHAR(300),
    ruta_cifrada VARCHAR(500),
    hash_integridad VARCHAR(128),
    tamanio BIGINT,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (tenant_id) REFERENCES tenant(id),
    FOREIGN KEY (nota_id) REFERENCES nota_clinica(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_adjunto_tenant ON adjunto(tenant_id);

CREATE TABLE pasaporte (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    tenant_origen CHAR(36) NOT NULL,
    tenant_destino CHAR(36),
    paciente_id CHAR(36) NOT NULL,
    codigo_hash VARCHAR(128) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    expira_en DATETIME(6) NOT NULL,
    consumido_en DATETIME(6),
    confirmado_en DATETIME(6),
    consumido_por_usuario CHAR(36),
    payload_fhir TEXT,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (tenant_origen) REFERENCES tenant(id),
    FOREIGN KEY (tenant_destino) REFERENCES tenant(id),
    FOREIGN KEY (paciente_id) REFERENCES paciente(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_pasaporte_origen ON pasaporte(tenant_origen);

CREATE TABLE consentimiento (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    tenant_id CHAR(36) NOT NULL,
    paciente_id CHAR(36) NOT NULL,
    tipo VARCHAR(30),
    version_aviso VARCHAR(30),
    fecha_aceptacion DATETIME(6),
    activo BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (tenant_id) REFERENCES tenant(id),
    FOREIGN KEY (paciente_id) REFERENCES paciente(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_consent_tenant ON consentimiento(tenant_id);

CREATE TABLE bitacora_auditoria (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    tenant_id CHAR(36),
    usuario_id CHAR(36),
    accion VARCHAR(30) NOT NULL,
    recurso VARCHAR(50) NOT NULL,
    recurso_id VARCHAR(100),
    ip VARCHAR(60),
    user_agent VARCHAR(300),
    detalle TEXT,
    timestamp DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (tenant_id) REFERENCES tenant(id),
    FOREIGN KEY (usuario_id) REFERENCES usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_audit_tenant ON bitacora_auditoria(tenant_id);
CREATE INDEX idx_audit_ts ON bitacora_auditoria(timestamp);

CREATE TABLE plan_suscripcion (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    nombre VARCHAR(100) NOT NULL,
    max_medicos INT,
    modulos TEXT,
    precio_mensual DOUBLE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE suscripcion_tenant (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    tenant_id CHAR(36) NOT NULL,
    plan_id CHAR(36),
    estado VARCHAR(20),
    inicio DATETIME(6),
    fin DATETIME(6),
    consumo_mensual DOUBLE,
    FOREIGN KEY (tenant_id) REFERENCES tenant(id),
    FOREIGN KEY (plan_id) REFERENCES plan_suscripcion(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
