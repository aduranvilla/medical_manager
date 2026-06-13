import {
	getAlertsPage,
	getAdminUsersPage,
	getAdminMetrics,
	getAppointmentSlotsPage,
	getAppointmentsPage,
	getMe,
	getMessageConversationsPage,
	getMedicalTestsPage,
	getPatientsPage,
	getPatientDetails,
	getPrescriptionsPage,
	getProfile,
	getProfessionalsPage,
	getReportsPage,
	getVaccinesPage
} from "../services/api.js";

const DIRECTORY_PAGE_SIZE = 100;

function pageResponse(page) {
	if (page && page.content) {
		return page.content;
	}
	return [];
}

function pageTotalElements(page) {
	if (page && page.totalElements != null) {
		return Number(page.totalElements);
	}
	return Number(pageResponse(page).length);
}

function getTotalPages(page) {
	if (page && page.totalPages != null) {
		return Number(page.totalPages);
	}
	return 1;
}

function hasAnyFilter(filters) {
	for (const value of Object.values(filters)) {
		if (value) {
			return true;
		}
	}
	return false;
}

export function usePortalLoaders(state, {
	isPatient,
	resetActionMessages,
	fillProfileForm
}) {
	async function loadList(responseStateKey, errorStateKey, filters, method) {
		state[errorStateKey] = null;

		try {
			const page = await method(filters);
			state[responseStateKey] = pageResponse(page);
		} catch (error) {
			state[responseStateKey] = [];
			state[errorStateKey] = error.message;
		}
	}

	async function loadListWithFilter(listStateKey, errorStateKey, filters, listFetcher) {
		if (!hasAnyFilter(filters)) {
			state[errorStateKey] = null;
			state[listStateKey] = [];
			return;
		}
		await loadList(listStateKey, errorStateKey, filters, listFetcher);
	}

	async function loadAllPages(method, filters = {}) {
		const firstPage = await method({
			...filters,
			page: 0
		});
		const records = [...pageResponse(firstPage)];
		const totalPages = getTotalPages(firstPage);

		for (let pageIndex = 1; pageIndex < totalPages; pageIndex += 1) {
			const nextPage = await method({
				...filters,
				page: pageIndex
			});
			records.push(...pageResponse(nextPage));
		}

		return records;
	}

	async function loadAdminUsers() {
		await loadList("adminUsers", "adminUserError", {}, getAdminUsersPage);
	}

	async function loadAdminMetrics() {
		state.adminMetricsError = null;

		try {
			state.adminMetrics = await getAdminMetrics();
		} catch (error) {
			state.adminMetrics = null;
			state.adminMetricsError = error.message;
		}
	}

	async function loadAdminPanel() {
		await loadAdminUsers();
		await loadAdminMetrics();
	}

	function resetMessages(options) {
		return options.resetMessages !== false;
	}

	async function loadPrescriptions(options = {}) {
		if (resetMessages(options)) {
			resetActionMessages();
		}

		await loadListWithFilter("prescriptionResults", "prescriptionResultError", {
			patientId: state.prescriptionFilters.patientId
		}, getPrescriptionsPage);
	}

	async function loadMedicalTests() {
		if (isPatient()) {
			await loadList("medicalTests", "medicalTestError", {
				professionalId: state.medicalResultFilters.professionalId
			}, getMedicalTestsPage);
			return;
		}

		await loadListWithFilter("medicalTests", "medicalTestError", {
			patientId: state.medicalResultFilters.patientId
		}, getMedicalTestsPage);
	}

	async function loadMedicalReports() {
		if (isPatient()) {
			await loadList("medicalReportResults", "medicalReportResultError", {
				professionalId: state.medicalResultFilters.professionalId
			}, getReportsPage);
			return;
		}

		await loadListWithFilter("medicalReportResults", "medicalReportResultError", {
			patientId: state.medicalResultFilters.patientId
		}, getReportsPage);
	}

	async function loadMedicalResults() {
		await loadMedicalTests();
		await loadMedicalReports();
	}

	async function loadVaccines() {
		if (isPatient()) {
			await loadList("vaccineResults", "vaccineResultError", {}, getVaccinesPage);
			return;
		}

		await loadListWithFilter("vaccineResults", "vaccineResultError", {
			patientId: state.vaccineFilters.patientId
		}, getVaccinesPage);
	}

	async function loadMessageConversations() {
		await loadList("messageConversations", "messageConversationError", {}, getMessageConversationsPage);
	}

	async function loadAlerts() {
		if (!isPatient()) {
			state.alerts = [];
			return;
		}

		state.alerts = pageResponse(await getAlertsPage());
	}

	function resetAppointmentSlots() {
		state.appointmentSlotError = null;
		state.appointmentForm.time = "";
		state.appointmentAvailableSlots = [];
	}

	function appointmentSlotFilter() {
		return {
			professionalId: state.appointmentForm.professionalId,
			date: state.appointmentForm.date
		};
	}

	async function loadAppointmentSlots() {
		resetAppointmentSlots();

		if (!(state.appointmentForm.professionalId && state.appointmentForm.date)) {
			return;
		}

		try {
			const page = await getAppointmentSlotsPage(appointmentSlotFilter());
			state.appointmentAvailableSlots = pageResponse(page);
		} catch (error) {
			state.appointmentSlotError = error.message;
		}
	}

	function buildPatientMetrics({ appointments, prescriptions, medicalTests, reports, vaccines }) {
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
	}

	async function loadPatientSummaryData(patientId) {
		const filters = { patientId };
		const details = await getPatientDetails(patientId);
		const appointments = await getAppointmentsPage(filters);
		const prescriptions = await getPrescriptionsPage(filters);
		const medicalTests = await getMedicalTestsPage(filters);
		const reports = await getReportsPage(filters);
		const vaccines = await getVaccinesPage(filters);

		return {
			details,
			appointments,
			prescriptions,
			medicalTests,
			reports,
			vaccines
		};
	}

	function fillPatientSummary(data) {
		state.selectedPatientDetails = data.details;
		state.patientOverviewAppointments = pageResponse(data.appointments);
		state.patientOverviewPrescriptions = pageResponse(data.prescriptions);
		state.patientOverviewMedicalTests = pageResponse(data.medicalTests);
		state.patientOverviewReports = pageResponse(data.reports);
		state.patientOverviewVaccines = pageResponse(data.vaccines);
		state.patientOverviewMetrics = buildPatientMetrics(data);
	}

	function clearPatientSummary(errorMessage) {
		state.selectedPatientDetails = null;
		state.patientOverviewAppointments = [];
		state.patientOverviewPrescriptions = [];
		state.patientOverviewMedicalTests = [];
		state.patientOverviewReports = [];
		state.patientOverviewVaccines = [];
		state.patientOverviewMetrics = null;
		state.patientOverviewError = errorMessage;
	}

	async function loadPatientSummary(patientId) {
		resetActionMessages();
		state.patientOverviewError = null;
		state.loadingPatientOverview = true;

		try {
			const data = await loadPatientSummaryData(patientId);
			fillPatientSummary(data);
		} catch (error) {
			clearPatientSummary(error.message);
		} finally {
			state.loadingPatientOverview = false;
		}
	}

	async function loadProfileForm() {
		const profile = await getProfile();
		fillProfileForm(profile);
	}

	async function loadPatientPortalData() {
		const prescriptions = await getPrescriptionsPage();
		const reports = await getReportsPage();
		const professionals = await loadAllPages(getProfessionalsPage, { size: DIRECTORY_PAGE_SIZE });
		const medicalTests = await getMedicalTestsPage();
		const vaccines = await getVaccinesPage();

		state.prescriptions = pageResponse(prescriptions);
		state.reports = pageResponse(reports);
		state.professionals = professionals;
		state.dashboardMedicalTests = pageResponse(medicalTests);
		state.vaccineResults = pageResponse(vaccines);
	}

	async function loadProfessionalPortalData() {
		state.patients = await loadAllPages(getPatientsPage, { size: DIRECTORY_PAGE_SIZE });
	}

	function fillPatientMedicalResults() {
		state.medicalReportResults = state.reports;
		state.medicalTests = state.dashboardMedicalTests;
	}

	async function loadPortalData() {
		const me = await getMe();
		state.me = me;

		if (me.role === "ADMIN") {
			await loadAdminPanel();
			await loadProfileForm();
			return;
		}

		state.appointments = pageResponse(await getAppointmentsPage());

		if (me.role === "PATIENT") {
			await loadPatientPortalData();
		}

		if (me.role === "PROFESSIONAL") {
			await loadProfessionalPortalData();
		}

		await loadMessageConversations();
		await loadAlerts();
		await loadProfileForm();

		if (me.role === "PATIENT") {
			fillPatientMedicalResults();
			return;
		}

		await loadMedicalResults();
	}

	return {
		loadAdminUsers,
		loadAdminMetrics,
		loadAdminPanel,
		loadMedicalTests,
		loadMedicalResults,
		loadPrescriptions,
		loadMedicalReports,
		loadVaccines,
		loadMessageConversations,
		loadAlerts,
		loadAppointmentSlots,
		loadPatientSummary,
		loadPortalData
	};
}
