import { APPOINTMENT_STATUS_TEXT, ROLE_TEXT } from "../core/constants.js";

export const normalizeStatus = (value) => (value || "").toLowerCase();

export const formatAppointmentStatus = (value) => APPOINTMENT_STATUS_TEXT[value] || value;

export const formatRole = (value) => ROLE_TEXT[value] || value;

export const formatInsurance = (value) => value || "Sin seguro registrado";

export const formatDocumentNumber = (value) => value || "Sin DNI/NIE registrado";

export const formatPatientSummary = (patient) =>
	`${patient.fullName} - DNI/NIE: ${formatDocumentNumber(patient.documentNumber)} - ${formatInsurance(patient.insuranceNumber)}`;

export const formatProfessionalSummary = (professional) =>
	`${professional.fullName} - DNI/NIE: ${formatDocumentNumber(professional.documentNumber)} - ${professional.specialty}`;

export const formatDate = (value) => {
	if (!value) {
		return "";
	}

	const [date] = String(value).split("T");
	const [year, month, day] = date.split("-");
	return year && month && day ? `${day}-${month}-${year}` : value;
};

export const formatTime = (value) => {
	if (!value) {
		return "";
	}

	const time = String(value).split("T")[1] || "";
	const [hours, minutes] = time.split(":");
	return hours && minutes ? `${hours}:${minutes}` : "";
};

export const formatShortDateTime = (value) => {
	if (!value) {
		return "";
	}

	const date = new Date(value);
	if (Number.isNaN(date.getTime())) {
		return value;
	}

	const today = new Date();
	const yesterday = new Date();
	yesterday.setDate(today.getDate() - 1);
	const sameDay = (left, right) =>
		left.getFullYear() === right.getFullYear()
		&& left.getMonth() === right.getMonth()
		&& left.getDate() === right.getDate();
	const time = date.toLocaleTimeString("es-ES", { hour: "2-digit", minute: "2-digit" });

	if (sameDay(date, today)) {
		return `Hoy, ${time}`;
	}
	if (sameDay(date, yesterday)) {
		return `Ayer, ${time}`;
	}

	const day = date.toLocaleDateString("es-ES", { day: "numeric", month: "short" });
	const year = date.getFullYear() === today.getFullYear() ? "" : ` ${date.getFullYear()}`;
	return `${day}${year}, ${time}`;
};

export const dateKey = (value) => String(value || "").split("T")[0];

export const toDateKey = (date) => {
	const year = date.getFullYear();
	const month = String(date.getMonth() + 1).padStart(2, "0");
	const day = String(date.getDate()).padStart(2, "0");
	return `${year}-${month}-${day}`;
};

export const sortByDateDesc = (records, dateField) =>
	[...records].sort((left, right) => new Date(right[dateField] || 0) - new Date(left[dateField] || 0));
