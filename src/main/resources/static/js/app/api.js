const defaultHeaders = {
	"Content-Type": "application/json"
};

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
			// Ignora respuestas sin JSON y conserva el mensaje por defecto.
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

function put(path, payload) {
	return request(path, {
		method: "PUT",
		body: JSON.stringify(payload)
	});
}

function get(path, filters = {}) {
	return request(withQuery(path, filters), { method: "GET" });
}

export function getMe() {
	return get("/api/me");
}

export function getProfile() {
	return get("/api/profile");
}

export function getAlerts() {
	return get("/api/alerts");
}

export function getAppointments(filters = {}) {
	return get("/api/appointments", filters);
}

export function getAppointmentAvailableSlots(filters = {}) {
	return get("/api/appointments/available-slots", filters);
}

export function getPrescriptions(filters = {}) {
	return get("/api/prescriptions", filters);
}

export function getReports(filters = {}) {
	return get("/api/reports", filters);
}

export function getMedicalTests(filters = {}) {
	return get("/api/medical-tests", filters);
}

export function getVaccines(filters = {}) {
	return get("/api/vaccines", filters);
}

export function getMessageThreads() {
	return get("/api/messages/threads");
}

export function getMessages(filters = {}) {
	return get("/api/messages", filters);
}

export function getProfessionals() {
	return get("/api/professionals");
}

export function getPatients() {
	return get("/api/patients");
}

export function getAdminUsers() {
	return get("/api/admin/users");
}

export function createAdminUser(payload) {
	return post("/api/admin/users", payload);
}

export function getPatientDetails(patientId) {
	return get(`/api/patients/${patientId}`);
}

export function createAppointment(payload) {
	return post("/api/appointments", payload);
}

export function cancelAppointment(appointmentId) {
	return put(`/api/appointments/${appointmentId}/cancel`, {});
}

export function createPrescription(payload) {
	return post("/api/prescriptions", payload);
}

export function togglePrescriptionActive(prescriptionId) {
	return put(`/api/prescriptions/${prescriptionId}/toggle-active`, {});
}

export function createMedicalReport(payload) {
	return post("/api/reports", payload);
}

export function createMedicalTest(payload) {
	return post("/api/medical-tests", payload);
}

export function createVaccine(payload) {
	return post("/api/vaccines", payload);
}

export function createMessage(payload) {
	return post("/api/messages", payload);
}

export function markMessageThreadAsRead(filters = {}) {
	return request(withQuery("/api/messages/read", filters), {
		method: "PUT",
		body: JSON.stringify({})
	});
}

export function updateProfile(payload) {
	return put("/api/profile", payload);
}

export function updatePassword(payload) {
	return put("/api/profile/password", payload);
}

export function updateAdminUser(userId, payload) {
	return put(`/api/admin/users/${userId}`, payload);
}
