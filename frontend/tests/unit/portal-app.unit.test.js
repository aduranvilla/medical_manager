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
	createQuickNote: vi.fn(),
	createVaccine: vi.fn(),
	deleteAdminUser: vi.fn(),
	deleteQuickNote: vi.fn(),
	getAlertsPage: vi.fn(),
	getAdminMetrics: vi.fn(),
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
	getQuickNotesPage: vi.fn(),
	getReportsPage: vi.fn(),
	getVaccinesPage: vi.fn(),
	updateAdminUser: vi.fn(),
	updatePassword: vi.fn(),
	updateQuickNoteDone: vi.fn(),
	updateProfile: vi.fn()
}));

vi.mock("vue-chartjs", () => ({
	Bar: {
		props: ["data", "options"],
		template: "<div data-test-chart=\"bar\"></div>"
	},
	Doughnut: {
		props: ["data", "options"],
		template: "<div data-test-chart=\"doughnut\"></div>"
	}
}));

const api = await import("../../static/js/app/services/api.js");
const { createPortalApp } = await import("../../static/js/app/main.js");

const mockPrimeVue = {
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
		fullName: "Paciente Test",
		email: "patient@medical.es",
		documentNumber: "PAT-1",
		role: "PATIENT",
		dateOfBirth: "1990-01-10",
		insuranceNumber: "SEG-123",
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
		patientName: "Paciente Test",
		reason: "Revisión cardiología",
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
		diagnosis: "Diagnóstico test",
		summary: "Resumen test",
		createdAt: "2026-05-21T10:00:00",
		...overrides
	};
}

function patientSummary(overrides = {}) {
	return {
		id: 10,
		fullName: "Paciente Test",
		documentNumber: "PAT-1",
		insuranceNumber: "SEG-1",
		...overrides
	};
}

function medicalTest(overrides = {}) {
	return {
		id: 41,
		testName: "Analítica completa",
		result: "Valores normales",
		performedAt: "2026-05-22",
		professionalName: "Doctora Ruiz",
		...overrides
	};
}

function vaccine(overrides = {}) {
	return {
		id: 51,
		name: "Gripe",
		dose: "1/1",
		administeredAt: "2026-05-23",
		professionalName: "Doctora Ruiz",
		...overrides
	};
}

function quickNote(overrides = {}) {
	return {
		id: 61,
		content: "Nota rápida",
		createdAt: "2026-06-13T10:00:00",
		done: false,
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
	api.getMe.mockResolvedValue({ username: "patient", fullName: "Paciente Test", role: "PATIENT" });
	api.getProfile.mockResolvedValue(defaultProfile());
	api.getAppointmentsPage.mockResolvedValue(page());
	api.getPrescriptionsPage.mockResolvedValue(page());
	api.getReportsPage.mockResolvedValue(page());
	api.getProfessionalsPage.mockResolvedValue(page());
	api.getMedicalTestsPage.mockResolvedValue(page());
	api.getVaccinesPage.mockResolvedValue(page());
	api.getAlertsPage.mockResolvedValue(page());
	api.getAdminMetrics.mockResolvedValue({
		totalUsers: 0,
		totalPatients: 0,
		totalProfessionals: 0,
		activeUsers: 0,
		inactiveUsers: 0,
		usersByRole: [],
		clinicalActivity: []
	});
	api.getMessageConversationsPage.mockResolvedValue(page());
	api.getAdminUsersPage.mockResolvedValue(page());
	api.getPatientsPage.mockResolvedValue(page());
	api.getMessagesPage.mockResolvedValue(page());
	api.getAppointmentSlotsPage.mockResolvedValue(page());
	api.getQuickNotesPage.mockResolvedValue(page());
}

function mockCurrentUser(profileOverrides = {}) {
	const profile = defaultProfile(profileOverrides);
	api.getMe.mockResolvedValue({
		username: profile.username,
		fullName: profile.fullName,
		role: profile.role
	});
	api.getProfile.mockResolvedValue(profile);
}

function mockProfessionalSession() {
	mockCurrentUser({
		username: "doctor",
		fullName: "Doctor Test",
		role: "PROFESSIONAL"
	});
}

function mockAdminSession() {
	mockCurrentUser({
		username: "admin",
		fullName: "Administrador",
		role: "ADMIN"
	});
}

function mountPortal(path = "/portal") {
	window.history.pushState({}, "", path);
	const container = document.createElement("div");
	document.body.appendChild(container);
	const app = createPortalApp({ vue, primeVue: mockPrimeVue });
	app.mount(container);
	return { app, container };
}

async function flushPortal() {
	for (let index = 0; index < 5; index += 1) {
		await Promise.resolve();
		await nextTick();
	}
}

async function waitContent(container, text) {
	for (let index = 0; index < 20; index += 1) {
		await flushPortal();
		if (container.textContent.includes(text)) {
			return;
		}
	}
	throw new Error(`No se encontró el texto esperado: ${text}. Contenido actual: ${container.textContent}`);
}

async function waitExpectation(expectation) {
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

function clickButtonContaining(container, text) {
	clickButtonMatching(container, (button) => button.textContent.includes(text));
}

function clickButtonMatching(container, predicate) {
	const button = Array.from(container.querySelectorAll("button")).find(predicate);
	if (!button) {
		throw new Error("No se encontró el botón esperado");
	}
	button.click();
}

function numberedPatients(total) {
	return Array.from({ length: total }, (_, index) => {
		const number = index + 1;
		return patientSummary({
			id: number,
			fullName: `Paciente ${String(number).padStart(2, "0")}`,
			documentNumber: `PAT-${number}`
		});
	});
}

function numberedPrescriptions(total) {
	return Array.from({ length: total }, (_, index) => {
		const number = index + 1;
		return prescription({
			id: number,
			medication: `Medicamento ${String(number).padStart(2, "0")}`,
			issuedAt: `2026-05-${String(number).padStart(2, "0")}`
		});
	});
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
		mockAdminSession();
		api.getAdminUsersPage.mockResolvedValue(page([
			{
				id: 1,
				username: "doctor.test",
				fullName: "Doctor Test",
				email: "doctor@medical.es",
				documentNumber: "DOC-1",
				role: "PROFESSIONAL",
				enabled: true
			}
		]));

		const { container } = mountPortal("/admin");
		await waitContent(container, "Doctor Test");

		expect(container.textContent).toContain("Doctor Test");
		expect(container.textContent).toContain("doctor.test");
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
				reason: "Revisión cardiología",
				status: "SCHEDULED",
				scheduledAt: scheduledDateFromToday(2)
			}),
			appointment({
				id: 14,
				reason: "Cita próxima",
				status: "SCHEDULED",
				scheduledAt: scheduledDateFromToday(1, 8)
			})
		]));
		api.getPrescriptionsPage.mockResolvedValue(page([prescription()]));
		api.getReportsPage.mockResolvedValue(page([medicalReport()]));

		const { container } = mountPortal("/historial");
		await waitContent(container, "Revisión cardiología");

		expect(container.textContent).toContain("Revisión cardiología");
		expect(container.textContent).toContain("Cita próxima");
		expect(container.textContent).toContain("Cita programada pasada");
		expect(container.textContent).toContain("Ibuprofeno");
		expect(container.textContent).toContain("Diagnóstico test");
		expect(container.textContent.indexOf("Cita próxima")).toBeLessThan(container.textContent.indexOf("Revisión cardiología"));
		expect(container.textContent.indexOf("Revisión cardiología")).toBeLessThan(container.textContent.indexOf("Cita programada pasada"));
		expect(container.textContent.indexOf("Cita programada pasada")).toBeLessThan(container.textContent.indexOf("Cita cancelada"));
		expect(container.textContent.indexOf("Cita cancelada")).toBeLessThan(container.textContent.indexOf("Cita finalizada"));
		expect(api.getAppointmentsPage).toHaveBeenCalledOnce();
		expect(api.getPrescriptionsPage).toHaveBeenCalledOnce();
		expect(api.getReportsPage).toHaveBeenCalledOnce();
	});

	test("shouldShowLoadingErrorWhenMockedApiServiceFails", async () => {
		api.getMe.mockRejectedValue(new Error("No se pudo cargar el portal"));

		const { container } = mountPortal("/portal");
		await waitContent(container, "No se pudo cargar el portal");

		expect(container.textContent).toContain("No se pudo cargar el portal");
	});

	test("shouldNotLoadAlertsAfterProfessionalCreatesPrescription", async () => {
		mockProfessionalSession();
		api.getPatientsPage.mockResolvedValue(page([patientSummary()]));
		api.createPrescription.mockResolvedValue(prescription({
			patientName: "Paciente Test",
			expiresAt: "2026-06-05"
		}));

		const { container } = mountPortal("/recetas");
		await waitContent(container, "Seleccione a un paciente");

		setControlValue(container.querySelector("select"), "10");
		await waitContent(container, "Crear receta");
		const textInputs = container.querySelectorAll("input[type='text']");
		setControlValue(textInputs[0], "Ibuprofeno");
		setControlValue(textInputs[1], "600 mg");
		setControlValue(container.querySelector("textarea"), "Cada 8 horas");
		setControlValue(container.querySelector("input[type='date']"), "2026-06-05");

		container.querySelectorAll("form")[2].dispatchEvent(new Event("submit", { bubbles: true, cancelable: true }));
		await waitExpectation(() => expect(api.createPrescription).toHaveBeenCalledOnce());

		expect(api.getAlertsPage).not.toHaveBeenCalled();
	});

	test("shouldConfirmAppointmentCancellationWithAppDialog", async () => {
		api.getAppointmentsPage.mockResolvedValue(page([appointment()]));
		api.cancelAppointment.mockResolvedValue({});

		const { container } = mountPortal("/citas");
		await waitContent(container, "Revisión cardiología");

		clickButtonContaining(container, "Anular cita");
		await waitContent(document.body, "¿Quieres anular esta cita?");

		expect(api.cancelAppointment).not.toHaveBeenCalled();

		document.body.querySelector(".danger-confirm-button").click();
		await waitExpectation(() => expect(api.cancelAppointment).toHaveBeenCalledWith(11));
	});

	test("shouldShowPatientCalendarAppointmentsAsAppointmentCards", async () => {
		const calendarDate = currentCalendarDate();
		api.getAppointmentsPage.mockResolvedValue(page([appointment({
			reason: "Cita del calendario",
			scheduledAt: calendarDate.scheduledAt
		})]));

		const { container } = mountPortal("/portal");
		await waitContent(container, "Próximas citas");

		clickCalendarDay(container, calendarDate.inputValue);
		await waitContent(container, calendarDate.label);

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
		await waitContent(container, "Primera cita");

		expect(container.textContent).toContain("Primera cita");
		expect(container.textContent).toContain("Segunda cita");
		expect(container.textContent).not.toContain("Tercera cita");
	});

	test("shouldShowPatientsAlphabetically", async () => {
		mockProfessionalSession();
		api.getPatientsPage.mockResolvedValue(page([
			patientSummary({ id: 31, fullName: "Zoe Martin", documentNumber: "PAT-3" }),
			patientSummary({ id: 32, fullName: "Ana Lopez", documentNumber: "PAT-1" }),
			patientSummary({ id: 33, fullName: "Luis Garcia", documentNumber: "PAT-2" })
		]));

		const { container } = mountPortal("/pacientes");
		await waitContent(container, "Ana Lopez");

		expect(container.textContent.indexOf("Ana Lopez")).toBeLessThan(container.textContent.indexOf("Luis Garcia"));
		expect(container.textContent.indexOf("Luis Garcia")).toBeLessThan(container.textContent.indexOf("Zoe Martin"));
	});

	test("shouldPaginatePatientsInGroupsOfTen", async () => {
		mockProfessionalSession();
		api.getPatientsPage.mockResolvedValue(page(numberedPatients(11)));

		const { container } = mountPortal("/pacientes");
		await waitContent(container, "Paciente 01");

		expect(container.textContent).toContain("Paciente 10");
		expect(container.textContent).not.toContain("Paciente 11");

		clickButtonContaining(container, "Siguiente");
		await flushPortal();

		expect(container.textContent).toContain("Paciente 11");
		expect(container.textContent).not.toContain("Paciente 01");
	});

	test("shouldOpenAllAppointmentsAndPatientHistory", async () => {
		const calendarDate = currentCalendarDate();
		const otherCalendarDate = currentCalendarDate(11);
		mockProfessionalSession();
		api.getAppointmentsPage.mockResolvedValue(page([
			appointment({
				reason: "Cita filtrada",
				scheduledAt: calendarDate.scheduledAt
			}),
			appointment({
				id: 12,
				reason: "Cita otro día",
				scheduledAt: otherCalendarDate.scheduledAt
			})
		]));
		api.getPatientsPage.mockResolvedValue(page([patientSummary()]));
		api.getPatientDetails.mockResolvedValue(defaultProfile({
			id: 10,
			username: "patient",
			fullName: "Paciente Test",
			role: "PATIENT"
		}));

		const { container } = mountPortal("/portal");
		await waitContent(container, "Próximas citas");

		clickCalendarDay(container, calendarDate.inputValue);
		await waitContent(container, "1 cita programada");
		clickButtonContaining(container, "Ver citas");
		await waitContent(container, "Todas las citas");

		expect(container.querySelector("input[type='date']").value).toBe(calendarDate.inputValue);
		expect(container.textContent).toContain("Cita filtrada");
		expect(container.textContent).not.toContain("Cita otro día");

		container.querySelector("input[type='date']").value = "";
		container.querySelector("input[type='date']").dispatchEvent(new Event("input", { bubbles: true }));
		await waitContent(container, "Cita otro día");

		clickButtonContaining(container, "Ver paciente");
		await waitContent(container, "DNI/NIE");

		expect(container.textContent).not.toContain("Buscar paciente");
		expect(window.location.pathname).toBe("/pacientes/10/historial");
		expect(api.getPatientDetails).toHaveBeenCalledWith(10);
	});

	test("shouldLoadPatientHistoryFromDirectRoute", async () => {
		mockProfessionalSession();
		api.getPatientsPage.mockResolvedValue(page([patientSummary()]));
		api.getPatientDetails.mockResolvedValue(defaultProfile({
			id: 10,
			username: "patient",
			fullName: "Paciente Test",
			email: "patient@medical.es",
			documentNumber: "PAT-1",
			role: "PATIENT",
			enabled: true
		}));
		api.getAppointmentsPage.mockImplementation((filters = {}) => {
			if (filters.patientId === 10) {
				return Promise.resolve(page([appointment({
					reason: "Consulta de historial",
					scheduledAt: "2026-06-10T09:00:00"
				})]));
			}
			return Promise.resolve(page());
		});
		api.getPrescriptionsPage.mockResolvedValue(page([prescription({ medication: "Paracetamol" })]));
		api.getMedicalTestsPage.mockResolvedValue(page([medicalTest()]));
		api.getReportsPage.mockResolvedValue(page([medicalReport({ diagnosis: "Informe directo" })]));
		api.getVaccinesPage.mockResolvedValue(page([vaccine()]));

		const { container } = mountPortal("/pacientes/10/historial");
		await waitContent(container, "Paciente Test");

		expect(container.textContent).toContain("ACTIVO");
		expect(container.textContent).toContain("Consulta de historial");
		expect(container.textContent).toContain("Paracetamol");
		expect(container.textContent).toContain("Analítica completa");
		expect(container.textContent).toContain("Informe directo");
		expect(container.textContent).toContain("Gripe");
		expect(container.textContent).toContain("Resumen del paciente");
		expect(container.textContent).not.toContain("Buscar paciente");
		expect(api.getPatientDetails).toHaveBeenCalledWith(10);
		expect(api.getAppointmentsPage).toHaveBeenCalledWith({ patientId: 10 });
		expect(api.getPrescriptionsPage).toHaveBeenCalledWith({ patientId: 10 });
		expect(api.getMedicalTestsPage).toHaveBeenCalledWith({ patientId: 10 });
		expect(api.getReportsPage).toHaveBeenCalledWith({ patientId: 10 });
		expect(api.getVaccinesPage).toHaveBeenCalledWith({ patientId: 10 });
	});

	test("shouldPaginatePatientHistoryRecordsInGroupsOfFive", async () => {
		mockProfessionalSession();
		api.getPatientDetails.mockResolvedValue(defaultProfile({
			id: 10,
			username: "patient",
			fullName: "Paciente Test",
			role: "PATIENT",
			enabled: true
		}));
		api.getPrescriptionsPage.mockResolvedValue(page(numberedPrescriptions(6)));

		const { container } = mountPortal("/pacientes/10/historial");
		await waitContent(container, "Medicamento 06");

		expect(container.textContent).toContain("Medicamento 02");
		expect(container.textContent).not.toContain("Medicamento 01");

		clickButtonMatching(container, (button) => button.textContent.includes("Mostrar más") || button.textContent.includes("Siguiente"));
		await flushPortal();

		expect(container.textContent).toContain("Medicamento 01");
	});

	test("shouldStoreProfessionalQuickNotesInDatabaseWithPagedNavigation", async () => {
		mockProfessionalSession();
		let nextQuickNoteId = 1;
		api.createQuickNote.mockImplementation((payload) => Promise.resolve(quickNote({
			id: nextQuickNoteId++,
			content: payload.content,
			createdAt: `2026-06-13T10:0${nextQuickNoteId}:00`
		})));
		api.updateQuickNoteDone.mockImplementation((noteId, payload) => Promise.resolve(quickNote({
			id: noteId,
			done: payload.done
		})));
		api.deleteQuickNote.mockResolvedValue(null);

		const { container } = mountPortal("/portal");
		await waitContent(container, "Notas rápidas");
		expect(container.textContent).toContain("0/280");
		expect(api.getQuickNotesPage).toHaveBeenCalledWith({ size: 100 });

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
		expect(api.createQuickNote).toHaveBeenCalledTimes(4);

		clickButtonContaining(container, "Marcar hecha");
		await waitExpectation(() => expect(api.updateQuickNoteDone).toHaveBeenCalledWith(4, { done: true }));

		clickButtonContaining(container, "Mostrar anteriores");
		await flushPortal();

		expect(container.textContent).toContain("Nota 1");
		expect(container.textContent).not.toContain("Nota 4");
	});
});
