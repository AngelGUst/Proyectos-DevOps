// Convierte la respuesta de error del backend en un texto para mostrar al usuario.
// El backend responde { error, campos: { campo: mensaje } } en las validaciones.
const NOMBRES = {
  nombre: 'Nombre', apellidoPaterno: 'Apellido paterno', curp: 'CURP', telefono: 'Teléfono',
  correo: 'Correo', email: 'Correo', password: 'Contraseña', tipoSangre: 'Tipo de sangre',
  fechaNacimiento: 'Fecha de nacimiento', rfc: 'RFC', precioMensual: 'Precio', maxMedicos: 'Máx. médicos',
  motivoConsulta: 'Motivo de consulta', temperatura: 'Temperatura', presionSistolica: 'PA sistólica',
  presionDiastolica: 'PA diastólica', frecuenciaCardiaca: 'FC', frecuenciaRespiratoria: 'FR',
  saturacionO2: 'SpO2', peso: 'Peso', talla: 'Talla', codigo: 'Código', rol: 'Rol',
};

export function mensajeError(err, porDefecto = 'No se pudo completar la acción') {
  const data = err?.response?.data;
  if (!err?.response) return 'Sin conexión con el servidor. Revisa tu red e inténtalo de nuevo.';
  const campos = data?.campos ? Object.entries(data.campos) : [];
  if (campos.length) {
    return campos.map(([campo, msg]) => `${NOMBRES[campo] || campo}: ${msg}`).join(' · ');
  }
  return data?.error || porDefecto;
}
