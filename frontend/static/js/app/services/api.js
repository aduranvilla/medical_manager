const defaultHeaders = {
	"Content-Type": "application/json"
};
const csrfCookieName = "XSRF-TOKEN";
const csrfHeaderName = "X-XSRF-TOKEN";

export const API_BASE = "/api/v1";
let apiBase = API_BASE;

export function setApiBase(value) {
	if (value) {
		apiBase = value;
	} else {
		apiBase = API_BASE;
	}
}

function apiPath(path) {
	return `${apiBase}${path}`;
}

function csrfTokenFromCookie() {
	if (typeof document === "undefined") {
		return null;
	}

	const cookie = document.cookie
		.split("; ")
		.find(function (item) {
			return item.startsWith(`${csrfCookieName}=`);
		});

	if (!cookie) {
		return null;
	}

	return decodeURIComponent(cookie.substring(csrfCookieName.length + 1));
}

function csrfHeaderFor(options) {
	const method = (options.method || "GET").toUpperCase();
	if (method === "GET" || method === "HEAD" || method === "OPTIONS" || method === "TRACE") {
		return {};
	}

	const csrfToken = csrfTokenFromCookie();
	if (!csrfToken) {
		return {};
	}

	return {
		[csrfHeaderName]: csrfToken
	};
}

function buildRequestOptions(options) {
	const headers = {
		...(options.headers || defaultHeaders),
		...csrfHeaderFor(options),
	};

	return {
		...options,
		headers,
		credentials: "same-origin",
	};
}

async function errorMessageFromResponse(response, path) {
	const defaultMessage = `Error ${response.status} al consultar ${path}`;
	const errorBody = await response.json().catch(function () {
		return null;
	});

	if (errorBody && errorBody.message) {
		return errorBody.message;
	}

	return defaultMessage;
}

async function readResponseBody(response) {
	if (response.status === 204) {
		return null;
	}

	const body = await response.text();

	if (body) {
		return JSON.parse(body);
	}

	return null;
}

async function request(path, options = {}) {
	const response = await fetch(path, buildRequestOptions(options));

	if (!response.ok) {
		const message = await errorMessageFromResponse(response, path);
		throw new Error(message);
	}

	return readResponseBody(response);
}

function withQuery(path, filters = {}) {
	const params = new URLSearchParams();

	for (const [key, value] of Object.entries(filters)) {
		if (value) {
			params.set(key, value);
		}
	}

	const queryString = params.toString();

	if (queryString) {
		return `${path}?${queryString}`;
	}

	return path;
}

function get(path, filters = {}) {
	return request(withQuery(path, filters), {
		method: "GET"
	});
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
	return request(path, {
		method: "DELETE"
	});
}

export function getMe() {
	return get(apiPath("/users/me"));
}

export function getProfile() {
	return get(apiPath("/profiles/me"));
}

export function getAlertsPage(filters = {}) {
	return get(apiPath("/alerts"), filters);
}

export function getQuickNotesPage(filters = {}) {
	return get(apiPath("/quick-notes"), filters);
}

export function getAppointmentsPage(filters = {}) {
	return get(apiPath("/appointments"), filters);
}

export function getAppointmentSlotsPage(filters = {}) {
	const slotFilters = {
		size: 100,
		...filters
	};

	return get(apiPath("/appointment-slots"), slotFilters);
}

export function getPrescriptionsPage(filters = {}) {
	return get(apiPath("/prescriptions"), filters);
}

export function getReportsPage(filters = {}) {
	return get(apiPath("/medical-reports"), filters);
}

export function getMedicalTestsPage(filters = {}) {
	return get(apiPath("/medical-tests"), filters);
}

export function getVaccinesPage(filters = {}) {
	return get(apiPath("/vaccines"), filters);
}

export function getMessageConversationsPage(filters = {}) {
	return get(apiPath("/message-conversations"), filters);
}

export function getMessagesPage(filters = {}) {
	return get(apiPath("/messages"), filters);
}

export function getProfessionalsPage(filters = {}) {
	return get(apiPath("/professionals"), filters);
}

export function getPatientsPage(filters = {}) {
	return get(apiPath("/patients"), filters);
}

export function getAdminUsersPage(filters = {}) {
	return get(apiPath("/users"), filters);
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

export function uploadMedicalReportDocument(medicalReportId, file) {
	return postFile(apiPath(`/medical-reports/${medicalReportId}/document`), file);
}

export function createMedicalTest(payload) {
	return post(apiPath("/medical-tests"), payload);
}

export function uploadMedicalTestDocument(medicalTestId, file) {
	return postFile(apiPath(`/medical-tests/${medicalTestId}/document`), file);
}

export function createVaccine(payload) {
	return post(apiPath("/vaccines"), payload);
}

export function createMessage(payload) {
	return post(apiPath("/messages"), payload);
}

export function createQuickNote(payload) {
	return post(apiPath("/quick-notes"), payload);
}

export function updateQuickNoteDone(quickNoteId, payload) {
	return put(apiPath(`/quick-notes/${quickNoteId}/done`), payload);
}

export function deleteQuickNote(quickNoteId) {
	return deleteRequest(apiPath(`/quick-notes/${quickNoteId}`));
}

export function markMessageConversationAsRead(filters = {}) {
	return put(withQuery(apiPath("/messages/read-status"), filters), {});
}

export function updateProfile(payload) {
	return put(apiPath("/profiles/me"), payload);
}

export function profileImageUrl(version = "") {
	if (version) {
		return apiPath(`/profiles/me/image?v=${version}`);
	}
	return apiPath("/profiles/me/image");
}

export function uploadProfileImage(file) {
	return postFile(apiPath("/profiles/me/image"), file);
}

export function deleteProfileImage() {
	return deleteRequest(apiPath("/profiles/me/image"));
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
