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
		return query
			? state.patients.filter((patient) => {
				const fullName = patient.fullName.toLowerCase();
				const documentNumber = (patient.documentNumber || "").toLowerCase();
				const insuranceNumber = (patient.insuranceNumber || "").toLowerCase();
				return fullName.includes(query) || documentNumber.includes(query) || insuranceNumber.includes(query);
			})
			: state.patients;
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
		visibleItems,
		hasMoreItems,
		showMoreItems,
		selectedMessageThreadTitle,
		filteredPatients
	};
}
