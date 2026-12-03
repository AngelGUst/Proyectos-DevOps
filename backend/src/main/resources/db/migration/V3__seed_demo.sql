-- V3: datos de demostración (tenant clínica + usuarios por rol)
INSERT INTO tenant (id, nombre, rfc, plan, modulos_activos, estado)
VALUES ('11111111-1111-1111-1111-111111111111','Clínica Santa Fe (Demo)','CSF000000','PROFESIONAL','ECE,PASAPORTE,AUDITORIA,REPORTES','ACTIVO');

-- Usuarios de prueba (contraseña: Admin123!)
INSERT INTO usuario (id, tenant_id, nombre, correo, password_hash, rol, cedula, activo) VALUES
 ('22222222-2222-2222-2222-222222222222','11111111-1111-1111-1111-111111111111','Dra. Ana Morales','medico@demo.mx','$2a$10$pJh31kH2Wt60nwuQSyf1Nu9EVXJH3hzwztV0A9CMTZDF7YzojIO6y','MEDICO','1234567',TRUE),
 ('33333333-3333-3333-3333-333333333333','11111111-1111-1111-1111-111111111111','Enf. Luis Ríos','enfermeria@demo.mx','$2a$10$pJh31kH2Wt60nwuQSyf1Nu9EVXJH3hzwztV0A9CMTZDF7YzojIO6y','ENFERMERIA',NULL,TRUE),
 ('44444444-4444-4444-4444-444444444444','11111111-1111-1111-1111-111111111111','Recep. Carla Vega','recepcion@demo.mx','$2a$10$pJh31kH2Wt60nwuQSyf1Nu9EVXJH3hzwztV0A9CMTZDF7YzojIO6y','RECEPCION',NULL,TRUE),
 ('55555555-5555-5555-5555-555555555555','11111111-1111-1111-1111-111111111111','Admin. Jorge Díaz','admin@demo.mx','$2a$10$pJh31kH2Wt60nwuQSyf1Nu9EVXJH3hzwztV0A9CMTZDF7YzojIO6y','ADMIN_CLINICA',NULL,TRUE),
 ('66666666-6666-6666-6666-666666666666','11111111-1111-1111-1111-111111111111','Auditor Externo','auditor@demo.mx','$2a$10$pJh31kH2Wt60nwuQSyf1Nu9EVXJH3hzwztV0A9CMTZDF7YzojIO6y','AUDITOR',NULL,TRUE);

-- Paciente de ejemplo
INSERT INTO paciente (id, tenant_id, curp, nombre, apellido_paterno, apellido_materno, fecha_nacimiento, sexo, telefono, tipo_sangre, alergias, medicamentos_actuales)
VALUES ('77777777-7777-7777-7777-777777777777','11111111-1111-1111-1111-111111111111','RUCL900101HDFZRR05','Carlos','Ruiz','López','1990-01-01','M','5559876543','O+','Penicilina','Ninguno');

INSERT INTO expediente (tenant_id, paciente_id) VALUES ('11111111-1111-1111-1111-111111111111','77777777-7777-7777-7777-777777777777');
