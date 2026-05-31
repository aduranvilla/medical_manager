import { nextTick } from "vue";
import * as vue from "vue";
import { afterEach, beforeEach, describe, expect, test, vi } from "vitest";

vi.mock("../../static/js/app/services/portal-api-service.js", () => ({
	API_BASE: "/api/v1",
	cancelAppointment: vi.fn(),
	createAppointment: vi.fn(),
	createAdminUser: vi.fn(),
	createMessage: vi.fn(),
	createMedicalReport: vi.fn(),
	createMedicalTest: vi.fn(),
	createPrescription: vi.fn(),
	createVaccine: vi.fn(),
	deleteAdminUser: vi.fn(),
	getAlertsPage: vi.fn(),
	getAdminUsersPage: vi.fn(),
	getAppointmentAvailableSlotsPage: vi.fn(),
	getAppointmentsPage: vi.fn(),
	getMe: vi.fn(),
	getMessagesPage: vi.fn(),
	getMessageThreadsPage: vi.fn(),
	getMedicalTestsPage: vi.fn(),
	getPatientsPage: vi.fn(),
	getPatientDetails: vi.fn(),
	getPrescriptionsPage: vi.fn(),
	getProfile: vi.fn(),
	getProfessionalsPage: vi.fn(),
	getReportsPage: vi.fn(),
	getVaccinesPage: vi.fn(),
	updateAdminUser: vi.fn(),
	updatePassword: vi.fn(),
	updateProfile: vi.fn()
}));

const api = await import("../../static/js/app/services/portal-api-service.js");
const { createPortalApp } = await import("../../static/js/app/portal-app.js");

const fakePrimeVue = {
	config: {
		default: {
			install() {
			}
		}
	},
	button: {
		props: ["label"],
		template: "<button v-bind=\"$attrs\"><slot></slot>{{ label }}</button>"
	},
	inputtext: {
		props: ["modelValue"],
		emits: ["update:modelValue"],
		template: "<input v-bind=\"$attrs\" :value=\"modelValue\" @input=\"$emit('update:modelValue', $event.target.value)\">"
	}
};

function defaultProfile(overrides = {}) {
	return {
		username: "patient",
		fullName: "Paciente Demo",
		email: "patient@medical.local",
		documentNumber: "PAT-1",
		role: "PATIENT",
		dateOfBirth: "1990-01-10",
		insuranceNumber: "SEG-1",
		bloodType: "A+",
		allergies: "Sin alergias",
		specialty: null,
		licenseNumber: null,
		...overrides
	};
}

function appointment(overrides = {}) {
	return {
		id: 11,
		reason: "Revision cardiologia",
		status: "SCHEDULED",
		scheduledAt: "2026-06-10T09:00:00",
		professionalName: "Doctora Ruiz",
		...overrides
	};
}

function prescription(overrides = {}) {
	return {
		id: 21,
		medication: "Ibuprofeno",
		dosage: "600 mg",
		instructions: "Cada 8 horas",
		issuedAt: "2026-05-20",
		expiresAt: "2026-06-20",
		active: true,
		chronic: false,
		status: "VIGENTE",
		professionalName: "Doctora Ruiz",
		...overrides
	};
}

function medicalReport(overrides = {}) {
	return {
		id: 31,
		diagnosis: "Diagnostico demo",
		summary: "Resumen demo",
		createdAt: "2026-05-21T10:00:00",
		...overrides
	};
}

function patientSummary(overrides = {}) {
	return {
		id: 10,
		fullName: "Paciente Demo",
		documentNumber: "PAT-1",
		insuranceNumber: "SEG-1",
		...overrides
	};
}

function alert(overrides = {}) {
	return {
		type: "RECETA",
		title: "Receta próxima a caducar",
		description: "Ibuprofeno",
		professionalName: null,
		patientName: "Paciente Demo",
		date: "2026-06-05T00:00:00",
		severity: "WARNING",
		...overrides
	};
}

function page(content = []) {
	return {
		content,
		page: 0,
		size: 20,
		totalElements: content.length,
		totalPages: content.length ? 1 : 0,
		first: true,
		last: true
	};
}

function resetApiMocks() {
	api.getMe.mockResolvedValue({ username: "patient", fullName: "Paciente Demo", role: "PATIENT" });
	api.getProfile.mockResolvedValue(defaultProfile());
	api.getAppointmentsPage.mockResolvedValue(page());
	api.getPrescriptionsPage.mockResolvedValue(page());
	api.getReportsPage.mockResolvedValue(page());
	api.getProfessionalsPage.mockResolvedValue(page());
	api.getMedicalTestsPage.mockResolvedValue(page());
	api.getVaccinesPage.mockResolvedValue(page());
	api.getAlertsPage.mockResolvedValue(page());
	api.getMessageThreadsPage.mockResolvedValue(page());
	api.getAdminUsersPage.mockResolvedValue(page());
	api.getPatientsPage.mockResolvedValue(page());
	api.getMessagesPage.mockResolvedValue(page());
	api.getAppointmentAvailableSlotsPage.mockResolvedValue(page());
}

function mountPortal(path = "/portal") {
	window.history.pushState({}, "", path);
	const container = document.createElement("div");
	document.body.appendChild(container);
	const app = createPortalApp({ vue, primeVue: fakePrimeVue });
	app.mount(container);
	return { app, container };
}

async function flushPortal() {
	for (let index = 0; index < 5; index += 1) {
		await Promise.resolve();
		await nextTick();
	}
}

async function waitForContent(container, text) {
	for (let index = 0; index < 20; index += 1) {
		await flushPortal();
		if (container.textContent.includes(text)) {
			return;
		}
	}
	throw new Error(`No se encontro el texto esperado: ${text}. Contenido actual: ${container.textContent}`);
}

async function waitForExpectation(expectation) {
	let lastError;
	for (let index = 0; index < 20; index += 1) {
		await flushPortal();
		try {
			expectation();
			return;
		} catch (error) {
			lastError = error;
		}
	}
	throw lastError;
}

function setControlValue(control, value) {
	control.value = value;
	control.dispatchEvent(new Event("input", { bubbles: true }));
	control.dispatchEvent(new Event("change", { bubbles: true }));
}

describe("portal Vue app unit tests", () => {
	beforeEach(() => {
		document.body.innerHTML = "";
		vi.clearAllMocks();
		resetApiMocks();
	});

	afterEach(() => {
		document.body.innerHTML = "";
	});

	test("shouldShowAdminUsersUsingMockedApiServices", async () => {
		api.getMe.mockResolvedValue({ username: "admin", fullName: "Administrador", role: "ADMIN" });
		api.getProfile.mockResolvedValue(defaultProfile({
			username: "admin",
			fullName: "Administrador",
			role: "ADMIN"
		}));
		api.getAdminUsersPage.mockResolvedValue(page([
			{
				id: 1,
				username: "doctor.demo",
				fullName: "Doctor Demo",
				email: "doctor@medical.local",
				documentNumber: "DOC-1",
				role: "PROFESSIONAL",
				enabled: true
			}
		]));

		const { container } = mountPortal("/administracion-usuarios");
		await waitForContent(container, "Doctor Demo");

		expect(container.textContent).toContain("Doctor Demo");
		expect(container.textContent).toContain("doctor.demo");
		expect(api.getAdminUsersPage).toHaveBeenCalledOnce();
	});

	test("shouldShowPatientClinicalHistoryUsingMockedApiServices", async () => {
		api.getAppointmentsPage.mockResolvedValue(page([appointment()]));
		api.getPrescriptionsPage.mockResolvedValue(page([prescription()]));
		api.getReportsPage.mockResolvedValue(page([medicalReport()]));

		const { container } = mountPortal("/historial");
		await waitForContent(container, "Revision cardiologia");

		expect(container.textContent).toContain("Revision cardiologia");
		expect(container.textContent).toContain("Ibuprofeno");
		expect(container.textContent).toContain("Diagnostico demo");
		expect(api.getAppointmentsPage).toHaveBeenCalledOnce();
		expect(api.getPrescriptionsPage).toHaveBeenCalledOnce();
		expect(api.getReportsPage).toHaveBeenCalledOnce();
	});

	test("shouldShowLoadingErrorWhenMockedApiServiceFails", async () => {
		api.getMe.mockRejectedValue(new Error("No se pudo cargar el portal"));

		const { container } = mountPortal("/portal");
		await waitForContent(container, "No se pudo cargar el portal");

		expect(container.textContent).toContain("No se pudo cargar el portal");
	});

	test("shouldRefreshAlertsAfterCreatingPrescription", async () => {
		api.getMe.mockResolvedValue({ username: "doctor", fullName: "Doctor Demo", role: "PROFESSIONAL" });
		api.getProfile.mockResolvedValue(defaultProfile({
			username: "doctor",
			fullName: "Doctor Demo",
			role: "PROFESSIONAL"
		}));
		api.getPatientsPage.mockResolvedValue(page([patientSummary()]));
		api.createPrescription.mockResolvedValue(prescription({
			patientName: "Paciente Demo",
			expiresAt: "2026-06-05"
		}));
		api.getAlertsPage
			.mockResolvedValueOnce(page())
			.mockResolvedValueOnce(page([alert()]));

		const { container } = mountPortal("/recetas");
		await waitForContent(container, "Crear receta");

		setControlValue(container.querySelector("select"), "10");
		await flushPortal();
		const textInputs = container.querySelectorAll("input[type='text']");
		setControlValue(textInputs[0], "Ibuprofeno");
		setControlValue(textInputs[1], "600 mg");
		setControlValue(container.querySelector("textarea"), "Cada 8 horas");
		setControlValue(container.querySelector("input[type='date']"), "2026-06-05");

		container.querySelectorAll("form")[2].dispatchEvent(new Event("submit", { bubbles: true, cancelable: true }));
		await waitForExpectation(() => expect(api.createPrescription).toHaveBeenCalledOnce());

		expect(api.getAlertsPage).toHaveBeenCalledTimes(2);
	});

	test("shouldConfirmAppointmentCancellationWithAppDialog", async () => {
		api.getAppointmentsPage.mockResolvedValue(page([appointment()]));
		api.cancelAppointment.mockResolvedValue({});

		const { container } = mountPortal("/citas");
		await waitForContent(container, "Revision cardiologia");

		const cancelButton = Array.from(container.querySelectorAll("button"))
			.find((button) => button.textContent.includes("Anular cita"));
		cancelButton.click();
		await waitForContent(document.body, "¿Quieres anular esta cita?");

		expect(api.cancelAppointment).not.toHaveBeenCalled();

		document.body.querySelector(".danger-confirm-button").click();
		await waitForExpectation(() => expect(api.cancelAppointment).toHaveBeenCalledWith(11));
	});
});
