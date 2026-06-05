const defaultHeaders = {
	"Content-Type": "application/json"
};

export const API_BASE = "/api/v1";
let apiBase = API_BASE;

export function setApiBase(value) {
	apiBase = value || API_BASE;
}

export function getApiBase() {
	return apiBase;
}

function apiPath(path) {
	return `${getApiBase()}${path}`;
}

async function request(path, options = {}) {
	const response = await fetch(path, {
		headers: defaultHeaders,
		credentials: "same-origin",
		...options
	});

	if (!response.ok) {
		let message = `Error ${response.status} al consultar ${path}`;

		try {
			const errorBody = await response.json();
			if (errorBody?.message) {
				message = errorBody.message;
			}
		} catch (_error) {
			// Ignore non-JSON responses and keep the default message.
		}

		throw new Error(message);
	}

	if (response.status === 204) {
		return null;
	}

	const body = await response.text();
	return body ? JSON.parse(body) : null;
}

function withQuery(path, filters = {}) {
	const params = new URLSearchParams();
	Object.entries(filters).forEach(([key, value]) => {
		if (value) {
			params.set(key, value);
		}
	});
	const queryString = params.toString();
	return queryString ? `${path}?${queryString}` : path;
}

function post(path, payload) {
	return request(path, {
		method: "POST",
		body: JSON.stringify(payload)
	});
}

function postFile(path, file) {
	const formData = new FormData();
	formData.append("file", file);
	return request(path, {
		method: "POST",
		headers: {},
		body: formData
	});
}

function put(path, payload) {
	return request(path, {
		method: "PUT",
		body: JSON.stringify(payload)
	});
}

function deleteRequest(path) {
	return request(path, { method: "DELETE" });
}

function get(path, filters = {}) {
	return request(withQuery(path, filters), { method: "GET" });
}

function getPage(path, filters = {}) {
	return get(path, filters);
}

export function getMe() {
	return get(apiPath("/users/me"));
}

export function getProfile() {
	return get(apiPath("/profiles/me"));
}

export function getAlertsPage(filters = {}) {
	return getPage(apiPath("/alerts"), filters);
}

export function getAppointmentsPage(filters = {}) {
	return getPage(apiPath("/appointments"), filters);
}

export function getAppointmentAvailableSlotsPage(filters = {}) {
	return getPage(apiPath("/appointment-slots"), {
		size: 100,
		...filters
	});
}

export function getPrescriptionsPage(filters = {}) {
	return getPage(apiPath("/prescriptions"), filters);
}

export function getReportsPage(filters = {}) {
	return getPage(apiPath("/medical-reports"), filters);
}

export function getMedicalTestsPage(filters = {}) {
	return getPage(apiPath("/medical-tests"), filters);
}

export function getVaccinesPage(filters = {}) {
	return getPage(apiPath("/vaccines"), filters);
}

export function getMessageThreadsPage(filters = {}) {
	return getPage(apiPath("/message-threads"), filters);
}

export function getMessagesPage(filters = {}) {
	return getPage(apiPath("/messages"), filters);
}

export function getProfessionalsPage(filters = {}) {
	return getPage(apiPath("/professionals"), filters);
}

export function getPatientsPage(filters = {}) {
	return getPage(apiPath("/patients"), filters);
}

export function getAdminUsersPage(filters = {}) {
	return getPage(apiPath("/users"), filters);
}

export function getAdminMetrics() {
	return get(apiPath("/admin/metrics"));
}

export function createAdminUser(payload) {
	return post(apiPath("/users"), payload);
}

export function getPatientDetails(patientId) {
	return get(apiPath(`/patients/${patientId}`));
}

export function createAppointment(payload) {
	return post(apiPath("/appointments"), payload);
}

export function cancelAppointment(appointmentId) {
	return deleteRequest(apiPath(`/appointments/${appointmentId}`));
}

export function createPrescription(payload) {
	return post(apiPath("/prescriptions"), payload);
}

export function createMedicalReport(payload) {
	return post(apiPath("/medical-reports"), payload);
}

export function uploadMedicalReportAttachment(medicalReportId, file) {
	return postFile(apiPath(`/medical-reports/${medicalReportId}/attachments`), file);
}

export function createMedicalTest(payload) {
	return post(apiPath("/medical-tests"), payload);
}

export function uploadMedicalTestAttachment(medicalTestId, file) {
	return postFile(apiPath(`/medical-tests/${medicalTestId}/attachments`), file);
}

export function createVaccine(payload) {
	return post(apiPath("/vaccines"), payload);
}

export function createMessage(payload) {
	return post(apiPath("/messages"), payload);
}

export function markMessageThreadAsRead(filters = {}) {
	return request(withQuery(apiPath("/message-read-checks"), filters), {
		method: "PUT",
		body: JSON.stringify({})
	});
}

export function updateProfile(payload) {
	return put(apiPath("/profiles/me"), payload);
}

export function updatePassword(payload) {
	return put(apiPath("/profiles/me/passwords"), payload);
}

export function updateAdminUser(userId, payload) {
	return put(apiPath(`/users/${userId}`), payload);
}

export function deleteAdminUser(userId) {
	return deleteRequest(apiPath(`/users/${userId}`));
}
