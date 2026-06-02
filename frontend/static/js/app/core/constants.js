export const PAGES = {
	adminUsers: "adminUsers",
	dashboard: "dashboard",
	alerts: "alerts",
	medicalTests: "medicalTests",
	appointments: "appointments",
	prescriptions: "prescriptions",
	medicalReports: "medicalReports",
	patients: "patients",
	patientStatus: "patientStatus",
	profile: "profile",
	vaccines: "vaccines",
	messages: "messages"
};

export const ROUTES = {
	adminUsers: "/administracion-usuarios",
	dashboard: "/portal",
	alerts: "/avisos",
	medicalTests: "/pruebas-medicas",
	appointments: "/citas",
	prescriptions: "/recetas",
	medicalReports: "/informes-medicos",
	patients: "/pacientes",
	patientStatus: "/historial",
	profile: "/perfil",
	vaccines: "/vacunas",
	messages: "/mensajeria"
};

export const APPOINTMENT_STATUS_TEXT = {
	SCHEDULED: "PROGRAMADA",
	COMPLETED: "COMPLETADA",
	CANCELED: "CANCELADA"
};

export const ROLE_TEXT = {
	PATIENT: "Paciente",
	PROFESSIONAL: "Profesional",
	ADMIN: "Administrador"
};

export const UPCOMING_APPOINTMENT_LIMIT = 4;
export const UPCOMING_APPOINTMENT_PAGE_SIZE = 2;
export const CALENDAR_WEEK_LENGTH = 7;
export const LIST_PAGE_SIZE = 10;
export const QUICK_NOTE_PAGE_SIZE = 3;
export const QUICK_NOTE_CHARACTER_LIMIT = 280;
