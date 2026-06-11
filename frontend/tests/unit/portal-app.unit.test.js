import { nextTick } from "vue";
import * as vue from "vue";
import { afterEach, beforeEach, describe, expect, test, vi } from "vitest";

vi.mock("../../static/js/app/services/api.js", () => ({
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
	getAppointmentSlotsPage: vi.fn(),
	getAppointmentsPage: vi.fn(),
	getMe: vi.fn(),
	getMessagesPage: vi.fn(),
	getMessageConversationsPage: vi.fn(),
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

const api = await import("../../static/js/app/services/api.js");
const { createPortalApp } = await import("../../static/js/app/main.js");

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
		id: 10,
		username: "patient",
		fullName: "Paciente Demo",
		email: "patient@medical.local",
		documentNumber: "PAT-1",
		role: "PATIENT",
		dateOfBirth: "1990-01-10",
		insuranceNumber: "SEG-1",
		bloodType: "A+",
		allergies: "Sin alergias",
		speciality: null,
		licenseNumber: null,
		...overrides
	};
}

function appointment(overrides = {}) {
	return {
		id: 11,
		patientId: 10,
		patientName: "Paciente Demo",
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
	api.getMessageConversationsPage.mockResolvedValue(page());
	api.getAdminUsersPage.mockResolvedValue(page());
	api.getPatientsPage.mockResolvedValue(page());
	api.getMessagesPage.mockResolvedValue(page());
	api.getAppointmentSlotsPage.mockResolvedValue(page());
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

function padDatePart(value) {
	return String(value).padStart(2, "0");
}

function currentCalendarDate(day = 10) {
	const date = new Date();
	const year = date.getFullYear();
	const month = date.getMonth() + 1;
	return {
		day,
		inputValue: `${year}-${padDatePart(month)}-${padDatePart(day)}`,
		label: `${padDatePart(day)}-${padDatePart(month)}-${year}`,
		scheduledAt: `${year}-${padDatePart(month)}-${padDatePart(day)}T09:00:00`
	};
}

function scheduledDateFromToday(dayOffset, hour = 9) {
	const date = new Date();
	date.setDate(date.getDate() + dayOffset);
	const year = date.getFullYear();
	const month = date.getMonth() + 1;
	const day = date.getDate();
	return `${year}-${padDatePart(month)}-${padDatePart(day)}T${padDatePart(hour)}:00:00`;
}

function clickCalendarDay(container, date) {
	const dayButton = container.querySelector(`.fc-daygrid-day[data-date="${date}"]`);
	dayButton.click();
}

describe("portal Vue app unit tests", () => {
	beforeEach(() => {
		document.body.innerHTML = "";
		localStorage.clear();
		vi.clearAllMocks();
		resetApiMocks();
	});

	afterEach(() => {
		document.body.innerHTML = "";
		localStorage.clear();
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
		api.getAppointmentsPage.mockResolvedValue(page([
			appointment({
				id: 12,
				reason: "Cita cancelada",
				status: "CANCELED",
				scheduledAt: scheduledDateFromToday(-2)
			}),
			appointment({
				id: 13,
				reason: "Cita finalizada",
				status: "COMPLETED",
				scheduledAt: scheduledDateFromToday(-3)
			}),
			appointment({
				id: 15,
				reason: "Cita programada pasada",
				status: "SCHEDULED",
				scheduledAt: scheduledDateFromToday(-1)
			}),
			appointment({
				reason: "Revision cardiologia",
				status: "SCHEDULED",
				scheduledAt: scheduledDateFromToday(2)
			}),
			appointment({
				id: 14,
				reason: "Cita proxima",
				status: "SCHEDULED",
				scheduledAt: scheduledDateFromToday(1, 8)
			})
		]));
		api.getPrescriptionsPage.mockResolvedValue(page([prescription()]));
		api.getReportsPage.mockResolvedValue(page([medicalReport()]));

		const { container } = mountPortal("/historial");
		await waitForContent(container, "Revision cardiologia");

		expect(container.textContent).toContain("Revision cardiologia");
		expect(container.textContent).toContain("Cita proxima");
		expect(container.textContent).toContain("Cita programada pasada");
		expect(container.textContent).toContain("Ibuprofeno");
		expect(container.textContent).toContain("Diagnostico demo");
		expect(container.textContent.indexOf("Cita proxima")).toBeLessThan(container.textContent.indexOf("Revision cardiologia"));
		expect(container.textContent.indexOf("Revision cardiologia")).toBeLessThan(container.textContent.indexOf("Cita programada pasada"));
		expect(container.textContent.indexOf("Cita programada pasada")).toBeLessThan(container.textContent.indexOf("Cita cancelada"));
		expect(container.textContent.indexOf("Cita cancelada")).toBeLessThan(container.textContent.indexOf("Cita finalizada"));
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

	test("shouldNotLoadAlertsAfterProfessionalCreatesPrescription", async () => {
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

		const { container } = mountPortal("/recetas");
		await waitForContent(container, "Seleccione a un paciente");

		setControlValue(container.querySelector("select"), "10");
		await waitForContent(container, "Crear receta");
		const textInputs = container.querySelectorAll("input[type='text']");
		setControlValue(textInputs[0], "Ibuprofeno");
		setControlValue(textInputs[1], "600 mg");
		setControlValue(container.querySelector("textarea"), "Cada 8 horas");
		setControlValue(container.querySelector("input[type='date']"), "2026-06-05");

		container.querySelectorAll("form")[2].dispatchEvent(new Event("submit", { bubbles: true, cancelable: true }));
		await waitForExpectation(() => expect(api.createPrescription).toHaveBeenCalledOnce());

		expect(api.getAlertsPage).not.toHaveBeenCalled();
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

	test("shouldShowPatientCalendarAppointmentsAsAppointmentCards", async () => {
		const calendarDate = currentCalendarDate();
		api.getAppointmentsPage.mockResolvedValue(page([appointment({
			reason: "Cita del calendario",
			scheduledAt: calendarDate.scheduledAt
		})]));

		const { container } = mountPortal("/portal");
		await waitForContent(container, "Próximas citas");

		clickCalendarDay(container, calendarDate.inputValue);
		await waitForContent(container, calendarDate.label);

		expect(container.textContent).toContain("Cita del calendario");
		expect(container.textContent).toContain("Hora: 09:00");
		expect(container.textContent).toContain("Profesional: Doctora Ruiz");
		expect(container.textContent).not.toContain("1 cita programada");
	});

	test("shouldLimitUpcomingAppointmentsCardToTwoItems", async () => {
		api.getAppointmentsPage.mockResolvedValue(page([
			appointment({
				id: 21,
				reason: "Primera cita",
				scheduledAt: "2099-06-10T09:00:00"
			}),
			appointment({
				id: 22,
				reason: "Segunda cita",
				scheduledAt: "2099-06-11T09:00:00"
			}),
			appointment({
				id: 23,
				reason: "Tercera cita",
				scheduledAt: "2099-06-12T09:00:00"
			})
		]));

		const { container } = mountPortal("/portal");
		await waitForContent(container, "Primera cita");

		expect(container.textContent).toContain("Primera cita");
		expect(container.textContent).toContain("Segunda cita");
		expect(container.textContent).not.toContain("Tercera cita");
	});

	test("shouldShowPatientsAlphabetically", async () => {
		api.getMe.mockResolvedValue({ username: "doctor", fullName: "Doctor Demo", role: "PROFESSIONAL" });
		api.getProfile.mockResolvedValue(defaultProfile({
			username: "doctor",
			fullName: "Doctor Demo",
			role: "PROFESSIONAL"
		}));
		api.getPatientsPage.mockResolvedValue(page([
			patientSummary({ id: 31, fullName: "Zoe Martin", documentNumber: "PAT-3" }),
			patientSummary({ id: 32, fullName: "Ana Lopez", documentNumber: "PAT-1" }),
			patientSummary({ id: 33, fullName: "Luis Garcia", documentNumber: "PAT-2" })
		]));

		const { container } = mountPortal("/pacientes");
		await waitForContent(container, "Ana Lopez");

		expect(container.textContent.indexOf("Ana Lopez")).toBeLessThan(container.textContent.indexOf("Luis Garcia"));
		expect(container.textContent.indexOf("Luis Garcia")).toBeLessThan(container.textContent.indexOf("Zoe Martin"));
	});

	test("shouldLetProfessionalOpenAllAppointmentsAndPatientHistory", async () => {
		const calendarDate = currentCalendarDate();
		const otherCalendarDate = currentCalendarDate(11);
		api.getMe.mockResolvedValue({ username: "doctor", fullName: "Doctor Demo", role: "PROFESSIONAL" });
		api.getProfile.mockResolvedValue(defaultProfile({
			username: "doctor",
			fullName: "Doctor Demo",
			role: "PROFESSIONAL"
		}));
		api.getAppointmentsPage.mockResolvedValue(page([
			appointment({
				reason: "Cita filtrada",
				scheduledAt: calendarDate.scheduledAt
			}),
			appointment({
				id: 12,
				reason: "Cita otro dia",
				scheduledAt: otherCalendarDate.scheduledAt
			})
		]));
		api.getPatientsPage.mockResolvedValue(page([patientSummary()]));
		api.getPatientDetails.mockResolvedValue(defaultProfile({
			id: 10,
			username: "patient",
			fullName: "Paciente Demo",
			role: "PATIENT"
		}));

		const { container } = mountPortal("/portal");
		await waitForContent(container, "Próximas citas");

		clickCalendarDay(container, calendarDate.inputValue);
		await waitForContent(container, "1 cita programada");
		Array.from(container.querySelectorAll("button"))
			.find((button) => button.textContent.includes("Ver citas"))
			.click();
		await waitForContent(container, "Todas las citas");

		expect(container.querySelector("input[type='date']").value).toBe(calendarDate.inputValue);
		expect(container.textContent).toContain("Cita filtrada");
		expect(container.textContent).not.toContain("Cita otro dia");

		container.querySelector("input[type='date']").value = "";
		container.querySelector("input[type='date']").dispatchEvent(new Event("input", { bubbles: true }));
		await waitForContent(container, "Cita otro dia");

		Array.from(container.querySelectorAll("button"))
			.find((button) => button.textContent.includes("Ver paciente"))
			.click();
		await waitForContent(container, "DNI/NIE");

		expect(container.textContent).not.toContain("Buscar paciente");
		expect(api.getPatientDetails).toHaveBeenCalledWith(10);
	});

	test("shouldStoreProfessionalQuickNotesInLocalStorageWithPagedNavigation", async () => {
		api.getMe.mockResolvedValue({ username: "doctor", fullName: "Doctor Demo", role: "PROFESSIONAL" });
		api.getProfile.mockResolvedValue(defaultProfile({
			username: "doctor",
			fullName: "Doctor Demo",
			role: "PROFESSIONAL"
		}));

		const { container } = mountPortal("/portal");
		await waitForContent(container, "Notas rápidas");
		expect(container.textContent).toContain("0/280");

		const form = container.querySelector(".quick-notes-form");
		const textarea = form.querySelector("textarea");
		expect(textarea.getAttribute("maxlength")).toBe("280");
		for (const note of ["Nota 1", "Nota 2", "Nota 3", "Nota 4"]) {
			setControlValue(textarea, note);
			form.dispatchEvent(new Event("submit", { bubbles: true, cancelable: true }));
			await flushPortal();
		}

		expect(container.textContent).toContain("Nota 4");
		expect(container.textContent).toContain("Nota 3");
		expect(container.textContent).toContain("Nota 2");
		expect(container.textContent).not.toContain("Nota 1");
		expect(JSON.parse(localStorage.getItem("medical-manager:quick-notes:doctor"))).toHaveLength(4);

		Array.from(container.querySelectorAll("button"))
			.find((button) => button.textContent.includes("Marcar hecha"))
			.click();
		await flushPortal();
		expect(JSON.parse(localStorage.getItem("medical-manager:quick-notes:doctor"))[0].done).toBe(true);

		Array.from(container.querySelectorAll("button"))
			.find((button) => button.textContent.includes("Mostrar anteriores"))
			.click();
		await flushPortal();

		expect(container.textContent).toContain("Nota 1");
		expect(container.textContent).not.toContain("Nota 4");
	});
});
