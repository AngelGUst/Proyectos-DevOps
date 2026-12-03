-- V1: schema inicial MediLink MX
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE tenant (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre VARCHAR(200) NOT NULL,
    rfc VARCHAR(20) UNIQUE,
    logo_url VARCHAR(500),
    plan VARCHAR(50),
    modulos_activos TEXT,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    creado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE sucursal (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenant(id),
    nombre VARCHAR(200) NOT NULL,
    direccion VARCHAR(500)
);
CREATE INDEX idx_sucursal_tenant ON sucursal(tenant_id);

CREATE TABLE usuario (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenant(id),
    nombre VARCHAR(200) NOT NULL,
    correo VARCHAR(200) NOT NULL,
    password_hash VARCHAR(200) NOT NULL,
    rol VARCHAR(30) NOT NULL,
    cedula VARCHAR(50),
    two_fa_enabled BOOLEAN DEFAULT FALSE,
    two_fa_secret VARCHAR(100),
    failed_attempts INT DEFAULT 0,
    locked_until TIMESTAMPTZ,
    activo BOOLEAN DEFAULT TRUE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (tenant_id, correo)
);
CREATE INDEX idx_usuario_tenant ON usuario(tenant_id);

CREATE TABLE paciente (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenant(id),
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
    consentimiento_id UUID,
    activo BOOLEAN DEFAULT TRUE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_paciente_tenant ON paciente(tenant_id);

CREATE TABLE expediente (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenant(id),
    paciente_id UUID NOT NULL REFERENCES paciente(id),
    fecha_apertura TIMESTAMPTZ NOT NULL DEFAULT now(),
    fecha_cierre TIMESTAMPTZ,
    activo BOOLEAN DEFAULT TRUE
);
CREATE INDEX idx_expediente_tenant ON expediente(tenant_id);
CREATE INDEX idx_expediente_paciente ON expediente(paciente_id);

CREATE TABLE nota_clinica (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenant(id),
    expediente_id UUID NOT NULL REFERENCES expediente(id),
    version INT NOT NULL DEFAULT 1,
    version_previa_id UUID,
    autor_id UUID NOT NULL REFERENCES usuario(id),
    motivo_consulta TEXT,
    antecedentes TEXT,
    exploracion TEXT,
    diagnostico TEXT,
    plan TEXT,
    tratamiento TEXT,
    firmada BOOLEAN DEFAULT FALSE,
    firmada_en TIMESTAMPTZ,
    activo BOOLEAN DEFAULT TRUE,
    motivo_baja TEXT,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_nota_tenant ON nota_clinica(tenant_id);

CREATE TABLE signo_vital (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenant(id),
    expediente_id UUID NOT NULL REFERENCES expediente(id),
    nota_id UUID REFERENCES nota_clinica(id),
    temperatura DOUBLE PRECISION,
    presion_sistolica INT,
    presion_diastolica INT,
    frecuencia_cardiaca INT,
    frecuencia_respiratoria INT,
    saturacion_o2 DOUBLE PRECISION,
    peso DOUBLE PRECISION,
    talla DOUBLE PRECISION,
    imc DOUBLE PRECISION,
    tomado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
    tomado_por UUID NOT NULL REFERENCES usuario(id)
);
CREATE INDEX idx_sv_tenant ON signo_vital(tenant_id);

CREATE TABLE diagnostico (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenant(id),
    nota_id UUID NOT NULL REFERENCES nota_clinica(id),
    codigo_cie10 VARCHAR(20),
    codigo_snomed VARCHAR(30),
    descripcion TEXT,
    tipo VARCHAR(20)
);
CREATE INDEX idx_diag_tenant ON diagnostico(tenant_id);

CREATE TABLE receta (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenant(id),
    nota_id UUID NOT NULL REFERENCES nota_clinica(id),
    folio VARCHAR(50) UNIQUE,
    medicamentos TEXT,
    vigencia TIMESTAMPTZ,
    emitido_por UUID REFERENCES usuario(id),
    activo BOOLEAN DEFAULT TRUE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_receta_tenant ON receta(tenant_id);

CREATE TABLE adjunto (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenant(id),
    nota_id UUID REFERENCES nota_clinica(id),
    tipo VARCHAR(50),
    nombre_archivo VARCHAR(300),
    ruta_cifrada VARCHAR(500),
    hash_integridad VARCHAR(128),
    tamanio BIGINT,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_adjunto_tenant ON adjunto(tenant_id);

CREATE TABLE pasaporte (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_origen UUID NOT NULL REFERENCES tenant(id),
    tenant_destino UUID REFERENCES tenant(id),
    paciente_id UUID NOT NULL REFERENCES paciente(id),
    codigo_hash VARCHAR(128) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    expira_en TIMESTAMPTZ NOT NULL,
    consumido_en TIMESTAMPTZ,
    confirmado_en TIMESTAMPTZ,
    consumido_por_usuario UUID,
    payload_fhir TEXT,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_pasaporte_origen ON pasaporte(tenant_origen);

CREATE TABLE consentimiento (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenant(id),
    paciente_id UUID NOT NULL REFERENCES paciente(id),
    tipo VARCHAR(30),
    version_aviso VARCHAR(30),
    fecha_aceptacion TIMESTAMPTZ,
    activo BOOLEAN DEFAULT TRUE
);
CREATE INDEX idx_consent_tenant ON consentimiento(tenant_id);

CREATE TABLE bitacora_auditoria (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID REFERENCES tenant(id),
    usuario_id UUID REFERENCES usuario(id),
    accion VARCHAR(30) NOT NULL,
    recurso VARCHAR(50) NOT NULL,
    recurso_id VARCHAR(100),
    ip VARCHAR(60),
    user_agent VARCHAR(300),
    detalle TEXT,
    timestamp TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_audit_tenant ON bitacora_auditoria(tenant_id);
CREATE INDEX idx_audit_ts ON bitacora_auditoria(timestamp);

CREATE TABLE plan_suscripcion (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre VARCHAR(100) NOT NULL,
    max_medicos INT,
    modulos TEXT,
    precio_mensual DOUBLE PRECISION
);

CREATE TABLE suscripcion_tenant (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenant(id),
    plan_id UUID REFERENCES plan_suscripcion(id),
    estado VARCHAR(20),
    inicio TIMESTAMPTZ,
    fin TIMESTAMPTZ,
    consumo_mensual DOUBLE PRECISION
);

-- Row Level Security (policies compare to app.tenant_id setting)
ALTER TABLE paciente ENABLE ROW LEVEL SECURITY;
ALTER TABLE expediente ENABLE ROW LEVEL SECURITY;
ALTER TABLE nota_clinica ENABLE ROW LEVEL SECURITY;
ALTER TABLE signo_vital ENABLE ROW LEVEL SECURITY;
ALTER TABLE diagnostico ENABLE ROW LEVEL SECURITY;
ALTER TABLE receta ENABLE ROW LEVEL SECURITY;
ALTER TABLE adjunto ENABLE ROW LEVEL SECURITY;
ALTER TABLE consentimiento ENABLE ROW LEVEL SECURITY;
ALTER TABLE bitacora_auditoria ENABLE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_paciente ON paciente
    USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
CREATE POLICY tenant_isolation_expediente ON expediente
    USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
CREATE POLICY tenant_isolation_nota ON nota_clinica
    USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
CREATE POLICY tenant_isolation_sv ON signo_vital
    USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
CREATE POLICY tenant_isolation_diag ON diagnostico
    USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
CREATE POLICY tenant_isolation_receta ON receta
    USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
CREATE POLICY tenant_isolation_adjunto ON adjunto
    USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
CREATE POLICY tenant_isolation_consent ON consentimiento
    USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
CREATE POLICY tenant_isolation_audit ON bitacora_auditoria
    USING (tenant_id = current_setting('app.tenant_id', true)::uuid OR tenant_id IS NULL);
