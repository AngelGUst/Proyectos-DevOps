-- V2: seed
INSERT INTO tenant (id, nombre, rfc, plan, modulos_activos, estado)
VALUES ('00000000-0000-0000-0000-000000000001','MediLink MX (Plataforma)','MLX000000','ENTERPRISE','ALL','ACTIVO');

INSERT INTO plan_suscripcion (nombre, max_medicos, modulos, precio_mensual) VALUES
 ('Básico', 1, 'ECE', 999.0),
 ('Profesional', 5, 'ECE,PASAPORTE,AUDITORIA', 2499.0),
 ('Empresarial', 10, 'ECE,PASAPORTE,AUDITORIA,REPORTES,FHIR', 4999.0);

-- super admin user (password: Admin123!)
INSERT INTO usuario (id, tenant_id, nombre, correo, password_hash, rol, activo)
VALUES ('00000000-0000-0000-0000-000000000002','00000000-0000-0000-0000-000000000001','Super Admin','admin@medilink.mx',
 '$2a$10$pJh31kH2Wt60nwuQSyf1Nu9EVXJH3hzwztV0A9CMTZDF7YzojIO6y', 'SUPER_ADMIN', TRUE);
