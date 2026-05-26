import { adminUsersTemplate } from "./pages/admin-users.js";
import { appointmentsTemplate } from "./pages/appointments.js";
import { alertsTemplate } from "./pages/alerts.js";
import { dashboardTemplate } from "./pages/dashboard.js";
import { medicalReportsTemplate } from "./pages/medical-reports.js";
import { medicalTestsTemplate } from "./pages/medical-tests.js";
import { patientStatusTemplate } from "./pages/patient-status.js";
import { patientsTemplate } from "./pages/patients.js";
import { prescriptionsTemplate } from "./pages/prescriptions.js";
import { profileTemplate } from "./pages/profile.js";
import { vaccinesTemplate } from "./pages/vaccines.js";
import { messagesTemplate } from "./pages/messages.js";
import { createInitialState } from "./state.js";
import {
	API_BASE,
	cancelAppointment as cancelAppointmentRequest,
	createAppointment,
	createAdminUser,
	createMessage,
	createMedicalReport,
	createMedicalTest,
	createPrescription,
	createVaccine,
	deleteAdminUser,
	getAlerts,
	getAdminUsers,
	getAppointmentAvailableSlots,
	getAppointments,
	getMe,
	getMessages,
	getMessageThreads,
	getMedicalTests,
	getPatients,
	getPatientDetails,
	getPrescriptions,
	getProfile,
	getProfessionals,
	getReports,
	getVaccines,
	updatePrescriptionStatus,
	updateAdminUser,
	updatePassword,
	updateProfile
} from "./services/portal-api-service.js";

const PAGES = {
	adminUsers: "adminUsers",
	dashboard: "dashboard",
	alerts: "alerts",
	medicalTests: "medicalTests",
	appointments: "appointments",
	prescriptions: "prescriptions",
	medicalReports: "medicalReports",
	patients: "patients",
	patientStatus: "patientStatus",
	profile: "profile",
	vaccines: "vaccines",
	messages: "messages"
};

const ROUTES = {
	adminUsers: "/administracion-usuarios",
	dashboard: "/portal",
	alerts: "/avisos",
	medicalTests: "/pruebas-medicas",
	appointments: "/citas",
	prescriptions: "/recetas",
	medicalReports: "/informes-medicos",
	patients: "/pacientes",
	patientStatus: "/historial",
	profile: "/perfil",
	vaccines: "/vacunas",
	messages: "/mensajeria"
};

const APPOINTMENT_STATUS_TEXT = {
	SCHEDULED: "PROGRAMADA",
	COMPLETED: "COMPLETADA",
	CANCELED: "CANCELADA"
};

const ROLE_TEXT = {
	PATIENT: "Paciente",
	PROFESSIONAL: "Profesional",
	ADMIN: "Administrador"
};

const UPCOMING_APPOINTMENT_LIMIT = 3;
const CALENDAR_WEEK_LENGTH = 7;
const LIST_PAGE_SIZE = 10;

const getPageFromPath = () => {
	const route = Object.entries(ROUTES).find(([_page, path]) => path === window.location.pathname);
	return route ? PAGES[route[0]] : PAGES.dashboard;
};

export function createPortalApp({ vue = window.Vue, primeVue = window.primevue } = {}) {
	const { createApp, reactive, onMounted, nextTick } = vue;
	const PrimeVue = primeVue;
	const app = createApp({
	setup() {
		const state = reactive(createInitialState(getPageFromPath()));

		const loadFilteredList = async (listStateKey, errorStateKey, filters, listFetcher) => {
			state[errorStateKey] = null;
			if (!Object.values(filters).some(Boolean)) {
				state[listStateKey] = [];
				return;
			}

			try {
				state[listStateKey] = await listFetcher(filters);
			} catch (error) {
				state[listStateKey] = [];
				state[errorStateKey] = error.message;
			}
		};

		const resetFields = (form, fields) => {
			fields.forEach((field) => {
				form[field] = "";
			});
		};

		const resetPageSelections = () => {
			state.visibleListCounts = {};
			state.appointmentForm.professionalId = "";
			state.appointmentForm.date = "";
			state.appointmentForm.time = "";
			state.appointmentAvailableSlots = [];
			state.prescriptionFilters.patientId = "";
			state.medicalReportFilters.patientId = "";
			state.medicalTestFilters.patientId = "";
			state.medicalTestFilters.professionalId = "";
			state.vaccineFilters.patientId = "";
			state.messageForm.patientId = "";
			state.messageForm.professionalId = "";
			state.messageForm.content = "";
			state.selectedAdminUser = null;
			state.patientSearchQuery = "";
			state.selectedPatientDetails = null;
			state.selectedMessageThread = null;
			state.selectedCalendarDate = "";
			state.prescriptionResults = [];
			state.medicalReportResults = [];
			if (isProfessional()) {
				state.medicalTests = [];
				state.vaccineResults = [];
			}
			state.patientOverviewAppointments = [];
			state.patientOverviewMedicalTests = [];
			state.patientOverviewReports = [];
			state.patientOverviewVaccines = [];
			state.messages = [];
			state.prescriptionResultError = null;
			state.appointmentSlotError = null;
			state.medicalReportResultError = null;
			state.medicalTestError = null;
			state.vaccineResultError = null;
			state.messageError = null;
			state.adminUserError = null;
			state.patientOverviewError = null;
		};

		const fillProfileForm = (profile) => {
			state.profileForm.username = profile.username || "";
			state.profileForm.fullName = profile.fullName || "";
			state.profileForm.email = profile.email || "";
			state.profileForm.documentNumber = profile.documentNumber || "";
			state.profileForm.dateOfBirth = profile.dateOfBirth || "";
			state.profileForm.insuranceNumber = profile.insuranceNumber || "";
			state.profileForm.bloodType = profile.bloodType || "";
			state.profileForm.allergies = profile.allergies || "";
			state.profileForm.specialty = profile.specialty || "";
			state.profileForm.licenseNumber = profile.licenseNumber || "";
		};

		const fillAdminUserForm = (user) => {
			state.adminUserForm.id = user.id;
			state.adminUserForm.username = user.username || "";
			state.adminUserForm.fullName = user.fullName || "";
			state.adminUserForm.email = user.email || "";
			state.adminUserForm.documentNumber = user.documentNumber || "";
			state.adminUserForm.role = user.role || "";
			state.adminUserForm.enabled = Boolean(user.enabled);
		};

		const resetAdminUserForm = () => {
			state.selectedAdminUser = null;
			state.adminUserForm.id = "";
			state.adminUserForm.username = "";
			state.adminUserForm.fullName = "";
			state.adminUserForm.email = "";
			state.adminUserForm.documentNumber = "";
			state.adminUserForm.role = "";
			state.adminUserForm.enabled = true;
		};

		const resetAdminUserCreateForm = () => {
			state.adminUserCreateForm.username = "";
			state.adminUserCreateForm.password = "";
			state.adminUserCreateForm.fullName = "";
			state.adminUserCreateForm.email = "";
			state.adminUserCreateForm.documentNumber = "";
			state.adminUserCreateForm.role = "PATIENT";
			state.adminUserCreateForm.specialty = "";
			state.adminUserCreateForm.licenseNumber = "";
			state.adminUserCreateForm.enabled = true;
		};

		const loadAdminUsers = async () => {
			state.adminUserError = null;
			try {
				state.adminUsers = await getAdminUsers();
			} catch (error) {
				state.adminUsers = [];
				state.adminUserError = error.message;
			}
		};

		const loadMedicalTests = async () => {
			await loadFilteredList("medicalTests", "medicalTestError", {
				patientId: isProfessional() ? state.medicalTestFilters.patientId : "",
				professionalId: isPatient() ? state.medicalTestFilters.professionalId : ""
			}, getMedicalTests);
		};

		const loadPrescriptionResults = async ({ resetMessages = true } = {}) => {
			if (resetMessages) {
				resetActionMessages();
			}

			await loadFilteredList("prescriptionResults", "prescriptionResultError", {
				patientId: state.prescriptionFilters.patientId
			}, getPrescriptions);
		};

		const loadMedicalReportResults = async () => {
			await loadFilteredList("medicalReportResults", "medicalReportResultError", {
				patientId: state.medicalReportFilters.patientId
			}, getReports);
		};

		const loadVaccineResults = async () => {
			if (isPatient()) {
				state.vaccineResultError = null;
				try {
					state.vaccineResults = await getVaccines();
				} catch (error) {
					state.vaccineResults = [];
					state.vaccineResultError = error.message;
				}
				return;
			}

			await loadFilteredList("vaccineResults", "vaccineResultError", {
				patientId: state.vaccineFilters.patientId
			}, getVaccines);
		};

		const loadMessageThreads = async () => {
			state.messageThreadError = null;
			try {
				state.messageThreads = await getMessageThreads();
			} catch (error) {
				state.messageThreads = [];
				state.messageThreadError = error.message;
			}
		};

		const loadAppointmentAvailableSlots = async () => {
			state.appointmentSlotError = null;
			state.appointmentForm.time = "";
			state.appointmentAvailableSlots = [];
			if (!state.appointmentForm.professionalId || !state.appointmentForm.date) {
				return;
			}

			try {
				state.appointmentAvailableSlots = await getAppointmentAvailableSlots({
					professionalId: state.appointmentForm.professionalId,
					date: state.appointmentForm.date
				});
			} catch (error) {
				state.appointmentSlotError = error.message;
			}
		};

		const loadPatientOverview = async (patientId) => {
			resetActionMessages();
			state.patientOverviewError = null;
			state.loadingPatientOverview = true;
			try {
				const filters = { patientId };
				const [details, appointments, medicalTests, reports, vaccines] = await Promise.all([
					getPatientDetails(patientId),
					getAppointments(filters),
					getMedicalTests(filters),
					getReports(filters),
					getVaccines(filters)
				]);
				state.selectedPatientDetails = details;
				state.patientOverviewAppointments = appointments;
				state.patientOverviewMedicalTests = medicalTests;
				state.patientOverviewReports = reports;
				state.patientOverviewVaccines = vaccines;
			} catch (error) {
				state.selectedPatientDetails = null;
				state.patientOverviewAppointments = [];
				state.patientOverviewMedicalTests = [];
				state.patientOverviewReports = [];
				state.patientOverviewVaccines = [];
				state.patientOverviewError = error.message;
			} finally {
				state.loadingPatientOverview = false;
			}
		};

		const downloadPatientPdf = () => {
			if (!state.selectedPatientDetails) {
				return;
			}
			window.location.href = `${API_BASE}/patients/${state.selectedPatientDetails.id}/pdfs`;
		};

		const downloadMyClinicalPdf = () => {
			window.location.href = `${API_BASE}/patients/me/pdfs`;
		};

		const loadPortalData = async () => {
			const me = await getMe();
			state.me = me;

			if (me.role === "ADMIN") {
				await loadAdminUsers();
				fillProfileForm(await getProfile());
				return;
			}

			const [appointments, prescriptions, reports] = await Promise.all([
				getAppointments(),
				getPrescriptions(),
				getReports()
			]);

			state.appointments = appointments;
			state.prescriptions = prescriptions;
			state.reports = reports;

			if (me.role === "PATIENT") {
				state.professionals = await getProfessionals();
				state.dashboardMedicalTests = await getMedicalTests();
				state.vaccineResults = await getVaccines();
			}

			if (me.role === "PROFESSIONAL") {
				state.patients = await getPatients();
			}

			state.alerts = await getAlerts();
			await loadMessageThreads();

			fillProfileForm(await getProfile());
			await loadMedicalTests();
		};

		onMounted(async () => {
			window.addEventListener("popstate", () => {
				resetActionMessages();
				resetPageSelections();
				state.currentPage = getPageFromPath();
			});

			try {
				await loadPortalData();
			} catch (error) {
				state.error = error.message;
			} finally {
				state.loading = false;
			}
		});

		const normalizeStatus = (value) => (value || "").toLowerCase();
		const formatAppointmentStatus = (value) => APPOINTMENT_STATUS_TEXT[value] || value;
		const isPatient = () => state.me?.role === "PATIENT";
		const isProfessional = () => state.me?.role === "PROFESSIONAL";
		const isAdmin = () => state.me?.role === "ADMIN";
		const formatRole = (value) => ROLE_TEXT[value] || value;
		const formatInsurance = (value) => value || "Sin seguro registrado";
		const formatDocumentNumber = (value) => value || "Sin DNI/NIE registrado";
		const formatPatientSummary = (patient) => `${patient.fullName} - DNI/NIE: ${formatDocumentNumber(patient.documentNumber)} - ${formatInsurance(patient.insuranceNumber)}`;
		const formatProfessionalSummary = (professional) => `${professional.fullName} - DNI/NIE: ${formatDocumentNumber(professional.documentNumber)} - ${professional.specialty}`;
		const orderedAdminUsers = () => [...state.adminUsers].sort((left, right) => left.fullName.localeCompare(right.fullName));
		const formatDate = (value) => {
			if (!value) {
				return "";
			}

			const [date] = String(value).split("T");
			const [year, month, day] = date.split("-");
			return year && month && day ? `${day}-${month}-${year}` : value;
		};
		const formatTime = (value) => {
			if (!value) {
				return "";
			}

			const time = String(value).split("T")[1] || "";
			const [hours, minutes] = time.split(":");
			return hours && minutes ? `${hours}:${minutes}` : "";
		};
		const dateKey = (value) => String(value || "").split("T")[0];
		const toDateKey = (date) => {
			const year = date.getFullYear();
			const month = String(date.getMonth() + 1).padStart(2, "0");
			const day = String(date.getDate()).padStart(2, "0");
			return `${year}-${month}-${day}`;
		};
		const sortByDateDesc = (records, dateField) => [...records].sort((left, right) => new Date(right[dateField] || 0) - new Date(left[dateField] || 0));
		const orderedPrescriptions = () => sortByDateDesc(state.prescriptions, "issuedAt");
		const orderedPrescriptionResults = () => sortByDateDesc(state.prescriptionResults, "issuedAt");
		const orderedReports = () => sortByDateDesc(state.reports, "createdAt");
		const orderedMedicalReportResults = () => sortByDateDesc(state.medicalReportResults, "createdAt");
		const orderedMedicalTests = () => sortByDateDesc(state.medicalTests, "performedAt");
		const orderedDashboardMedicalTests = () => sortByDateDesc(state.dashboardMedicalTests, "performedAt");
		const orderedVaccineResults = () => sortByDateDesc(state.vaccineResults, "administeredAt");
		const orderedPatientOverviewMedicalTests = () => sortByDateDesc(state.patientOverviewMedicalTests, "performedAt");
		const orderedPatientOverviewReports = () => sortByDateDesc(state.patientOverviewReports, "createdAt");
		const orderedPatientOverviewVaccines = () => sortByDateDesc(state.patientOverviewVaccines, "administeredAt");
		const dashboardAlerts = () => state.alerts.slice(0, 5);
		const upcomingProfessionalAppointments = () => {
			const now = new Date();
			return state.appointments
				.filter((appointment) => appointment.status === "SCHEDULED" && new Date(appointment.scheduledAt) >= now)
				.sort((left, right) => new Date(left.scheduledAt) - new Date(right.scheduledAt))
				.slice(0, UPCOMING_APPOINTMENT_LIMIT);
		};
		const orderedPatientAppointments = () => {
			const now = new Date();
			return [...state.appointments].sort((left, right) => {
				const leftDate = new Date(left.scheduledAt);
				const rightDate = new Date(right.scheduledAt);
				const leftFuture = leftDate >= now;
				const rightFuture = rightDate >= now;
				if (leftFuture && rightFuture) {
					return leftDate - rightDate;
				}
				if (!leftFuture && !rightFuture) {
					return rightDate - leftDate;
				}
				return leftFuture ? -1 : 1;
			});
		};
		const scheduledProfessionalAppointmentCounts = () => state.appointments
			.filter((appointment) => appointment.status === "SCHEDULED")
			.reduce((counts, appointment) => {
				const appointmentDateKey = dateKey(appointment.scheduledAt);
				counts[appointmentDateKey] = (counts[appointmentDateKey] || 0) + 1;
				return counts;
			}, {});
		const calendarMonthLabel = () => {
			const month = new Date(state.calendarYear, state.calendarMonth, 1)
				.toLocaleDateString("es-ES", { month: "long" });
			return `${month.charAt(0).toUpperCase()}${month.slice(1)} ${state.calendarYear}`;
		};
		const professionalCalendarDays = () => {
			const firstDay = new Date(state.calendarYear, state.calendarMonth, 1);
			const daysInMonth = new Date(state.calendarYear, state.calendarMonth + 1, 0).getDate();
			const leadingDays = (firstDay.getDay() + 6) % CALENDAR_WEEK_LENGTH;
			const totalCells = Math.ceil((leadingDays + daysInMonth) / CALENDAR_WEEK_LENGTH) * CALENDAR_WEEK_LENGTH;
			const todayKey = toDateKey(new Date());
			const counts = scheduledProfessionalAppointmentCounts();

			return Array.from({ length: totalCells }, (_value, index) => {
				const date = new Date(state.calendarYear, state.calendarMonth, index - leadingDays + 1);
				const key = toDateKey(date);
				return {
					key,
					day: date.getDate(),
					currentMonth: date.getMonth() === state.calendarMonth,
					today: key === todayKey,
					appointmentCount: counts[key] || 0
				};
			});
		};
		const changeCalendarMonth = (offset) => {
			const date = new Date(state.calendarYear, state.calendarMonth + offset, 1);
			state.calendarYear = date.getFullYear();
			state.calendarMonth = date.getMonth();
			state.selectedCalendarDate = "";
		};
		const selectCalendarDay = (day) => {
			if (day.appointmentCount === 0) {
				return;
			}
			state.selectedCalendarDate = state.selectedCalendarDate === day.key ? "" : day.key;
		};
		const selectedCalendarAppointments = () => {
			if (!state.selectedCalendarDate) {
				return [];
			}

			return state.appointments
				.filter((appointment) => appointment.status === "SCHEDULED" && dateKey(appointment.scheduledAt) === state.selectedCalendarDate)
				.sort((left, right) => new Date(left.scheduledAt) - new Date(right.scheduledAt));
		};
		const selectedCalendarDateLabel = () => {
			if (!state.selectedCalendarDate) {
				return "";
			}

			const [year, month, day] = state.selectedCalendarDate.split("-");
			return `${day}-${month}-${year}`;
		};
		const selectedPatientName = (patientId) => {
			const patient = state.patients.find((patientOption) => String(patientOption.id) === patientId);
			return patient ? patient.fullName : "Seleccione a un paciente";
		};
		const selectedProfessionalName = (professionalId) => {
			const professional = state.professionals.find((professionalOption) => String(professionalOption.id) === professionalId);
			return professional ? professional.fullName : "Seleccione a un profesional";
		};
		const selectedMedicalTestPatientName = () => selectedPatientName(state.medicalTestFilters.patientId);
		const selectedPrescriptionPatientName = () => selectedPatientName(state.prescriptionFilters.patientId);
		const selectedMedicalReportPatientName = () => selectedPatientName(state.medicalReportFilters.patientId);
		const selectedVaccinePatientName = () => selectedPatientName(state.vaccineFilters.patientId);
		const messageThreadKey = (patientId, professionalId) => `${patientId || ""}:${professionalId || ""}`;
		const selectedMessageThreadKey = () => state.selectedMessageThread
			? messageThreadKey(state.selectedMessageThread.patientId, state.selectedMessageThread.professionalId)
			: "";
		const messageContactOptions = () => isPatient() ? state.professionals : state.patients;
		const formatMessageContact = (contact) => isPatient() ? formatProfessionalSummary(contact) : formatPatientSummary(contact);
		const visibleItems = (listKey, records) => records.slice(0, state.visibleListCounts[listKey] || LIST_PAGE_SIZE);
		const hasMoreItems = (listKey, records) => records.length > (state.visibleListCounts[listKey] || LIST_PAGE_SIZE);
		const showMoreItems = (listKey) => {
			state.visibleListCounts[listKey] = (state.visibleListCounts[listKey] || LIST_PAGE_SIZE) + LIST_PAGE_SIZE;
		};
		const selectedMessageThreadTitle = () => {
			if (!state.selectedMessageThread) {
				return "Seleccione una conversación";
			}
			return isPatient() ? state.selectedMessageThread.professionalName : state.selectedMessageThread.patientName;
		};
		const filteredPatients = () => {
			const query = state.patientSearchQuery.trim().toLowerCase();
			const patients = query
				? state.patients.filter((patient) => {
					const fullName = patient.fullName.toLowerCase();
					const documentNumber = (patient.documentNumber || "").toLowerCase();
					const insuranceNumber = (patient.insuranceNumber || "").toLowerCase();
					return fullName.includes(query) || documentNumber.includes(query) || insuranceNumber.includes(query);
				})
				: state.patients;

			return patients;
		};
		const setPage = (page, path) => {
			resetActionMessages();
			if (state.currentPage !== page) {
				resetPageSelections();
			}
			state.currentPage = page;
			window.history.pushState({}, "", path);
		};

		const editProfile = () => {
			resetActionMessages();
			state.profileEditing = true;
		};

		const editAdminUser = (user) => {
			resetActionMessages();
			state.selectedAdminUser = user;
			fillAdminUserForm(user);
		};

		const cancelAdminUserEdit = () => {
			resetActionMessages();
			resetAdminUserForm();
		};

		const cancelProfileEdit = async () => {
			resetActionMessages();
			fillProfileForm(await getProfile());
			state.profileEditing = false;
		};

		const resetActionMessages = () => {
			state.actionError = null;
			state.actionSuccess = null;
			state.actionTarget = null;
		};

		const scrollMessagesToBottom = async () => {
			await nextTick();
			const messageList = document.querySelector(".message-list");
			if (messageList) {
				messageList.scrollTop = messageList.scrollHeight;
			}
		};

		const openMessageThread = async (patientId, professionalId) => {
			resetActionMessages();
			state.messageError = null;
			state.loadingMessages = true;
			const thread = state.messageThreads.find((messageThread) =>
				messageThreadKey(messageThread.patientId, messageThread.professionalId) === messageThreadKey(patientId, professionalId)
			);
			state.selectedMessageThread = thread || {
				patientId,
				patientName: selectedPatientName(String(patientId)),
				professionalId,
				professionalName: selectedProfessionalName(String(professionalId))
			};
			state.messageForm.patientId = patientId ? String(patientId) : "";
			state.messageForm.professionalId = professionalId ? String(professionalId) : "";

			try {
				state.messages = await getMessages({ patientId, professionalId });
				await loadMessageThreads();
				await scrollMessagesToBottom();
			} catch (error) {
				state.messages = [];
				state.messageError = error.message;
			} finally {
				state.loadingMessages = false;
			}
		};

		const openSelectedMessageThread = async () => {
			if (isPatient() && state.messageForm.professionalId) {
				await openMessageThread(null, state.messageForm.professionalId);
				return;
			}
			if (isProfessional() && state.messageForm.patientId) {
				await openMessageThread(state.messageForm.patientId, null);
				return;
			}
			resetActionMessages();
			state.selectedMessageThread = null;
			state.messages = [];
			state.messageError = null;
			state.messageForm.content = "";
		};

		const runSubmit = async (actionTargetName, action) => {
			resetActionMessages();
			state.actionTarget = actionTargetName;
			state.submitting = true;
			try {
				await action();
			} catch (error) {
				state.actionError = error.message;
			} finally {
				state.submitting = false;
			}
		};

		const submitAppointment = async () => {
			await runSubmit("appointment", async () => {
				await createAppointment({
					professionalId: Number(state.appointmentForm.professionalId),
					scheduledAt: `${state.appointmentForm.date}T${state.appointmentForm.time}`,
					reason: state.appointmentForm.reason,
					notes: state.appointmentForm.notes
				});
				resetFields(state.appointmentForm, ["date", "time", "scheduledAt", "reason", "notes"]);
				state.appointmentAvailableSlots = [];
				state.appointments = await getAppointments();
				state.actionSuccess = "La cita se ha solicitado correctamente.";
			});
		};

		const cancelAppointment = async (appointment) => {
			if (!window.confirm("¿Quieres anular esta cita?")) {
				return;
			}

			resetActionMessages();
			state.actionTarget = "appointmentCancel";
			state.cancelingAppointmentId = appointment.id;
			try {
				await cancelAppointmentRequest(appointment.id);
				state.appointments = await getAppointments();
				state.actionSuccess = "La cita se ha anulado correctamente.";
			} catch (error) {
				state.actionError = error.message;
			} finally {
				state.cancelingAppointmentId = null;
			}
		};

		const togglePrescriptionActive = async (prescription) => {
			const nextStatus = prescription.active ? "inactiva" : "activa";
			if (!window.confirm(`¿Quieres marcar esta receta como ${nextStatus}?`)) {
				return;
			}

			resetActionMessages();
			state.actionTarget = "prescriptionToggle";
			state.updatingPrescriptionId = prescription.id;
			try {
				await updatePrescriptionStatus(prescription.id, !prescription.active);
				state.prescriptions = await getPrescriptions();
				await loadPrescriptionResults({ resetMessages: false });
				state.actionSuccess = `La receta se ha marcado como ${nextStatus}.`;
			} catch (error) {
				state.actionError = error.message;
			} finally {
				state.updatingPrescriptionId = null;
			}
		};

		const submitClinicalRecord = async ({ actionTargetName, createRecord, buildRequest, form, fields, reload, successMessage }) => {
			await runSubmit(actionTargetName, async () => {
				await createRecord(buildRequest());
				resetFields(form, fields);
				await reload();
				state.actionSuccess = successMessage;
			});
		};

		const submitPrescription = async () => {
			await submitClinicalRecord({
				actionTargetName: "prescription",
				createRecord: createPrescription,
				buildRequest: () => ({
					patientId: Number(state.prescriptionFilters.patientId),
					medication: state.prescriptionForm.medication,
					dosage: state.prescriptionForm.dosage,
					instructions: state.prescriptionForm.instructions,
					expiresAt: state.prescriptionForm.expiresAt || null
				}),
				form: state.prescriptionForm,
				fields: ["medication", "dosage", "instructions", "expiresAt"],
				reload: async () => {
					state.prescriptions = await getPrescriptions();
					await loadPrescriptionResults({ resetMessages: false });
				},
				successMessage: "La receta se ha registrado correctamente."
			});
		};

		const submitMedicalReport = async () => {
			await submitClinicalRecord({
				actionTargetName: "medicalReport",
				createRecord: createMedicalReport,
				buildRequest: () => ({
					patientId: Number(state.medicalReportFilters.patientId),
					summary: state.medicalReportForm.summary,
					diagnosis: state.medicalReportForm.diagnosis,
					treatmentPlan: state.medicalReportForm.treatmentPlan
				}),
				form: state.medicalReportForm,
				fields: ["summary", "diagnosis", "treatmentPlan"],
				reload: async () => {
					state.reports = await getReports();
					await loadMedicalReportResults();
				},
				successMessage: "El informe médico se ha creado correctamente."
			});
		};

		const submitMedicalTest = async () => {
			await submitClinicalRecord({
				actionTargetName: "medicalTest",
				createRecord: createMedicalTest,
				buildRequest: () => ({
					patientId: Number(state.medicalTestFilters.patientId),
					testName: state.medicalTestForm.testName,
					result: state.medicalTestForm.result,
					performedAt: state.medicalTestForm.performedAt,
					notes: state.medicalTestForm.notes
				}),
				form: state.medicalTestForm,
				fields: ["testName", "result", "performedAt", "notes"],
				reload: loadMedicalTests,
				successMessage: "La prueba médica se ha registrado correctamente."
			});
		};

		const submitVaccine = async () => {
			await submitClinicalRecord({
				actionTargetName: "vaccine",
				createRecord: createVaccine,
				buildRequest: () => ({
					patientId: Number(state.vaccineFilters.patientId),
					name: state.vaccineForm.name,
					dose: state.vaccineForm.dose,
					administeredAt: state.vaccineForm.administeredAt,
					notes: state.vaccineForm.notes
				}),
				form: state.vaccineForm,
				fields: ["name", "dose", "administeredAt", "notes"],
				reload: loadVaccineResults,
				successMessage: "La vacuna se ha registrado correctamente."
			});
		};

		const submitMessage = async () => {
			await runSubmit("message", async () => {
				const messageRequest = {
					patientId: isProfessional() ? Number(state.messageForm.patientId) : null,
					professionalId: isPatient() ? Number(state.messageForm.professionalId) : null,
					content: state.messageForm.content
				};
				const message = await createMessage(messageRequest);
				state.messageForm.content = "";
				await loadMessageThreads();
				await openMessageThread(message.patientId, message.professionalId);
			});
		};

		const submitProfile = async () => {
			await runSubmit("profile", async () => {
				const profile = await updateProfile({
					fullName: state.profileForm.fullName,
					email: state.profileForm.email,
					documentNumber: state.profileForm.documentNumber,
					dateOfBirth: state.profileForm.dateOfBirth || null,
					insuranceNumber: state.profileForm.insuranceNumber,
					bloodType: state.profileForm.bloodType,
					allergies: state.profileForm.allergies,
					specialty: state.profileForm.specialty,
					licenseNumber: state.profileForm.licenseNumber
				});
				fillProfileForm(profile);
				state.me.fullName = profile.fullName;
				state.profileEditing = false;
				state.actionSuccess = "Tus datos se han actualizado correctamente.";
			});
		};

		const submitPassword = async () => {
			await runSubmit("password", async () => {
				await updatePassword({
					currentPassword: state.passwordForm.currentPassword,
					newPassword: state.passwordForm.newPassword
				});
				resetFields(state.passwordForm, ["currentPassword", "newPassword"]);
				state.actionSuccess = "Tu contraseña se ha actualizado correctamente.";
			});
		};

		const submitAdminUser = async () => {
			await runSubmit("adminUser", async () => {
				const updated = await updateAdminUser(state.adminUserForm.id, {
					username: state.adminUserForm.username,
					fullName: state.adminUserForm.fullName,
					email: state.adminUserForm.email,
					documentNumber: state.adminUserForm.documentNumber,
					enabled: state.adminUserForm.enabled
				});
				await loadAdminUsers();
				state.selectedAdminUser = updated;
				fillAdminUserForm(updated);
				state.actionSuccess = "El usuario se ha actualizado correctamente.";
			});
		};

		const removeAdminUser = async (user) => {
			if (!window.confirm(`¿Está seguro que quiere eliminar a ${user.fullName}?`)) {
				return;
			}

			await runSubmit("adminUserDelete", async () => {
				await deleteAdminUser(user.id);
				if (state.selectedAdminUser && state.selectedAdminUser.id === user.id) {
					resetAdminUserForm();
				}
				await loadAdminUsers();
				state.actionSuccess = "El usuario se ha eliminado correctamente.";
			});
		};

		const submitAdminUserCreate = async () => {
			await runSubmit("adminUserCreate", async () => {
				const created = await createAdminUser({
					username: state.adminUserCreateForm.username,
					password: state.adminUserCreateForm.password,
					fullName: state.adminUserCreateForm.fullName,
					email: state.adminUserCreateForm.email,
					documentNumber: state.adminUserCreateForm.documentNumber,
					role: state.adminUserCreateForm.role,
					specialty: state.adminUserCreateForm.specialty,
					licenseNumber: state.adminUserCreateForm.licenseNumber,
					enabled: state.adminUserCreateForm.enabled
				});
				resetAdminUserCreateForm();
				await loadAdminUsers();
				state.selectedAdminUser = created;
				fillAdminUserForm(created);
				state.actionSuccess = "El usuario se ha creado correctamente.";
			});
		};

		return {
			PAGES,
			ROUTES,
			state,
			normalizeStatus,
			formatAppointmentStatus,
			isPatient,
			isProfessional,
			isAdmin,
			formatRole,
			formatInsurance,
			formatDocumentNumber,
			formatPatientSummary,
			formatProfessionalSummary,
			orderedAdminUsers,
			formatDate,
			formatTime,
			orderedPrescriptions,
			orderedPrescriptionResults,
			orderedReports,
			orderedMedicalReportResults,
			orderedMedicalTests,
			orderedDashboardMedicalTests,
			orderedVaccineResults,
			orderedPatientOverviewMedicalTests,
			orderedPatientOverviewReports,
			orderedPatientOverviewVaccines,
			dashboardAlerts,
			upcomingProfessionalAppointments,
			orderedPatientAppointments,
			calendarMonthLabel,
			professionalCalendarDays,
			changeCalendarMonth,
			selectCalendarDay,
			selectedCalendarAppointments,
			selectedCalendarDateLabel,
			selectedMedicalTestPatientName,
			selectedPrescriptionPatientName,
			selectedMedicalReportPatientName,
			selectedVaccinePatientName,
			messageThreadKey,
			selectedMessageThreadKey,
			messageContactOptions,
			formatMessageContact,
			visibleItems,
			hasMoreItems,
			showMoreItems,
			selectedMessageThreadTitle,
			filteredPatients,
			setPage,
			editProfile,
			editAdminUser,
			cancelAdminUserEdit,
			cancelProfileEdit,
			loadPrescriptionResults,
			loadMedicalReportResults,
			loadMedicalTests,
			loadVaccineResults,
			loadMessageThreads,
			loadAppointmentAvailableSlots,
			loadAdminUsers,
			loadPatientOverview,
			downloadPatientPdf,
			downloadMyClinicalPdf,
			cancelAppointment,
			togglePrescriptionActive,
			submitAppointment,
			submitMedicalReport,
			submitMedicalTest,
			submitPassword,
			submitProfile,
			submitAdminUser,
			removeAdminUser,
			submitAdminUserCreate,
			submitVaccine,
			submitMessage,
			openMessageThread,
			openSelectedMessageThread,
			submitPrescription
		};
	},
	template: `
		<div>
			<header class="topbar" v-if="!state.loading && !state.error && state.me">
				<div class="topbar-brand">
					<img class="app-logo" src="/img/logo.png" alt="Medical Manager">
					<div>
						<h1>Portal de Gestión Médica</h1>
						<p>{{ state.me.fullName }} ({{ state.me.username }})</p>
					</div>
				</div>
				<div class="topbar-actions">
					<div class="badge">{{ formatRole(state.me.role) }}</div>
					<p-button class="logout-button topbar-prime-button" label="Perfil" unstyled type="button" @click="setPage(PAGES.profile, ROUTES.profile)"></p-button>
					<form action="/logout" method="post">
						<p-button class="logout-button topbar-prime-button" label="Salir" unstyled type="submit"></p-button>
					</form>
				</div>
			</header>

			<div class="loading" v-if="state.loading">Cargando datos clínicos...</div>
			<div class="loading" v-else-if="state.error">{{ state.error }}</div>

			${adminUsersTemplate}

			${dashboardTemplate}

			${alertsTemplate}

			${appointmentsTemplate}

			${prescriptionsTemplate}

			${medicalReportsTemplate}

			${medicalTestsTemplate}

			${patientsTemplate}

			${patientStatusTemplate}

			${profileTemplate}

			${vaccinesTemplate}

			${messagesTemplate}
		</div>

	`
	});

	app.use(PrimeVue.config.default, { unstyled: true });
	app.component("p-button", PrimeVue.button);
	app.component("p-input-text", PrimeVue.inputtext);

	return app;
}

