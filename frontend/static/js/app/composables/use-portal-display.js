import { LIST_PAGE_SIZE, QUICK_NOTE_PAGE_SIZE, UPCOMING_APPOINTMENT_LIMIT } from "../core/constants.js";
import {
	calendarMonthLabel as buildCalendarMonthLabel,
	professionalCalendarDays as buildProfessionalCalendarDays
} from "../utils/calendar.js";
import {
	dateKey,
	formatDate,
	formatPatientSummary,
	formatProfessionalSummary,
	sortByDateDesc
} from "../utils/formatters.js";

export function usePortalDisplay(state, { isPatient }) {
	const orderedAdminUsers = () => [...state.adminUsers].sort((left, right) => left.fullName.localeCompare(right.fullName));
	const orderedPrescriptions = () => sortByDateDesc(state.prescriptions, "issuedAt");
	const orderedPrescriptionResults = () => sortByDateDesc(state.prescriptionResults, "issuedAt");
	const prescriptionStatusLabel = (prescription) => {
		if (prescription.status === "CRONICA" || prescription.chronic) {
			return "CRÓNICA";
		}
		if (prescription.status === "CADUCADA" || !prescription.active) {
			return "CADUCADA";
		}
		return "VIGENTE";
	};
	const prescriptionStatusClass = (prescription) => {
		if (prescription.status === "CRONICA" || prescription.chronic) {
			return "prescription-chronic";
		}
		if (prescription.status === "CADUCADA" || !prescription.active) {
			return "prescription-expired";
		}
		return "prescription-current";
	};
	const prescriptionExpirationLabel = (prescription) => prescription.chronic || !prescription.expiresAt
		? "No caduca"
		: formatDate(prescription.expiresAt);
	const orderedReports = () => sortByDateDesc(state.reports, "createdAt");
	const orderedMedicalReportResults = () => sortByDateDesc(state.medicalReportResults, "createdAt");
	const orderedMedicalTests = () => sortByDateDesc(state.medicalTests, "performedAt");
	const orderedDashboardMedicalTests = () => sortByDateDesc(state.dashboardMedicalTests, "performedAt");
	const orderedVaccineResults = () => sortByDateDesc(state.vaccineResults, "administeredAt");
	const orderedPatientOverviewPrescriptions = () => sortByDateDesc(state.patientOverviewPrescriptions, "issuedAt");
	const orderedPatientOverviewMedicalTests = () => sortByDateDesc(state.patientOverviewMedicalTests, "performedAt");
	const orderedPatientOverviewReports = () => sortByDateDesc(state.patientOverviewReports, "createdAt");
	const orderedPatientOverviewVaccines = () => sortByDateDesc(state.patientOverviewVaccines, "administeredAt");
	const dashboardAlerts = () => state.alerts.slice(0, 5);
	const visibleQuickNotes = () => {
		const start = state.quickNotePage * QUICK_NOTE_PAGE_SIZE;
		return state.quickNotes.slice(start, start + QUICK_NOTE_PAGE_SIZE);
	};
	const hasOlderQuickNotes = () => state.quickNotes.length > (state.quickNotePage + 1) * QUICK_NOTE_PAGE_SIZE;
	const hasNewerQuickNotes = () => state.quickNotePage > 0;
	const quickNoteCharacterCount = () => state.quickNoteForm.content.length;
	const appointmentStatusPriority = (appointment) => {
		if (appointment.status !== "SCHEDULED") {
			return 2;
		}
		return new Date(appointment.scheduledAt) >= new Date() ? 0 : 1;
	};

	const orderAppointmentsWithPendingFirst = (appointments) => [...appointments].sort((left, right) => {
		const leftPriority = appointmentStatusPriority(left);
		const rightPriority = appointmentStatusPriority(right);
		if (leftPriority !== rightPriority) {
			return leftPriority - rightPriority;
		}

		const leftDate = new Date(left.scheduledAt);
		const rightDate = new Date(right.scheduledAt);
		return leftPriority === 0 ? leftDate - rightDate : rightDate - leftDate;
	});

	const upcomingProfessionalAppointments = () => {
		const now = new Date();
		return state.appointments
			.filter((appointment) => appointment.status === "SCHEDULED" && new Date(appointment.scheduledAt) >= now)
			.sort((left, right) => new Date(left.scheduledAt) - new Date(right.scheduledAt))
			.slice(0, UPCOMING_APPOINTMENT_LIMIT);
	};

	const orderedPatientAppointments = () => orderAppointmentsWithPendingFirst(state.appointments);
	const orderedPatientOverviewAppointments = () => orderAppointmentsWithPendingFirst(state.patientOverviewAppointments);
	const orderedProfessionalAppointments = () => orderAppointmentsWithPendingFirst(state.appointments);
	const filteredProfessionalAppointments = () => {
		const appointments = orderedProfessionalAppointments();
		return state.appointmentFilters.date
			? appointments.filter((appointment) => dateKey(appointment.scheduledAt) === state.appointmentFilters.date)
			: appointments;
	};

	const calendarMonthLabel = () => buildCalendarMonthLabel(state.calendarYear, state.calendarMonth);
	const professionalCalendarDays = () => buildProfessionalCalendarDays({
		year: state.calendarYear,
		monthIndex: state.calendarMonth,
		appointments: state.appointments
	});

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
	const selectedCalendarAppointmentCount = () => selectedCalendarAppointments().length;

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
	const unreadMessageThreadCount = () => state.messageThreads.filter((thread) => Number(thread.unreadCount || 0) > 0).length;
	const orderedPatients = () => [...state.patients].sort((left, right) =>
		left.fullName.localeCompare(right.fullName, "es", { sensitivity: "base" })
	);
	const totalListPages = (records, pageSize = LIST_PAGE_SIZE) => Math.max(1, Math.ceil(records.length / pageSize));
	const currentListPage = (listKey, records, pageSize = LIST_PAGE_SIZE) =>
		Math.min(state.visibleListPages[listKey] || 0, totalListPages(records, pageSize) - 1);
	const visibleItems = (listKey, records, pageSize = LIST_PAGE_SIZE) => {
		const page = currentListPage(listKey, records, pageSize);
		const start = page * pageSize;
		return records.slice(start, start + pageSize);
	};
	const hasListPagination = (records, pageSize = LIST_PAGE_SIZE) => records.length > pageSize;
	const listPaginationPages = (records, pageSize = LIST_PAGE_SIZE) =>
		Array.from({ length: totalListPages(records, pageSize) }, (_, index) => index);
	const isFirstListPage = (listKey, records, pageSize = LIST_PAGE_SIZE) =>
		currentListPage(listKey, records, pageSize) === 0;
	const isLastListPage = (listKey, records, pageSize = LIST_PAGE_SIZE) =>
		currentListPage(listKey, records, pageSize) >= totalListPages(records, pageSize) - 1;

	const setListPage = (listKey, page, records, pageSize = LIST_PAGE_SIZE) => {
		state.visibleListPages[listKey] = Math.min(Math.max(page, 0), totalListPages(records, pageSize) - 1);
	};

	const showPreviousListPage = (listKey, records, pageSize = LIST_PAGE_SIZE) => {
		setListPage(listKey, currentListPage(listKey, records, pageSize) - 1, records, pageSize);
	};

	const showNextListPage = (listKey, records, pageSize = LIST_PAGE_SIZE) => {
		setListPage(listKey, currentListPage(listKey, records, pageSize) + 1, records, pageSize);
	};

	const selectedMessageThreadTitle = () => {
		if (!state.selectedMessageThread) {
			return "Seleccione una conversación";
		}
		return isPatient() ? state.selectedMessageThread.professionalName : state.selectedMessageThread.patientName;
	};

	const filteredPatients = () => {
		const patients = orderedPatients();
		const query = state.patientSearchQuery.trim().toLowerCase();
		return query
			? patients.filter((patient) => {
				const fullName = patient.fullName.toLowerCase();
				const documentNumber = (patient.documentNumber || "").toLowerCase();
				const insuranceNumber = (patient.insuranceNumber || "").toLowerCase();
				return fullName.includes(query) || documentNumber.includes(query) || insuranceNumber.includes(query);
			})
			: patients;
	};

	return {
		orderedAdminUsers,
		orderedPrescriptions,
		orderedPrescriptionResults,
		prescriptionStatusLabel,
		prescriptionStatusClass,
		prescriptionExpirationLabel,
		orderedReports,
		orderedMedicalReportResults,
		orderedMedicalTests,
		orderedDashboardMedicalTests,
		orderedVaccineResults,
		orderedPatientOverviewPrescriptions,
		orderedPatientOverviewMedicalTests,
		orderedPatientOverviewReports,
		orderedPatientOverviewVaccines,
		dashboardAlerts,
		visibleQuickNotes,
		hasOlderQuickNotes,
		hasNewerQuickNotes,
		quickNoteCharacterCount,
		upcomingProfessionalAppointments,
		orderedPatientAppointments,
		orderedPatientOverviewAppointments,
		orderedProfessionalAppointments,
		filteredProfessionalAppointments,
		calendarMonthLabel,
		professionalCalendarDays,
		changeCalendarMonth,
		selectCalendarDay,
		selectedCalendarAppointments,
		selectedCalendarAppointmentCount,
		selectedCalendarDateLabel,
		selectedPatientName,
		selectedProfessionalName,
		selectedMedicalTestPatientName,
		selectedPrescriptionPatientName,
		selectedMedicalReportPatientName,
		selectedVaccinePatientName,
		messageThreadKey,
		selectedMessageThreadKey,
		messageContactOptions,
		formatMessageContact,
		unreadMessageThreadCount,
		orderedPatients,
		visibleItems,
		currentListPage,
		hasListPagination,
		isFirstListPage,
		isLastListPage,
		listPaginationPages,
		setListPage,
		showPreviousListPage,
		showNextListPage,
		selectedMessageThreadTitle,
		filteredPatients
	};
}
