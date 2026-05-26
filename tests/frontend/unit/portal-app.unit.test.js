import { nextTick } from "vue";
import * as vue from "vue";
import { afterEach, beforeEach, describe, expect, test, vi } from "vitest";

vi.mock("../../../src/main/resources/static/js/app/services/portal-api-service.js", () => ({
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
	getAlerts: vi.fn(),
	getAdminUsers: vi.fn(),
	getAppointmentAvailableSlots: vi.fn(),
	getAppointments: vi.fn(),
	getMe: vi.fn(),
	getMessages: vi.fn(),
	getMessageThreads: vi.fn(),
	getMedicalTests: vi.fn(),
	getPatients: vi.fn(),
	getPatientDetails: vi.fn(),
	getPrescriptions: vi.fn(),
	getProfile: vi.fn(),
	getProfessionals: vi.fn(),
	getReports: vi.fn(),
	getVaccines: vi.fn(),
	updateAdminUser: vi.fn(),
	updatePassword: vi.fn(),
	updatePrescriptionStatus: vi.fn(),
	updateProfile: vi.fn()
}));

const api = await import("../../../src/main/resources/static/js/app/services/portal-api-service.js");
const { createPortalApp } = await import("../../../src/main/resources/static/js/app/portal-app.js");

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
		active: true,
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

function resetApiMocks() {
	api.getMe.mockResolvedValue({ username: "patient", fullName: "Paciente Demo", role: "PATIENT" });
	api.getProfile.mockResolvedValue(defaultProfile());
	api.getAppointments.mockResolvedValue([]);
	api.getPrescriptions.mockResolvedValue([]);
	api.getReports.mockResolvedValue([]);
	api.getProfessionals.mockResolvedValue([]);
	api.getMedicalTests.mockResolvedValue([]);
	api.getVaccines.mockResolvedValue([]);
	api.getAlerts.mockResolvedValue([]);
	api.getMessageThreads.mockResolvedValue([]);
	api.getAdminUsers.mockResolvedValue([]);
	api.getPatients.mockResolvedValue([]);
	api.getMessages.mockResolvedValue([]);
	api.getAppointmentAvailableSlots.mockResolvedValue([]);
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
		api.getAdminUsers.mockResolvedValue([
			{
				id: 1,
				username: "doctor.demo",
				fullName: "Doctor Demo",
				email: "doctor@medical.local",
				documentNumber: "DOC-1",
				role: "PROFESSIONAL",
				enabled: true
			}
		]);

		const { container } = mountPortal("/administracion-usuarios");
		await waitForContent(container, "Doctor Demo");

		expect(container.textContent).toContain("Doctor Demo");
		expect(container.textContent).toContain("doctor.demo");
		expect(api.getAdminUsers).toHaveBeenCalledOnce();
	});

	test("shouldShowPatientClinicalHistoryUsingMockedApiServices", async () => {
		api.getAppointments.mockResolvedValue([appointment()]);
		api.getPrescriptions.mockResolvedValue([prescription()]);
		api.getReports.mockResolvedValue([medicalReport()]);

		const { container } = mountPortal("/historial");
		await waitForContent(container, "Revision cardiologia");

		expect(container.textContent).toContain("Revision cardiologia");
		expect(container.textContent).toContain("Ibuprofeno");
		expect(container.textContent).toContain("Diagnostico demo");
		expect(api.getAppointments).toHaveBeenCalledOnce();
		expect(api.getPrescriptions).toHaveBeenCalledOnce();
		expect(api.getReports).toHaveBeenCalledOnce();
	});

	test("shouldShowLoadingErrorWhenMockedApiServiceFails", async () => {
		api.getMe.mockRejectedValue(new Error("No se pudo cargar el portal"));

		const { container } = mountPortal("/portal");
		await waitForContent(container, "No se pudo cargar el portal");

		expect(container.textContent).toContain("No se pudo cargar el portal");
	});
});
