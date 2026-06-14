import { APPOINTMENT_STATUS_TEXT, ROLE_TEXT } from "../core/constants.js";

function valueOrEmpty(value) {
	if (value) {
		return value;
	}
	return "";
}

function valueOrDefault(value, defaultValue) {
	if (value) {
		return value;
	}
	return defaultValue;
}

export function normalizeStatus(value) {
	return valueOrEmpty(value).toLowerCase();
}

export function formatAppointmentStatus(value) {
	if (APPOINTMENT_STATUS_TEXT[value]) {
		return APPOINTMENT_STATUS_TEXT[value];
	}
	return value;
}

export function formatRole(value) {
	if (ROLE_TEXT[value]) {
		return ROLE_TEXT[value];
	}
	return value;
}

export function formatInitials(value, fallback = "US") {
	const parts = valueOrEmpty(value).trim().split(/\s+/);
	if (!parts[0]) {
		return fallback;
	}
	let initials = parts[0][0];
	if (parts.length > 1) {
		initials += parts[1][0];
	}
	return initials.toUpperCase();
}

export function formatInsurance(value) {
	return valueOrDefault(value, "Sin seguro registrado");
}

export function formatDocumentNumber(value) {
	return valueOrDefault(value, "Sin DNI/NIE registrado");
}

export function formatPatientSummary(patient) {
	return `${patient.fullName} - DNI/NIE: ${formatDocumentNumber(patient.documentNumber)} - ${formatInsurance(patient.insuranceNumber)}`;
}

export function formatProfessionalSummary(professional) {
	return `${professional.fullName} - DNI/NIE: ${formatDocumentNumber(professional.documentNumber)} - ${professional.speciality}`;
}

export function formatDate(value) {
	if (!value) {
		return "";
	}

	const [date] = String(value).split("T");
	const [year, month, day] = date.split("-");
	if (year && month && day) {
		return `${day}-${month}-${year}`;
	}
	return value;
}

export function formatTime(value) {
	if (!value) {
		return "";
	}

	const time = valueOrEmpty(String(value).split("T")[1]);
	const [hours, minutes] = time.split(":");
	if (hours && minutes) {
		return `${hours}:${minutes}`;
	}
	return "";
}

function sameDay(left, right) {
	if (left.getFullYear() !== right.getFullYear()) {
		return false;
	}
	if (left.getMonth() !== right.getMonth()) {
		return false;
	}
	return left.getDate() === right.getDate();
}

export function formatShortDateTime(value) {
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
	const time = date.toLocaleTimeString("es-ES", { hour: "2-digit", minute: "2-digit" });

	if (sameDay(date, today)) {
		return `Hoy, ${time}`;
	}
	if (sameDay(date, yesterday)) {
		return `Ayer, ${time}`;
	}

	const day = date.toLocaleDateString("es-ES", { day: "numeric", month: "short" });
	let year = "";
	if (date.getFullYear() !== today.getFullYear()) {
		year = ` ${date.getFullYear()}`;
	}
	return `${day}${year}, ${time}`;
}

export function dateKey(value) {
	return String(valueOrEmpty(value)).split("T")[0];
}

export function toDateKey(date) {
	const year = date.getFullYear();
	const month = String(date.getMonth() + 1).padStart(2, "0");
	const day = String(date.getDate()).padStart(2, "0");
	return `${year}-${month}-${day}`;
}

function localInputDate(date = new Date()) {
	const timezoneOffset = date.getTimezoneOffset() * 60000;
	return new Date(date.getTime() - timezoneOffset).toISOString();
}

export function todayInputDate() {
	return localInputDate().slice(0, 10);
}

export function currentInputDateTime() {
	return localInputDate().slice(0, 16);
}

function dateSortValue(value) {
	if (value) {
		return value;
	}
	return 0;
}

export function sortByDateDesc(records, dateField) {
	const sortedRecords = [...records];
	sortedRecords.sort(function(left, right) {
		const rightDate = new Date(dateSortValue(right[dateField]));
		const leftDate = new Date(dateSortValue(left[dateField]));
		return rightDate - leftDate;
	});
	return sortedRecords;
}
