-- V4: datos de demostración ampliados para que la plataforma no se vea vacía.
-- Todo es ficticio. Contraseña de todos los usuarios nuevos: Admin123!
-- Las fechas son relativas a NOW() para que la información siempre se vea reciente.

-- =====================================================================
-- Tenants adicionales (se ven en Administración)
-- =====================================================================
INSERT INTO tenant (id, nombre, rfc, plan, modulos_activos, estado, creado_en) VALUES
 ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1','Hospital del Norte (Demo)','HDN000000','EMPRESARIAL','ECE,PASAPORTE,AUDITORIA,REPORTES,FHIR','ACTIVO', NOW() - INTERVAL 120 DAY),
 ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2','Consultorio Dr. Pérez (Demo)','CDP000000','BASICO','ECE','ACTIVO', NOW() - INTERVAL 45 DAY),
 ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa3','Centro Médico del Bajío (Demo)','CMB000000','PROFESIONAL','ECE,PASAPORTE,AUDITORIA','SUSPENDIDO', NOW() - INTERVAL 200 DAY);

-- Suscripciones
INSERT INTO suscripcion_tenant (tenant_id, plan_id, estado, inicio, fin, consumo_mensual)
SELECT '11111111-1111-1111-1111-111111111111', id, 'ACTIVA', NOW() - INTERVAL 90 DAY, NOW() + INTERVAL 275 DAY, 2499.0 FROM plan_suscripcion WHERE nombre = 'Profesional';
INSERT INTO suscripcion_tenant (tenant_id, plan_id, estado, inicio, fin, consumo_mensual)
SELECT 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', id, 'ACTIVA', NOW() - INTERVAL 120 DAY, NOW() + INTERVAL 245 DAY, 4999.0 FROM plan_suscripcion WHERE nombre = 'Empresarial';
INSERT INTO suscripcion_tenant (tenant_id, plan_id, estado, inicio, fin, consumo_mensual)
SELECT 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2', id, 'ACTIVA', NOW() - INTERVAL 45 DAY, NOW() + INTERVAL 320 DAY, 999.0 FROM plan_suscripcion WHERE nombre = 'Básico';
INSERT INTO suscripcion_tenant (tenant_id, plan_id, estado, inicio, fin, consumo_mensual)
SELECT 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa3', id, 'VENCIDA', NOW() - INTERVAL 200 DAY, NOW() - INTERVAL 10 DAY, 0.0 FROM plan_suscripcion WHERE nombre = 'Profesional';

-- Sucursales
INSERT INTO sucursal (tenant_id, nombre, direccion) VALUES
 ('11111111-1111-1111-1111-111111111111','Santa Fe - Matriz','Av. Vasco de Quiroga 3800, Santa Fe, CDMX'),
 ('11111111-1111-1111-1111-111111111111','Santa Fe - Polanco','Av. Presidente Masaryk 220, Polanco, CDMX'),
 ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1','Hospital del Norte - Torre A','Av. Constitución 1500, Centro, Monterrey, N.L.'),
 ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2','Consultorio Pérez','Calle Hidalgo 45, Centro, Querétaro, Qro.');

-- =====================================================================
-- Usuarios adicionales
-- =====================================================================
INSERT INTO usuario (id, tenant_id, nombre, correo, password_hash, rol, cedula, activo, creado_en) VALUES
 -- Clínica Santa Fe
 ('ab000000-0000-0000-0000-000000000001','11111111-1111-1111-1111-111111111111','Dr. Ricardo Salinas','pediatria@demo.mx','$2a$10$pJh31kH2Wt60nwuQSyf1Nu9EVXJH3hzwztV0A9CMTZDF7YzojIO6y','MEDICO','7654321',TRUE, NOW() - INTERVAL 80 DAY),
 ('ab000000-0000-0000-0000-000000000002','11111111-1111-1111-1111-111111111111','Dra. Paola Treviño','ginecologia@demo.mx','$2a$10$pJh31kH2Wt60nwuQSyf1Nu9EVXJH3hzwztV0A9CMTZDF7YzojIO6y','MEDICO','4567890',TRUE, NOW() - INTERVAL 70 DAY),
 -- Hospital del Norte
 ('ab000000-0000-0000-0000-000000000003','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1','Admin. Hospital del Norte','admin@hnorte.mx','$2a$10$pJh31kH2Wt60nwuQSyf1Nu9EVXJH3hzwztV0A9CMTZDF7YzojIO6y','ADMIN_CLINICA',NULL,TRUE, NOW() - INTERVAL 120 DAY),
 ('ab000000-0000-0000-0000-000000000004','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1','Dr. Héctor Garza','medico@hnorte.mx','$2a$10$pJh31kH2Wt60nwuQSyf1Nu9EVXJH3hzwztV0A9CMTZDF7YzojIO6y','MEDICO','2345678',TRUE, NOW() - INTERVAL 118 DAY),
 -- Consultorio Dr. Pérez
 ('ab000000-0000-0000-0000-000000000005','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2','Dr. Manuel Pérez','medico@consultorioperez.mx','$2a$10$pJh31kH2Wt60nwuQSyf1Nu9EVXJH3hzwztV0A9CMTZDF7YzojIO6y','MEDICO','3456789',TRUE, NOW() - INTERVAL 45 DAY);

-- =====================================================================
-- Pacientes (Clínica Santa Fe)
-- =====================================================================
INSERT INTO paciente (id, tenant_id, curp, nombre, apellido_paterno, apellido_materno, fecha_nacimiento, sexo, telefono, correo, direccion, tipo_sangre, alergias, medicamentos_actuales, creado_en) VALUES
 ('a1000000-0000-0000-0000-000000000001','11111111-1111-1111-1111-111111111111','GOHM850314MDFNRR01','María Fernanda','González','Hernández','1985-03-14','F','5551234501','mfgonzalez@correo.mx','Col. Del Valle, CDMX','A+','Ninguna conocida','Levotiroxina 50 mcg c/24h', NOW() - INTERVAL 85 DAY),
 ('a1000000-0000-0000-0000-000000000002','11111111-1111-1111-1111-111111111111','MAPJ720722HDFRRS02','José Luis','Martínez','Pérez','1972-07-22','M','5551234502','jlmartinez@correo.mx','Col. Narvarte, CDMX','O+','Sulfonamidas','Metformina 850 mg c/12h, Losartán 50 mg c/24h', NOW() - INTERVAL 80 DAY),
 ('a1000000-0000-0000-0000-000000000003','11111111-1111-1111-1111-111111111111','RATG581105MDFMRD03','Guadalupe','Ramírez','Torres','1958-11-05','F','5551234503',NULL,'Col. Roma Norte, CDMX','B+','Ninguna conocida','Enalapril 10 mg c/12h', NOW() - INTERVAL 76 DAY),
 ('a1000000-0000-0000-0000-000000000004','11111111-1111-1111-1111-111111111111','SACD010228HDFNRG04','Diego Alejandro','Sánchez','Cruz','2001-02-28','M','5551234504','diego.sanchez@correo.mx','Col. Coyoacán, CDMX','O-','Ninguna conocida','Ninguno', NOW() - INTERVAL 60 DAY),
 ('a1000000-0000-0000-0000-000000000005','11111111-1111-1111-1111-111111111111','JIFS950910MDFMLF05','Sofía','Jiménez','Flores','1995-09-10','F','5551234505','sofia.jf@correo.mx','Col. Condesa, CDMX','A-','Ácido acetilsalicílico','Anticonceptivo oral combinado', NOW() - INTERVAL 55 DAY),
 ('a1000000-0000-0000-0000-000000000006','11111111-1111-1111-1111-111111111111','HERM680417HDFRYG06','Miguel Ángel','Hernández','Reyes','1968-04-17','M','5551234506',NULL,'Col. Escandón, CDMX','AB+','Mariscos','Atorvastatina 20 mg c/24h', NOW() - INTERVAL 50 DAY),
 ('a1000000-0000-0000-0000-000000000007','11111111-1111-1111-1111-111111111111','CAMV150603MDFSRL07','Valentina','Castillo','Morales','2015-06-03','F','5551234507','tutor.castillo@correo.mx','Col. San Ángel, CDMX','O+','Ninguna conocida','Ninguno', NOW() - INTERVAL 42 DAY),
 ('a1000000-0000-0000-0000-000000000008','11111111-1111-1111-1111-111111111111','VAMR801225HDFZNB08','Roberto Carlos','Vázquez','Mendoza','1980-12-25','M','5551234508','rvazquez@correo.mx','Col. Portales, CDMX','A+','Penicilina','Ninguno', NOW() - INTERVAL 35 DAY),
 ('a1000000-0000-0000-0000-000000000009','11111111-1111-1111-1111-111111111111','LOGA900808MDFPTN09','Ana Patricia','López','Gutiérrez','1990-08-08','F','5551234509','ana.lopez@correo.mx','Col. Lindavista, CDMX','O+','Látex','Ácido fólico 0.4 mg c/24h, hierro', NOW() - INTERVAL 28 DAY),
 ('a1000000-0000-0000-0000-000000000010','11111111-1111-1111-1111-111111111111','ORNF630130HDFRVR10','Fernando','Ortiz','Navarro','1963-01-30','M','5551234510',NULL,'Col. Tlalpan Centro, CDMX','B-','Ninguna conocida','Salbutamol inhalado PRN, Tiotropio 18 mcg c/24h', NOW() - INTERVAL 20 DAY),
 ('a1000000-0000-0000-0000-000000000011','11111111-1111-1111-1111-111111111111','ROAL780519MDFMGC11','Lucía','Romero','Aguilar','1978-05-19','F','5551234511','lucia.romero@correo.mx','Col. Mixcoac, CDMX','A+','Ibuprofeno','Sertralina 50 mg c/24h', NOW() - INTERVAL 12 DAY),
 ('a1000000-0000-0000-0000-000000000012','11111111-1111-1111-1111-111111111111','MESJ991011HDFDLV12','Javier','Medina','Silva','1999-10-11','M','5551234512','javier.medina@correo.mx','Col. Azcapotzalco, CDMX','O+','Ninguna conocida','Ninguno', NOW() - INTERVAL 5 DAY);

-- Pacientes de otros tenants (demuestran el aislamiento multi-tenant)
INSERT INTO paciente (id, tenant_id, curp, nombre, apellido_paterno, apellido_materno, fecha_nacimiento, sexo, telefono, tipo_sangre, alergias, medicamentos_actuales, creado_en) VALUES
 ('a2000000-0000-0000-0000-000000000001','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1','GACE750312HNLRRD01','Eduardo','Garza','Cantú','1975-03-12','M','8181234501','A+','Ninguna conocida','Metoprolol 50 mg c/12h', NOW() - INTERVAL 100 DAY),
 ('a2000000-0000-0000-0000-000000000002','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1','TRVM880621MNLRLR02','Mariana','Treviño','Villarreal','1988-06-21','F','8181234502','O+','Ninguna conocida','Ninguno', NOW() - INTERVAL 90 DAY),
 ('a2000000-0000-0000-0000-000000000003','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1','SADR600909HNLLLB03','Roberto','Salinas','Delgado','1960-09-09','M','8181234503','B+','Penicilina','Insulina glargina 20 UI c/24h', NOW() - INTERVAL 70 DAY),
 ('a3000000-0000-0000-0000-000000000001','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2','PERL920415MQTRMR01','Laura','Pérez','Ramos','1992-04-15','F','4421234501','A+','Ninguna conocida','Ninguno', NOW() - INTERVAL 40 DAY),
 ('a3000000-0000-0000-0000-000000000002','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2','MORA700101HQTRLN02','Antonio','Morales','Ruiz','1970-01-01','M','4421234502','O+','Ninguna conocida','Omeprazol 20 mg c/24h', NOW() - INTERVAL 30 DAY);

-- Expedientes (uno por paciente)
INSERT INTO expediente (id, tenant_id, paciente_id, fecha_apertura)
SELECT CONCAT('b', SUBSTRING(id, 2)), tenant_id, id, creado_en FROM paciente WHERE id LIKE 'a_000000-%';

-- Consentimientos de privacidad (LFPDPPP)
INSERT INTO consentimiento (tenant_id, paciente_id, tipo, version_aviso, fecha_aceptacion)
SELECT tenant_id, id, 'AVISO_PRIVACIDAD', 'v1.0', creado_en FROM paciente WHERE id LIKE 'a_000000-%';
INSERT INTO consentimiento (tenant_id, paciente_id, tipo, version_aviso, fecha_aceptacion)
SELECT tenant_id, id, 'PASAPORTE_CLINICO', 'v1.0', creado_en + INTERVAL 1 HOUR FROM paciente
WHERE id IN ('a1000000-0000-0000-0000-000000000002','a1000000-0000-0000-0000-000000000006','a1000000-0000-0000-0000-000000000010');

-- Completar el paciente de V3 (Carlos Ruiz)
UPDATE paciente SET correo = 'carlos.ruiz@correo.mx', direccion = 'Col. Santa Fe, CDMX', creado_en = NOW() - INTERVAL 90 DAY
WHERE id = '77777777-7777-7777-7777-777777777777';
SET @exp_carlos = (SELECT id FROM expediente WHERE paciente_id = '77777777-7777-7777-7777-777777777777' LIMIT 1);

-- =====================================================================
-- Notas clínicas (NOM-004). Versiones consecutivas por expediente.
-- Autores: Dra. Ana Morales (2222...), Dr. Ricardo Salinas (ab..01), Dra. Paola Treviño (ab..02)
-- =====================================================================
INSERT INTO nota_clinica (id, tenant_id, expediente_id, version, version_previa_id, autor_id, motivo_consulta, antecedentes, exploracion, diagnostico, plan, tratamiento, firmada, firmada_en, creado_en) VALUES
 -- Carlos Ruiz
 ('c0000000-0000-0000-0000-000000000001','11111111-1111-1111-1111-111111111111',@exp_carlos,1,NULL,'22222222-2222-2222-2222-222222222222',
  'Dolor faríngeo y fiebre de 2 días de evolución.','Alergia a penicilina. Sin enfermedades crónicas.','Faringe hiperémica con exudado blanquecino, adenopatías cervicales dolorosas. T 38.4 °C.',
  'Faringoamigdalitis aguda (J03.9).','Hidratación, reposo, control en 5 días o antes si hay datos de alarma.','Azitromicina 500 mg c/24h por 3 días. Paracetamol 500 mg c/8h PRN fiebre.',TRUE, NOW() - INTERVAL 60 DAY, NOW() - INTERVAL 60 DAY),
 ('c0000000-0000-0000-0000-000000000002','11111111-1111-1111-1111-111111111111',@exp_carlos,2,'c0000000-0000-0000-0000-000000000001','22222222-2222-2222-2222-222222222222',
  'Revisión anual.','Faringoamigdalitis tratada hace 2 meses, resuelta.','Sin alteraciones. Peso estable.',
  'Paciente sano (Z00.0).','Laboratorios de rutina: BH, QS, perfil de lípidos.','Ninguno.',TRUE, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY),

 -- María Fernanda González: hipotiroidismo
 ('c0000000-0000-0000-0000-000000000003','11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000001',1,NULL,'22222222-2222-2222-2222-222222222222',
  'Control de hipotiroidismo.','Hipotiroidismo primario diagnosticado en 2019.','Tiroides no palpable, piel hidratada, reflejos normales.',
  'Hipotiroidismo no especificado (E03.9), compensado.','TSH de control en 3 meses.','Continuar levotiroxina 50 mcg en ayuno.',TRUE, NOW() - INTERVAL 84 DAY, NOW() - INTERVAL 84 DAY),

 -- José Luis Martínez: diabetes + hipertensión (3 consultas)
 ('c0000000-0000-0000-0000-000000000004','11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000002',1,NULL,'22222222-2222-2222-2222-222222222222',
  'Primera consulta. Poliuria y polidipsia.','Padre con DM2. Sedentarismo. Tabaquismo suspendido hace 5 años.','Obesidad grado I, acantosis nigricans en cuello. TA 150/95.',
  'Diabetes mellitus tipo 2 (E11.9). Hipertensión arterial esencial (I10).','HbA1c, perfil de lípidos, EGO. Plan nutricional y caminata 30 min diarios.','Metformina 850 mg c/12h. Losartán 50 mg c/24h.',TRUE, NOW() - INTERVAL 79 DAY, NOW() - INTERVAL 79 DAY),
 ('c0000000-0000-0000-0000-000000000005','11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000002',2,'c0000000-0000-0000-0000-000000000004','22222222-2222-2222-2222-222222222222',
  'Seguimiento DM2 / HAS.','HbA1c inicial 8.9 %. Buena adherencia.','TA 138/88. Pérdida de 2 kg.',
  'DM2 en control parcial (E11.9). HAS en mejoría (I10).','Reforzar dieta. Revisión de pies y fondo de ojo.','Sin cambios en la medicación.',TRUE, NOW() - INTERVAL 40 DAY, NOW() - INTERVAL 40 DAY),
 ('c0000000-0000-0000-0000-000000000006','11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000002',3,'c0000000-0000-0000-0000-000000000005','22222222-2222-2222-2222-222222222222',
  'Seguimiento trimestral.','HbA1c de control 7.1 %.','TA 128/82. Pies sin lesiones, sensibilidad conservada.',
  'DM2 controlada (E11.9). HAS controlada (I10).','Control en 3 meses con HbA1c.','Continuar metformina y losartán.',FALSE, NULL, NOW() - INTERVAL 2 DAY),

 -- Guadalupe Ramírez: HTA
 ('c0000000-0000-0000-0000-000000000007','11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000003',1,NULL,'22222222-2222-2222-2222-222222222222',
  'Cefalea occipital y mareo.','HAS de 10 años de evolución.','TA 165/100, FC 84. Sin focalización neurológica.',
  'Hipertensión arterial esencial descontrolada (I10).','Monitoreo domiciliario de TA, reducción de sodio.','Enalapril 10 mg c/12h. Se agrega amlodipino 5 mg c/24h.',TRUE, NOW() - INTERVAL 75 DAY, NOW() - INTERVAL 75 DAY),

 -- Sofía Jiménez: ginecología
 ('c0000000-0000-0000-0000-000000000008','11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000005',1,NULL,'ab000000-0000-0000-0000-000000000002',
  'Revisión ginecológica anual.','G0. Uso de anticonceptivo oral desde hace 2 años.','Exploración mamaria y pélvica sin alteraciones.',
  'Examen ginecológico general (Z01.4).','Citología cervical; resultado en 2 semanas.','Continuar anticonceptivo oral.',TRUE, NOW() - INTERVAL 30 DAY, NOW() - INTERVAL 30 DAY),

 -- Miguel Ángel Hernández: dislipidemia
 ('c0000000-0000-0000-0000-000000000009','11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000006',1,NULL,'22222222-2222-2222-2222-222222222222',
  'Resultados de laboratorio.','Colesterol total 268 mg/dL, LDL 175 mg/dL.','Xantelasmas bilaterales. TA 130/84.',
  'Hipercolesterolemia pura (E78.0).','Dieta baja en grasas saturadas, perfil de lípidos en 8 semanas.','Atorvastatina 20 mg c/24h por la noche.',TRUE, NOW() - INTERVAL 48 DAY, NOW() - INTERVAL 48 DAY),

 -- Valentina Castillo: pediatría
 ('c0000000-0000-0000-0000-000000000010','11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000007',1,NULL,'ab000000-0000-0000-0000-000000000001',
  'Control de niña sana.','Esquema de vacunación completo para la edad.','Peso y talla en percentil 50. Desarrollo psicomotor adecuado.',
  'Control de salud de rutina del niño (Z00.1).','Próxima revisión en 6 meses. Aplicar refuerzo de influenza.','Ninguno.',TRUE, NOW() - INTERVAL 40 DAY, NOW() - INTERVAL 40 DAY),

 -- Roberto Vázquez: lumbalgia
 ('c0000000-0000-0000-0000-000000000011','11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000008',1,NULL,'22222222-2222-2222-2222-222222222222',
  'Dolor lumbar tras cargar objeto pesado.','Trabaja en almacén. Alergia a penicilina.','Contractura paravertebral lumbar, Lasègue negativo.',
  'Lumbago no especificado (M54.5).','Compresas calientes, higiene de columna, incapacidad 3 días.','Naproxeno 250 mg c/12h por 5 días. Metocarbamol 500 mg c/8h por 5 días.',TRUE, NOW() - INTERVAL 33 DAY, NOW() - INTERVAL 33 DAY),

 -- Ana Patricia López: embarazo
 ('c0000000-0000-0000-0000-000000000012','11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000009',1,NULL,'ab000000-0000-0000-0000-000000000002',
  'Control prenatal, 12 semanas de gestación.','G2 P1. Embarazo previo sin complicaciones.','Fondo uterino acorde. FCF 152 lpm.',
  'Supervisión de embarazo normal (Z34.9).','USG del primer trimestre, BH, grupo y Rh, VDRL, EGO.','Ácido fólico 0.4 mg c/24h. Sulfato ferroso 200 mg c/24h.',TRUE, NOW() - INTERVAL 27 DAY, NOW() - INTERVAL 27 DAY),
 ('c0000000-0000-0000-0000-000000000013','11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000009',2,'c0000000-0000-0000-0000-000000000012','ab000000-0000-0000-0000-000000000002',
  'Control prenatal, 16 semanas.','Laboratorios del primer trimestre normales.','TA 110/70. FCF 148 lpm.',
  'Supervisión de embarazo normal (Z34.9).','Control mensual.','Continuar suplementos.',TRUE, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY),

 -- Fernando Ortiz: EPOC
 ('c0000000-0000-0000-0000-000000000014','11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000010',1,NULL,'22222222-2222-2222-2222-222222222222',
  'Disnea de medianos esfuerzos y tos productiva.','Tabaquismo de 30 paquetes-año, suspendido hace 3 años.','Sibilancias espiratorias bilaterales, SpO2 92 %.',
  'Enfermedad pulmonar obstructiva crónica (J44.9).','Espirometría, vacuna neumocócica, rehabilitación pulmonar.','Tiotropio 18 mcg c/24h. Salbutamol inhalado PRN.',TRUE, NOW() - INTERVAL 19 DAY, NOW() - INTERVAL 19 DAY),

 -- Lucía Romero: ansiedad
 ('c0000000-0000-0000-0000-000000000015','11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000011',1,NULL,'22222222-2222-2222-2222-222222222222',
  'Insomnio y preocupación constante.','Episodio depresivo en 2020, tratado.','Ansiosa, orientada, sin ideación suicida.',
  'Trastorno de ansiedad generalizada (F41.1).','Referencia a psicoterapia. Higiene del sueño.','Sertralina 50 mg c/24h.',TRUE, NOW() - INTERVAL 11 DAY, NOW() - INTERVAL 11 DAY),

 -- Javier Medina: gastroenteritis
 ('c0000000-0000-0000-0000-000000000016','11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000012',1,NULL,'22222222-2222-2222-2222-222222222222',
  'Evacuaciones líquidas y vómito desde ayer.','Ingesta de alimentos en la calle.','Mucosas semihidratadas, abdomen con peristalsis aumentada.',
  'Gastroenteritis infecciosa (A09.9).','Hidratación oral, dieta blanda, datos de alarma.','Suero oral a libre demanda. Paracetamol 500 mg c/8h PRN.',FALSE, NULL, NOW() - INTERVAL 4 HOUR),

 -- Hospital del Norte
 ('c0000000-0000-0000-0000-000000000017','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1','b2000000-0000-0000-0000-000000000001',1,NULL,'ab000000-0000-0000-0000-000000000004',
  'Palpitaciones.','Cardiopatía isquémica, stent en 2021.','Ritmo regular, FC 72.',
  'Cardiopatía isquémica crónica (I25.9).','ECG y ecocardiograma de control.','Continuar metoprolol.',TRUE, NOW() - INTERVAL 50 DAY, NOW() - INTERVAL 50 DAY),
 ('c0000000-0000-0000-0000-000000000018','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1','b2000000-0000-0000-0000-000000000003',1,NULL,'ab000000-0000-0000-0000-000000000004',
  'Control de diabetes insulinodependiente.','DM2 de 20 años con insulina.','Glucosa capilar 182 mg/dL.',
  'Diabetes mellitus tipo 2 con complicaciones no especificadas (E11.8).','Ajuste de insulina, referencia a nutrición.','Insulina glargina 22 UI c/24h.',TRUE, NOW() - INTERVAL 15 DAY, NOW() - INTERVAL 15 DAY),
 -- Consultorio Dr. Pérez
 ('c0000000-0000-0000-0000-000000000019','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2','b3000000-0000-0000-0000-000000000002',1,NULL,'ab000000-0000-0000-0000-000000000005',
  'Ardor epigástrico.','Consumo frecuente de AINEs.','Dolor a la palpación en epigastrio.',
  'Gastritis aguda (K29.1).','Evitar irritantes y AINEs.','Omeprazol 20 mg c/24h por 4 semanas.',TRUE, NOW() - INTERVAL 25 DAY, NOW() - INTERVAL 25 DAY);

-- Diagnósticos codificados (CIE-10)
INSERT INTO diagnostico (tenant_id, nota_id, codigo_cie10, descripcion, tipo) VALUES
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000001','J03.9','Amigdalitis aguda, no especificada','PRINCIPAL'),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000002','Z00.0','Examen médico general','PRINCIPAL'),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000003','E03.9','Hipotiroidismo, no especificado','PRINCIPAL'),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000004','E11.9','Diabetes mellitus tipo 2 sin complicaciones','PRINCIPAL'),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000004','I10','Hipertensión esencial (primaria)','SECUNDARIO'),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000005','E11.9','Diabetes mellitus tipo 2 sin complicaciones','PRINCIPAL'),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000006','E11.9','Diabetes mellitus tipo 2 sin complicaciones','PRINCIPAL'),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000007','I10','Hipertensión esencial (primaria)','PRINCIPAL'),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000008','Z01.4','Examen ginecológico (general) (de rutina)','PRINCIPAL'),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000009','E78.0','Hipercolesterolemia pura','PRINCIPAL'),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000010','Z00.1','Control de salud de rutina del niño','PRINCIPAL'),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000011','M54.5','Lumbago no especificado','PRINCIPAL'),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000012','Z34.9','Supervisión de embarazo normal, no especificado','PRINCIPAL'),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000014','J44.9','Enfermedad pulmonar obstructiva crónica, no especificada','PRINCIPAL'),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000015','F41.1','Trastorno de ansiedad generalizada','PRINCIPAL'),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000016','A09.9','Gastroenteritis y colitis de origen no especificado','PRINCIPAL'),
 ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1','c0000000-0000-0000-0000-000000000017','I25.9','Enfermedad isquémica crónica del corazón, no especificada','PRINCIPAL'),
 ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1','c0000000-0000-0000-0000-000000000018','E11.8','Diabetes mellitus tipo 2 con complicaciones no especificadas','PRINCIPAL'),
 ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2','c0000000-0000-0000-0000-000000000019','K29.1','Otras gastritis agudas','PRINCIPAL');

-- Recetas (medicamentos en JSON)
INSERT INTO receta (tenant_id, nota_id, folio, medicamentos, vigencia, emitido_por, creado_en) VALUES
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000001','RX-DEMO-0001','[{"nombre":"Azitromicina","dosis":"500 mg","frecuencia":"c/24h","duracion":"3 días"},{"nombre":"Paracetamol","dosis":"500 mg","frecuencia":"c/8h PRN","duracion":"5 días"}]', NOW() - INTERVAL 30 DAY,'22222222-2222-2222-2222-222222222222', NOW() - INTERVAL 60 DAY),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000003','RX-DEMO-0002','[{"nombre":"Levotiroxina","dosis":"50 mcg","frecuencia":"c/24h en ayuno","duracion":"90 días"}]', NOW() - INTERVAL 54 DAY,'22222222-2222-2222-2222-222222222222', NOW() - INTERVAL 84 DAY),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000004','RX-DEMO-0003','[{"nombre":"Metformina","dosis":"850 mg","frecuencia":"c/12h","duracion":"30 días"},{"nombre":"Losartán","dosis":"50 mg","frecuencia":"c/24h","duracion":"30 días"}]', NOW() - INTERVAL 49 DAY,'22222222-2222-2222-2222-222222222222', NOW() - INTERVAL 79 DAY),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000005','RX-DEMO-0004','[{"nombre":"Metformina","dosis":"850 mg","frecuencia":"c/12h","duracion":"90 días"},{"nombre":"Losartán","dosis":"50 mg","frecuencia":"c/24h","duracion":"90 días"}]', NOW() - INTERVAL 10 DAY,'22222222-2222-2222-2222-222222222222', NOW() - INTERVAL 40 DAY),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000007','RX-DEMO-0005','[{"nombre":"Enalapril","dosis":"10 mg","frecuencia":"c/12h","duracion":"30 días"},{"nombre":"Amlodipino","dosis":"5 mg","frecuencia":"c/24h","duracion":"30 días"}]', NOW() - INTERVAL 45 DAY,'22222222-2222-2222-2222-222222222222', NOW() - INTERVAL 75 DAY),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000009','RX-DEMO-0006','[{"nombre":"Atorvastatina","dosis":"20 mg","frecuencia":"c/24h noche","duracion":"60 días"}]', NOW() - INTERVAL 18 DAY,'22222222-2222-2222-2222-222222222222', NOW() - INTERVAL 48 DAY),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000011','RX-DEMO-0007','[{"nombre":"Naproxeno","dosis":"250 mg","frecuencia":"c/12h","duracion":"5 días"},{"nombre":"Metocarbamol","dosis":"500 mg","frecuencia":"c/8h","duracion":"5 días"}]', NOW() - INTERVAL 3 DAY,'22222222-2222-2222-2222-222222222222', NOW() - INTERVAL 33 DAY),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000012','RX-DEMO-0008','[{"nombre":"Ácido fólico","dosis":"0.4 mg","frecuencia":"c/24h","duracion":"90 días"},{"nombre":"Sulfato ferroso","dosis":"200 mg","frecuencia":"c/24h","duracion":"90 días"}]', NOW() + INTERVAL 3 DAY,'ab000000-0000-0000-0000-000000000002', NOW() - INTERVAL 27 DAY),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000014','RX-DEMO-0009','[{"nombre":"Tiotropio","dosis":"18 mcg","frecuencia":"c/24h inhalado","duracion":"30 días"},{"nombre":"Salbutamol","dosis":"100 mcg","frecuencia":"2 disparos PRN","duracion":"30 días"}]', NOW() + INTERVAL 11 DAY,'22222222-2222-2222-2222-222222222222', NOW() - INTERVAL 19 DAY),
 ('11111111-1111-1111-1111-111111111111','c0000000-0000-0000-0000-000000000015','RX-DEMO-0010','[{"nombre":"Sertralina","dosis":"50 mg","frecuencia":"c/24h","duracion":"30 días"}]', NOW() + INTERVAL 19 DAY,'22222222-2222-2222-2222-222222222222', NOW() - INTERVAL 11 DAY),
 ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1','c0000000-0000-0000-0000-000000000018','RX-DEMO-0011','[{"nombre":"Insulina glargina","dosis":"22 UI","frecuencia":"c/24h","duracion":"30 días"}]', NOW() + INTERVAL 15 DAY,'ab000000-0000-0000-0000-000000000004', NOW() - INTERVAL 15 DAY),
 ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2','c0000000-0000-0000-0000-000000000019','RX-DEMO-0012','[{"nombre":"Omeprazol","dosis":"20 mg","frecuencia":"c/24h","duracion":"28 días"}]', NOW() + INTERVAL 5 DAY,'ab000000-0000-0000-0000-000000000005', NOW() - INTERVAL 25 DAY);

-- =====================================================================
-- Signos vitales (tomados por Enf. Luis Ríos 3333...). Talla en cm.
-- =====================================================================
INSERT INTO signo_vital (tenant_id, expediente_id, nota_id, temperatura, presion_sistolica, presion_diastolica, frecuencia_cardiaca, frecuencia_respiratoria, saturacion_o2, peso, talla, tomado_en, tomado_por) VALUES
 ('11111111-1111-1111-1111-111111111111',@exp_carlos,'c0000000-0000-0000-0000-000000000001',38.4,120,78,96,20,97,74.0,176,NOW() - INTERVAL 60 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111',@exp_carlos,'c0000000-0000-0000-0000-000000000002',36.5,118,76,70,16,98,73.5,176,NOW() - INTERVAL 3 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000001','c0000000-0000-0000-0000-000000000003',36.6,112,72,68,16,98,62.0,162,NOW() - INTERVAL 84 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000002','c0000000-0000-0000-0000-000000000004',36.7,150,95,82,18,96,96.0,172,NOW() - INTERVAL 79 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000002','c0000000-0000-0000-0000-000000000005',36.5,138,88,78,17,97,94.0,172,NOW() - INTERVAL 40 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000002','c0000000-0000-0000-0000-000000000006',36.6,128,82,74,16,97,91.5,172,NOW() - INTERVAL 2 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000003','c0000000-0000-0000-0000-000000000007',36.4,165,100,84,18,96,70.0,155,NOW() - INTERVAL 75 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000003',NULL,36.5,142,88,78,17,97,69.0,155,NOW() - INTERVAL 45 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000003',NULL,36.6,132,84,74,16,97,68.2,155,NOW() - INTERVAL 15 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000004',NULL,36.5,118,74,64,14,99,78.0,181,NOW() - INTERVAL 60 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000005','c0000000-0000-0000-0000-000000000008',36.6,108,68,70,15,99,58.0,165,NOW() - INTERVAL 30 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000006','c0000000-0000-0000-0000-000000000009',36.7,130,84,76,16,97,88.0,170,NOW() - INTERVAL 48 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000007','c0000000-0000-0000-0000-000000000010',36.8,100,62,92,20,99,36.5,138,NOW() - INTERVAL 40 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000008','c0000000-0000-0000-0000-000000000011',36.6,126,80,80,16,98,84.0,175,NOW() - INTERVAL 33 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000009','c0000000-0000-0000-0000-000000000012',36.7,110,70,84,17,99,63.0,160,NOW() - INTERVAL 27 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000009','c0000000-0000-0000-0000-000000000013',36.6,110,70,86,17,99,65.0,160,NOW() - INTERVAL 1 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000010','c0000000-0000-0000-0000-000000000014',36.9,136,86,92,24,92,71.0,168,NOW() - INTERVAL 19 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000011','c0000000-0000-0000-0000-000000000015',36.5,122,78,88,18,98,60.0,158,NOW() - INTERVAL 11 DAY,'33333333-3333-3333-3333-333333333333'),
 ('11111111-1111-1111-1111-111111111111','b1000000-0000-0000-0000-000000000012','c0000000-0000-0000-0000-000000000016',37.8,104,64,104,20,98,70.0,178,NOW() - INTERVAL 4 HOUR,'33333333-3333-3333-3333-333333333333'),
 ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1','b2000000-0000-0000-0000-000000000001','c0000000-0000-0000-0000-000000000017',36.6,124,78,72,16,97,82.0,174,NOW() - INTERVAL 50 DAY,'ab000000-0000-0000-0000-000000000004'),
 ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1','b2000000-0000-0000-0000-000000000003','c0000000-0000-0000-0000-000000000018',36.5,134,84,80,17,96,90.0,169,NOW() - INTERVAL 15 DAY,'ab000000-0000-0000-0000-000000000004'),
 ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2','b3000000-0000-0000-0000-000000000002','c0000000-0000-0000-0000-000000000019',36.6,120,80,76,16,98,79.0,170,NOW() - INTERVAL 25 DAY,'ab000000-0000-0000-0000-000000000005');

-- IMC calculado igual que el backend: peso / (talla en m)^2
UPDATE signo_vital SET imc = ROUND(peso / POW(talla / 100, 2), 2)
WHERE imc IS NULL AND peso IS NOT NULL AND talla IS NOT NULL AND talla > 0;

-- =====================================================================
-- Bitácora de auditoría (Clínica Santa Fe)
-- =====================================================================
INSERT INTO bitacora_auditoria (tenant_id, usuario_id, accion, recurso, recurso_id, ip, user_agent, detalle, `timestamp`) VALUES
 ('11111111-1111-1111-1111-111111111111','55555555-5555-5555-5555-555555555555','LOGIN','Usuario','55555555-5555-5555-5555-555555555555','189.203.14.22','Mozilla/5.0 (Windows NT 10.0)','inicio de sesión', NOW() - INTERVAL 90 DAY),
 ('11111111-1111-1111-1111-111111111111','44444444-4444-4444-4444-444444444444','CREATE','Patient','a1000000-0000-0000-0000-000000000001','189.203.14.31','Mozilla/5.0 (Windows NT 10.0)','create', NOW() - INTERVAL 85 DAY),
 ('11111111-1111-1111-1111-111111111111','44444444-4444-4444-4444-444444444444','CREATE','Patient','a1000000-0000-0000-0000-000000000002','189.203.14.31','Mozilla/5.0 (Windows NT 10.0)','create', NOW() - INTERVAL 80 DAY),
 ('11111111-1111-1111-1111-111111111111','22222222-2222-2222-2222-222222222222','CREATE','NotaClinica','c0000000-0000-0000-0000-000000000004','189.203.14.40','Mozilla/5.0 (Macintosh)','version 1', NOW() - INTERVAL 79 DAY),
 ('11111111-1111-1111-1111-111111111111','22222222-2222-2222-2222-222222222222','SIGN','NotaClinica','c0000000-0000-0000-0000-000000000004','189.203.14.40','Mozilla/5.0 (Macintosh)','firmar', NOW() - INTERVAL 79 DAY),
 ('11111111-1111-1111-1111-111111111111','22222222-2222-2222-2222-222222222222','CREATE','Receta',NULL,'189.203.14.40','Mozilla/5.0 (Macintosh)','folio RX-DEMO-0003', NOW() - INTERVAL 79 DAY),
 ('11111111-1111-1111-1111-111111111111','33333333-3333-3333-3333-333333333333','CREATE','SignoVital',NULL,'189.203.14.35','Mozilla/5.0 (Linux; Android 14)','create', NOW() - INTERVAL 40 DAY),
 ('11111111-1111-1111-1111-111111111111','66666666-6666-6666-6666-666666666666','READ','Patient','a1000000-0000-0000-0000-000000000002','201.141.8.77','Mozilla/5.0 (Windows NT 10.0)','get', NOW() - INTERVAL 20 DAY),
 ('11111111-1111-1111-1111-111111111111','66666666-6666-6666-6666-666666666666','EXPORT','Bitacora',NULL,'201.141.8.77','Mozilla/5.0 (Windows NT 10.0)','exportación trimestral', NOW() - INTERVAL 20 DAY),
 ('11111111-1111-1111-1111-111111111111','22222222-2222-2222-2222-222222222222','CREATE','NotaClinica','c0000000-0000-0000-0000-000000000015','189.203.14.40','Mozilla/5.0 (Macintosh)','version 1', NOW() - INTERVAL 11 DAY),
 ('11111111-1111-1111-1111-111111111111','44444444-4444-4444-4444-444444444444','UPDATE','Patient','a1000000-0000-0000-0000-000000000009','189.203.14.31','Mozilla/5.0 (Windows NT 10.0)','update', NOW() - INTERVAL 6 DAY),
 ('11111111-1111-1111-1111-111111111111','44444444-4444-4444-4444-444444444444','CREATE','Patient','a1000000-0000-0000-0000-000000000012','189.203.14.31','Mozilla/5.0 (Windows NT 10.0)','create', NOW() - INTERVAL 5 DAY),
 ('11111111-1111-1111-1111-111111111111','22222222-2222-2222-2222-222222222222','CREATE','NotaClinica','c0000000-0000-0000-0000-000000000006','189.203.14.40','Mozilla/5.0 (Macintosh)','version 3', NOW() - INTERVAL 2 DAY),
 ('11111111-1111-1111-1111-111111111111','22222222-2222-2222-2222-222222222222','CREATE','NotaClinica','c0000000-0000-0000-0000-000000000016','189.203.14.40','Mozilla/5.0 (Macintosh)','version 1', NOW() - INTERVAL 4 HOUR);
