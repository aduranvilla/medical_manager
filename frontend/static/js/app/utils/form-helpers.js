export function resetFields(form, fields) {
	for (const field of fields) {
		if (typeof form[field] === "boolean") {
			form[field] = false;
		} else {
			form[field] = "";
		}
	}
}

function valueOrEmpty(value) {
	if (value) {
		return value;
	}
	return "";
}

function fillTextFields(form, data, fields) {
	for (const field of fields) {
		form[field] = valueOrEmpty(data[field]);
	}
}

export function fillProfileForm(form, profile) {
	fillTextFields(form, profile, [
		"username",
		"fullName",
		"email",
		"documentNumber",
		"phoneNumber",
		"dateOfBirth",
		"insuranceNumber",
		"bloodType",
		"allergies",
		"address",
		"speciality",
		"licenseNumber"
	]);
	form.hasProfileImage = Boolean(profile.hasProfileImage);
}

export function fillAdminUserForm(form, user) {
	fillTextFields(form, user, [
		"username",
		"password",
		"fullName",
		"email",
		"documentNumber",
		"phoneNumber",
		"role",
		"dateOfBirth",
		"insuranceNumber",
		"speciality",
		"licenseNumber"
	]);

	form.id = user.id;
	form.enabled = Boolean(user.enabled);
}

export function resetAdminUserForm(state) {
	state.selectedAdminUser = null;

	resetFields(state.adminUserForm, [
		"id",
		"username",
		"password",
		"fullName",
		"email",
		"documentNumber",
		"phoneNumber",
		"role",
		"dateOfBirth",
		"insuranceNumber",
		"speciality",
		"licenseNumber"
	]);

	state.adminUserForm.enabled = true;
}

export function resetAdminUserCreateForm(form) {
	resetFields(form, [
		"username",
		"password",
		"fullName",
		"email",
		"documentNumber",
		"phoneNumber",
		"dateOfBirth",
		"insuranceNumber",
		"speciality",
		"licenseNumber"
	]);

	form.role = "PATIENT";
	form.enabled = true;
}

function resetAppointmentState(state) {
	state.appointmentForm.professionalId = "";
	state.appointmentForm.date = "";
	state.appointmentForm.time = "";
	state.appointmentFilters.date = "";
	state.appointmentAvailableSlots = [];
	state.appointmentSlotError = null;
}

function resetPrescriptionState(state) {
	state.prescriptionFilters.patientId = "";
	state.prescriptionResults = [];
	state.prescriptionResultError = null;
}

function resetMedicalResultState(state, isProfessional) {
	state.medicalResultFilters.patientId = "";
	state.medicalResultFilters.professionalId = "";
	state.medicalResultActiveTab = "tests";
	state.medicalReportResultError = null;
	state.medicalTestError = null;

	if (isProfessional()) {
		state.medicalReportResults = [];
		state.medicalTests = [];
		return;
	}

	state.medicalReportResults = state.reports;
	state.medicalTests = state.dashboardMedicalTests;
}

function resetVaccineState(state, isProfessional) {
	state.vaccineFilters.patientId = "";
	state.vaccineResultError = null;

	if (isProfessional()) {
		state.vaccineResults = [];
	}
}

function resetMessageState(state) {
	state.messageForm.patientId = "";
	state.messageForm.professionalId = "";
	state.messageForm.content = "";
	state.selectedMessageConversation = null;
	state.messages = [];
	state.messageError = null;
}

function resetPatientOverviewState(state) {
	state.patientSearchQuery = "";
	state.selectedPatientDetails = null;
	state.patientOverviewAppointments = [];
	state.patientOverviewPrescriptions = [];
	state.patientOverviewMedicalTests = [];
	state.patientOverviewReports = [];
	state.patientOverviewVaccines = [];
	state.patientOverviewMetrics = null;
	state.patientOverviewError = null;
}

function resetAdminState(state) {
	state.selectedAdminUser = null;
	state.adminUserError = null;
}

function resetProfileState(state) {
	state.profileEditing = false;
	state.profileForm.imageFile = null;
}

export function resetPageSelections(state, { isProfessional }) {
	state.visibleListPages = {};
	state.selectedCalendarDate = "";

	resetAppointmentState(state);
	resetPrescriptionState(state);
	resetMedicalResultState(state, isProfessional);
	resetVaccineState(state, isProfessional);
	resetMessageState(state);
	resetPatientOverviewState(state);
	resetAdminState(state);
	resetProfileState(state);
}
