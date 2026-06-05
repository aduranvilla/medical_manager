import { pageContent } from "./page-content.js";
import {
	getAlertsPage,
	getAdminUsersPage,
	getAdminMetrics,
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
	const DIRECTORY_PAGE_SIZE = 100;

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

	const loadAdminMetrics = async () => {
		state.adminMetricsError = null;
		try {
			state.adminMetrics = await getAdminMetrics();
		} catch (error) {
			state.adminMetrics = null;
			state.adminMetricsError = error.message;
		}
	};

	const loadAdminPanel = async () => {
		await Promise.all([
			loadAdminUsers(),
			loadAdminMetrics()
		]);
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

	const pageTotalElements = (page) => Number(page?.totalElements ?? pageContent(page).length);

	const patientOverviewMetrics = ({ appointments, prescriptions, medicalTests, reports, vaccines }) => {
		const prescriptionCount = pageTotalElements(prescriptions);
		const reportCount = pageTotalElements(reports);
		const testCount = pageTotalElements(medicalTests);
		const vaccineCount = pageTotalElements(vaccines);

		return {
			totalAppointments: pageTotalElements(appointments),
			totalPrescriptions: prescriptionCount,
			totalReports: reportCount,
			totalMedicalTests: testCount,
			totalVaccines: vaccineCount,
			totalClinicalRecords: prescriptionCount + reportCount + testCount + vaccineCount,
			clinicalActivity: [
				{ label: "Recetas", value: prescriptionCount },
				{ label: "Informes", value: reportCount },
				{ label: "Pruebas", value: testCount },
				{ label: "Vacunas", value: vaccineCount }
			]
		};
	};

	const loadPatientOverview = async (patientId) => {
		resetActionMessages();
		state.patientOverviewError = null;
		state.loadingPatientOverview = true;
		try {
			const filters = { patientId };
			const [details, appointments, prescriptions, medicalTests, reports, vaccines] = await Promise.all([
				getPatientDetails(patientId),
				getAppointmentsPage(filters),
				getPrescriptionsPage(filters),
				getMedicalTestsPage(filters),
				getReportsPage(filters),
				getVaccinesPage(filters)
			]);
			state.selectedPatientDetails = details;
			state.patientOverviewAppointments = pageContent(appointments);
			state.patientOverviewPrescriptions = pageContent(prescriptions);
			state.patientOverviewMedicalTests = pageContent(medicalTests);
			state.patientOverviewReports = pageContent(reports);
			state.patientOverviewVaccines = pageContent(vaccines);
			state.patientOverviewMetrics = patientOverviewMetrics({ appointments, prescriptions, medicalTests, reports, vaccines });
		} catch (error) {
			state.selectedPatientDetails = null;
			state.patientOverviewAppointments = [];
			state.patientOverviewPrescriptions = [];
			state.patientOverviewMedicalTests = [];
			state.patientOverviewReports = [];
			state.patientOverviewVaccines = [];
			state.patientOverviewMetrics = null;
			state.patientOverviewError = error.message;
		} finally {
			state.loadingPatientOverview = false;
		}
	};

	const loadPortalData = async () => {
		const me = await getMe();
		state.me = me;

		if (me.role === "ADMIN") {
			await loadAdminPanel();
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
			state.professionals = pageContent(await getProfessionalsPage({ size: DIRECTORY_PAGE_SIZE }));
			state.dashboardMedicalTests = pageContent(await getMedicalTestsPage());
			state.vaccineResults = pageContent(await getVaccinesPage());
		}

		if (me.role === "PROFESSIONAL") {
			state.patients = pageContent(await getPatientsPage({ size: DIRECTORY_PAGE_SIZE }));
		}

		await loadAlerts();
		await loadMessageThreads();

		fillProfileForm(await getProfile());
		await loadMedicalTests();
	};

	return {
		loadAdminUsers,
		loadAdminMetrics,
		loadAdminPanel,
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
