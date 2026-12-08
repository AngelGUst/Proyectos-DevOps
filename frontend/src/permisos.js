// Qué puede ver o hacer cada rol en la interfaz. Refleja los @PreAuthorize del backend,
// que es quien realmente protege los datos.
const TODOS_MENOS_PACIENTE = ['SUPER_ADMIN', 'ADMIN_CLINICA', 'MEDICO', 'ENFERMERIA', 'RECEPCION', 'AUDITOR'];

export const PERMISOS = {
  dashboard: TODOS_MENOS_PACIENTE,
  patients: ['SUPER_ADMIN', 'ADMIN_CLINICA', 'MEDICO', 'ENFERMERIA', 'RECEPCION'],
  passport: ['SUPER_ADMIN', 'ADMIN_CLINICA', 'MEDICO'],
  audit: ['SUPER_ADMIN', 'ADMIN_CLINICA', 'AUDITOR'],
  reports: ['SUPER_ADMIN', 'ADMIN_CLINICA', 'AUDITOR'],
  admin: ['SUPER_ADMIN', 'ADMIN_CLINICA'],
  catalogos: ['SUPER_ADMIN'],
  crearPaciente: ['SUPER_ADMIN', 'ADMIN_CLINICA', 'MEDICO', 'RECEPCION'],
  verExpediente: ['SUPER_ADMIN', 'ADMIN_CLINICA', 'MEDICO', 'ENFERMERIA'],
  crearNota: ['SUPER_ADMIN', 'MEDICO'],
  registrarSignos: ['SUPER_ADMIN', 'MEDICO', 'ENFERMERIA'],
};

export const puede = (rol, accion) => PERMISOS[accion]?.includes(rol) ?? false;
