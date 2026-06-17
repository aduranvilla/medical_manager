import { LIST_PAGE_SIZE, QUICK_NOTE_PAGE_SIZE, FUTURE_APPOINTMENT_LIMIT } from "../core/constants.js";
import {
	dateKey,
	formatDate,
	formatPatientSummary,
	formatProfessionalSummary,
	sortByDateDesc
} from "../utils/formatters.js";

export function usePortalDisplay(state, { isPatient }) {
	function orderedUsers() {
		const users = [...state.adminUsers];
		users.sort(function (left, right) {
			return left.fullName.localeCompare(right.fullName);
		});
		return users;
	}

	function adminSearchText(value) {
		if (value) {
			return value.toLowerCase();
		}
		return "";
	}

	function userMatchesSearch(user, query) {
		const username = adminSearchText(user.username);
		const documentNumber = adminSearchText(user.documentNumber);
		const fullName = adminSearchText(user.fullName);
		const email = adminSearchText(user.email);
		return username.includes(query)
			|| documentNumber.includes(query)
			|| fullName.includes(query)
			|| email.includes(query);
	}

	function filteredUsers() {
		const users = orderedUsers();
		const query = state.adminUserSearchQuery.trim().toLowerCase();
		const role = state.adminUserRoleFilter;
		const filteredUsers = [];

		for (const user of users) {
			if (query && !userMatchesSearch(user, query)) {
				continue;
			}
			if (role && user.role !== role) {
				continue;
			}
			filteredUsers.push(user);
		}
		return filteredUsers;
	}

	function orderedPrescriptions() {
		return sortByDateDesc(state.prescriptions, "issuedAt");
	}

	function orderedPrescriptionResults() {
		return sortByDateDesc(state.prescriptionResults, "issuedAt");
	}

	function isChronicPrescription(prescription) {
		return prescription.status === "CRONICA" || prescription.chronic;
	}

	function isExpiredPrescription(prescription) {
		return prescription.status === "CADUCADA" || !prescription.active;
	}

	function prescriptionStatusLabel(prescription) {
		if (isChronicPrescription(prescription)) {
			return "CRÓNICA";
		}
		if (isExpiredPrescription(prescription)) {
			return "CADUCADA";
		}
		return "VIGENTE";
	}

	function prescriptionStatusClass(prescription) {
		if (isChronicPrescription(prescription)) {
			return "prescription-chronic";
		}
		if (isExpiredPrescription(prescription)) {
			return "prescription-expired";
		}
		return "prescription-current";
	}

	function prescriptionExpirationLabel(prescription) {
		if (prescription.chronic || !prescription.expiresAt) {
			return "No caduca";
		}
		return formatDate(prescription.expiresAt);
	}

	function orderedReports() {
		return sortByDateDesc(state.reports, "createdAt");
	}

	function orderedMedicalReportResults() {
		return sortByDateDesc(state.medicalReportResults, "createdAt");
	}

	function orderedMedicalTests() {
		return sortByDateDesc(state.medicalTests, "performedAt");
	}

	function orderedDashboardMedicalTests() {
		return sortByDateDesc(state.dashboardMedicalTests, "performedAt");
	}

	function orderedVaccineResults() {
		return sortByDateDesc(state.vaccineResults, "administeredAt");
	}

	function orderedPatientSummaryPrescriptions() {
		return sortByDateDesc(state.patientOverviewPrescriptions, "issuedAt");
	}

	function orderedPatientSummaryMedicalTests() {
		return sortByDateDesc(state.patientOverviewMedicalTests, "performedAt");
	}

	function orderedPatientSummaryReports() {
		return sortByDateDesc(state.patientOverviewReports, "createdAt");
	}

	function orderedPatientSummaryVaccines() {
		return sortByDateDesc(state.patientOverviewVaccines, "administeredAt");
	}

	function dashboardAlerts() {
		return state.alerts.slice(0, 5);
	}

	function visibleQuickNotes() {
		const start = state.quickNotePage * QUICK_NOTE_PAGE_SIZE;
		const end = start + QUICK_NOTE_PAGE_SIZE;
		return state.quickNotes.slice(start, end);
	}

	function hasOlderQuickNotes() {
		const nextPageStart = (state.quickNotePage + 1) * QUICK_NOTE_PAGE_SIZE;
		return state.quickNotes.length > nextPageStart;
	}

	function hasNewerQuickNotes() {
		return state.quickNotePage > 0;
	}

	function quickNoteCharacterCount() {
		return state.quickNoteForm.content.length;
	}

	function appointmentDate(appointment) {
		return new Date(appointment.scheduledAt);
	}

	function isScheduledAppointment(appointment) {
		return appointment.status === "SCHEDULED";
	}

	function isFutureAppointment(appointment, now) {
		return isScheduledAppointment(appointment) && appointmentDate(appointment) >= now;
	}

	function appointmentStatusPriority(appointment) {
		if (!isScheduledAppointment(appointment)) {
			return 2;
		}
		if (appointmentDate(appointment) >= new Date()) {
			return 0;
		}
		return 1;
	}

	function sortAppointmentsByDateAsc(appointments) {
		const orderedAppointments = [...appointments];
		orderedAppointments.sort(function (left, right) {
			return appointmentDate(left) - appointmentDate(right);
		});
		return orderedAppointments;
	}

	function orderAppointments(appointments) {
		const orderedAppointments = [...appointments];
		orderedAppointments.sort(function (left, right) {
			const leftPriority = appointmentStatusPriority(left);
			const rightPriority = appointmentStatusPriority(right);
			if (leftPriority !== rightPriority) {
				return leftPriority - rightPriority;
			}

			const leftDate = appointmentDate(left);
			const rightDate = appointmentDate(right);
			if (leftPriority === 0) {
				return leftDate - rightDate;
			}
			return rightDate - leftDate;
		});
		return orderedAppointments;
	}

	function futureProfessionalAppointments() {
		const now = new Date();
		const appointments = [];
		for (const appointment of state.appointments) {
			if (isFutureAppointment(appointment, now)) {
				appointments.push(appointment);
			}
		}
		return sortAppointmentsByDateAsc(appointments).slice(0, FUTURE_APPOINTMENT_LIMIT);
	}

	function orderedPatientAppointments() {
		return orderAppointments(state.appointments);
	}

	function orderedPatientSummaryAppointments() {
		return orderAppointments(state.patientOverviewAppointments);
	}

	function orderedProfessionalAppointments() {
		return orderAppointments(state.appointments);
	}

	function filteredProfessionalAppointments() {
		const appointments = orderedProfessionalAppointments();
		if (!state.appointmentFilters.date) {
			return appointments;
		}

		const filteredAppointments = [];
		for (const appointment of appointments) {
			if (dateKey(appointment.scheduledAt) === state.appointmentFilters.date) {
				filteredAppointments.push(appointment);
			}
		}
		return filteredAppointments;
	}

	function selectCalendarDate(date) {
		if (state.selectedCalendarDate === date) {
			state.selectedCalendarDate = "";
		} else {
			state.selectedCalendarDate = date;
		}
	}

	function selectedCalendarAppointments() {
		if (!state.selectedCalendarDate) {
			return [];
		}

		const appointments = [];
		for (const appointment of state.appointments) {
			const selectedDate = dateKey(appointment.scheduledAt);
			if (isScheduledAppointment(appointment) && selectedDate === state.selectedCalendarDate) {
				appointments.push(appointment);
			}
		}
		return sortAppointmentsByDateAsc(appointments);
	}

	function selectedCalendarAppointmentCount() {
		return selectedCalendarAppointments().length;
	}

	function selectedCalendarDateLabel() {
		if (!state.selectedCalendarDate) {
			return "";
		}
		const [year, month, day] = state.selectedCalendarDate.split("-");
		return `${day}-${month}-${year}`;
	}

	function selectedPersonName(records, id, emptyText) {
		for (const record of records) {
			if (String(record.id) === id) {
				return record.fullName;
			}
		}
		return emptyText;
	}

	function selectedPatientName(patientId) {
		return selectedPersonName(state.patients, patientId, "Seleccione a un paciente");
	}

	function selectedProfessionalName(professionalId) {
		return selectedPersonName(state.professionals, professionalId, "Seleccione a un profesional");
	}

	function selectedPrescriptionPatientName() {
		return selectedPatientName(state.prescriptionFilters.patientId);
	}

	function selectedVaccinePatientName() {
		return selectedPatientName(state.vaccineFilters.patientId);
	}

	function messageConversationKey(patientId, professionalId) {
		return `${patientId || ""}:${professionalId || ""}`;
	}

	function selectedMessageConversationKey() {
		if (!state.selectedMessageConversation) {
			return "";
		}
		return messageConversationKey(
			state.selectedMessageConversation.patientId,
			state.selectedMessageConversation.professionalId
		);
	}

	function messageContactOptions() {
		if (isPatient()) {
			return state.professionals;
		}
		return state.patients;
	}

	function formatMessageContact(contact) {
		if (isPatient()) {
			return formatProfessionalSummary(contact);
		}
		return formatPatientSummary(contact);
	}

	function unreadMessageConversationCount() {
		let unreadCount = 0;
		for (const conversation of state.messageConversations) {
			if (Number(conversation.unreadCount || 0) > 0) {
				unreadCount += 1;
			}
		}
		return unreadCount;
	}

	function orderedPatients() {
		const patients = [...state.patients];
		patients.sort(function (left, right) {
			return left.fullName.localeCompare(right.fullName, "es", {
				sensitivity: "base"
			});
		});
		return patients;
	}

	function totalListPages(records, pageSize = LIST_PAGE_SIZE) {
		const totalPages = Math.ceil(records.length / pageSize);
		if (totalPages < 1) {
			return 1;
		}
		return totalPages;
	}

	function currentListPage(listKey, records, pageSize = LIST_PAGE_SIZE) {
		let page = 0;
		if (state.visibleListPages[listKey] !== undefined) {
			page = state.visibleListPages[listKey];
		}
		return Math.min(page, totalListPages(records, pageSize) - 1);
	}

	function visibleItems(listKey, records, pageSize = LIST_PAGE_SIZE) {
		const page = currentListPage(listKey, records, pageSize);
		const start = page * pageSize;
		const end = start + pageSize;
		return records.slice(start, end);
	}

	function hasListPagination(records, pageSize = LIST_PAGE_SIZE) {
		return records.length > pageSize;
	}

	function listPaginationPages(records, pageSize = LIST_PAGE_SIZE) {
		const pages = [];
		const totalPages = totalListPages(records, pageSize);
		for (let index = 0; index < totalPages; index++) {
			pages.push(index);
		}
		return pages;
	}

	function isFirstListPage(listKey, records, pageSize = LIST_PAGE_SIZE) {
		return currentListPage(listKey, records, pageSize) === 0;
	}

	function isLastListPage(listKey, records, pageSize = LIST_PAGE_SIZE) {
		const currentPage = currentListPage(listKey, records, pageSize);
		const lastPage = totalListPages(records, pageSize) - 1;
		return currentPage >= lastPage;
	}

	function validListPage(page, records, pageSize) {
		let selectedPage = page;
		if (selectedPage < 0) {
			selectedPage = 0;
		}

		const lastPage = totalListPages(records, pageSize) - 1;
		if (selectedPage > lastPage) {
			selectedPage = lastPage;
		}
		return selectedPage;
	}

	function setListPage(listKey, page, records, pageSize = LIST_PAGE_SIZE) {
		state.visibleListPages[listKey] = validListPage(page, records, pageSize);
	}

	function showPreviousListPage(listKey, records, pageSize = LIST_PAGE_SIZE) {
		const previousPage = currentListPage(listKey, records, pageSize) - 1;
		setListPage(listKey, previousPage, records, pageSize);
	}

	function showNextListPage(listKey, records, pageSize = LIST_PAGE_SIZE) {
		const nextPage = currentListPage(listKey, records, pageSize) + 1;
		setListPage(listKey, nextPage, records, pageSize);
	}

	function selectedMessageConversationTitle() {
		if (!state.selectedMessageConversation) {
			return "Seleccione una conversación";
		}
		if (isPatient()) {
			return state.selectedMessageConversation.professionalName;
		}
		return state.selectedMessageConversation.patientName;
	}

	function patientSearchText(value) {
		if (value) {
			return value.toLowerCase();
		}
		return "";
	}

	function patientMatchesSearch(patient, query) {
		const fullName = patientSearchText(patient.fullName);
		const documentNumber = patientSearchText(patient.documentNumber);
		const insuranceNumber = patientSearchText(patient.insuranceNumber);
		return fullName.includes(query)
			|| documentNumber.includes(query)
			|| insuranceNumber.includes(query);
	}

	function filteredPatients() {
		const patients = orderedPatients();
		const query = state.patientSearchQuery.trim().toLowerCase();
		if (!query) {
			return patients;
		}

		const filteredPatientList = [];
		for (const patient of patients) {
			if (patientMatchesSearch(patient, query)) {
				filteredPatientList.push(patient);
			}
		}
		return filteredPatientList;
	}

	return {
		orderedUsers,
		filteredUsers,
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
		orderedPatientSummaryPrescriptions,
		orderedPatientSummaryMedicalTests,
		orderedPatientSummaryReports,
		orderedPatientSummaryVaccines,
		dashboardAlerts,
		visibleQuickNotes,
		hasOlderQuickNotes,
		hasNewerQuickNotes,
		quickNoteCharacterCount,
		futureProfessionalAppointments,
		orderedPatientAppointments,
		orderedPatientSummaryAppointments,
		orderedProfessionalAppointments,
		filteredProfessionalAppointments,
		selectCalendarDate,
		selectedCalendarAppointments,
		selectedCalendarAppointmentCount,
		selectedCalendarDateLabel,
		selectedPatientName,
		selectedProfessionalName,
		selectedPrescriptionPatientName,
		selectedVaccinePatientName,
		messageConversationKey,
		selectedMessageConversationKey,
		messageContactOptions,
		formatMessageContact,
		unreadMessageConversationCount,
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
		selectedMessageConversationTitle,
		filteredPatients
	};
}
