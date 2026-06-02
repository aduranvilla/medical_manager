import { pageContent } from "./page-content.js";
import {
	getAlertsPage,
	getAdminUsersPage,
	getAppointmentAvailableSlotsPage,
	getAppointmentsPage,
	getMe,
	getMessageThreadsPage,
	getMedicalTestsPage,
	getPatientsPage,
	getPatientDetails,
	getPrescriptionsPage,
	getProfile,
	getProfessionalsPage,
	getReportsPage,
	getVaccinesPage
} from "../services/portal-api-service.js";

export function usePortalLoaders(state, {
	isPatient,
	isProfessional,
	resetActionMessages,
	fillProfileForm
}) {
	const loadFilteredList = async (listStateKey, errorStateKey, filters, listFetcher) => {
		state[errorStateKey] = null;
		if (!Object.values(filters).some(Boolean)) {
			state[listStateKey] = [];
			return;
		}

		try {
			state[listStateKey] = pageContent(await listFetcher(filters));
		} catch (error) {
			state[listStateKey] = [];
			state[errorStateKey] = error.message;
		}
	};

	const loadAdminUsers = async () => {
		state.adminUserError = null;
		try {
			state.adminUsers = pageContent(await getAdminUsersPage());
		} catch (error) {
			state.adminUsers = [];
			state.adminUserError = error.message;
		}
	};

	const loadMedicalTests = async () => {
		await loadFilteredList("medicalTests", "medicalTestError", {
			patientId: isProfessional() ? state.medicalTestFilters.patientId : "",
			professionalId: isPatient() ? state.medicalTestFilters.professionalId : ""
		}, getMedicalTestsPage);
	};

	const loadPrescriptionResults = async ({ resetMessages = true } = {}) => {
		if (resetMessages) {
			resetActionMessages();
		}

		await loadFilteredList("prescriptionResults", "prescriptionResultError", {
			patientId: state.prescriptionFilters.patientId
		}, getPrescriptionsPage);
	};

	const loadMedicalReportResults = async () => {
		await loadFilteredList("medicalReportResults", "medicalReportResultError", {
			patientId: state.medicalReportFilters.patientId
		}, getReportsPage);
	};

	const loadVaccineResults = async () => {
		if (isPatient()) {
			state.vaccineResultError = null;
			try {
				state.vaccineResults = pageContent(await getVaccinesPage());
			} catch (error) {
				state.vaccineResults = [];
				state.vaccineResultError = error.message;
			}
			return;
		}

		await loadFilteredList("vaccineResults", "vaccineResultError", {
			patientId: state.vaccineFilters.patientId
		}, getVaccinesPage);
	};

	const loadMessageThreads = async () => {
		state.messageThreadError = null;
		try {
			state.messageThreads = pageContent(await getMessageThreadsPage());
		} catch (error) {
			state.messageThreads = [];
			state.messageThreadError = error.message;
		}
	};

	const loadAlerts = async () => {
		if (!isPatient()) {
			state.alerts = [];
			return;
		}

		state.alerts = pageContent(await getAlertsPage());
	};

	const loadAppointmentAvailableSlots = async () => {
		state.appointmentSlotError = null;
		state.appointmentForm.time = "";
		state.appointmentAvailableSlots = [];
		if (!state.appointmentForm.professionalId || !state.appointmentForm.date) {
			return;
		}

		try {
			state.appointmentAvailableSlots = pageContent(await getAppointmentAvailableSlotsPage({
				professionalId: state.appointmentForm.professionalId,
				date: state.appointmentForm.date
			}));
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
				getAppointmentsPage(filters),
				getMedicalTestsPage(filters),
				getReportsPage(filters),
				getVaccinesPage(filters)
			]);
			state.selectedPatientDetails = details;
			state.patientOverviewAppointments = pageContent(appointments);
			state.patientOverviewMedicalTests = pageContent(medicalTests);
			state.patientOverviewReports = pageContent(reports);
			state.patientOverviewVaccines = pageContent(vaccines);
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

	const loadPortalData = async () => {
		const me = await getMe();
		state.me = me;

		if (me.role === "ADMIN") {
			await loadAdminUsers();
			fillProfileForm(await getProfile());
			return;
		}

		const [appointments, prescriptions, reports] = await Promise.all([
			getAppointmentsPage(),
			getPrescriptionsPage(),
			getReportsPage()
		]);

		state.appointments = pageContent(appointments);
		state.prescriptions = pageContent(prescriptions);
		state.reports = pageContent(reports);

		if (me.role === "PATIENT") {
			state.professionals = pageContent(await getProfessionalsPage());
			state.dashboardMedicalTests = pageContent(await getMedicalTestsPage());
			state.vaccineResults = pageContent(await getVaccinesPage());
		}

		if (me.role === "PROFESSIONAL") {
			state.patients = pageContent(await getPatientsPage());
		}

		await loadAlerts();
		await loadMessageThreads();

		fillProfileForm(await getProfile());
		await loadMedicalTests();
	};

	return {
		loadAdminUsers,
		loadMedicalTests,
		loadPrescriptionResults,
		loadMedicalReportResults,
		loadVaccineResults,
		loadMessageThreads,
		loadAlerts,
		loadAppointmentAvailableSlots,
		loadPatientOverview,
		loadPortalData
	};
}
