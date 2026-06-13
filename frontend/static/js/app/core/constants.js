export const PAGES = {
	adminUsers: "adminUsers",
	dashboard: "dashboard",
	alerts: "alerts",
	appointments: "appointments",
	prescriptions: "prescriptions",
	medicalResults: "medicalResults",
	patients: "patients",
	patientHistory: "patientHistory",
	patientStatus: "patientStatus",
	profile: "profile",
	vaccines: "vaccines",
	messages: "messages"
};

export const ROUTES = {
	adminUsers: "/admin",
	dashboard: "/portal",
	alerts: "/alertas",
	appointments: "/citas",
	prescriptions: "/recetas",
	medicalResults: "/resultados-medicos",
	patients: "/pacientes",
	patientHistory: "/pacientes/:patientId/historial",
	patientStatus: "/historial",
	profile: "/perfil",
	vaccines: "/vacunas",
	messages: "/mensajes"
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

export const FUTURE_APPOINTMENT_LIMIT = 4;
export const FUTURE_APPOINTMENT_PAGE_SIZE = 2;
export const LIST_PAGE_SIZE = 10;
export const QUICK_NOTE_PAGE_SIZE = 3;
export const QUICK_NOTE_CHARACTER_LIMIT = 280;
