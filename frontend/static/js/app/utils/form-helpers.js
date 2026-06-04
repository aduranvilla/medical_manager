export const resetFields = (form, fields) => {
	fields.forEach((field) => {
		form[field] = typeof form[field] === "boolean" ? false : "";
	});
};

export const fillProfileForm = (form, profile) => {
	form.username = profile.username || "";
	form.fullName = profile.fullName || "";
	form.email = profile.email || "";
	form.documentNumber = profile.documentNumber || "";
	form.dateOfBirth = profile.dateOfBirth || "";
	form.insuranceNumber = profile.insuranceNumber || "";
	form.bloodType = profile.bloodType || "";
	form.allergies = profile.allergies || "";
	form.specialty = profile.specialty || "";
	form.licenseNumber = profile.licenseNumber || "";
};

export const fillAdminUserForm = (form, user) => {
	form.id = user.id;
	form.username = user.username || "";
	form.fullName = user.fullName || "";
	form.email = user.email || "";
	form.documentNumber = user.documentNumber || "";
	form.role = user.role || "";
	form.enabled = Boolean(user.enabled);
};

export const resetAdminUserForm = (state) => {
	state.selectedAdminUser = null;
	state.adminUserForm.id = "";
	state.adminUserForm.username = "";
	state.adminUserForm.fullName = "";
	state.adminUserForm.email = "";
	state.adminUserForm.documentNumber = "";
	state.adminUserForm.role = "";
	state.adminUserForm.enabled = true;
};

export const resetAdminUserCreateForm = (form) => {
	form.username = "";
	form.password = "";
	form.fullName = "";
	form.email = "";
	form.documentNumber = "";
	form.role = "PATIENT";
	form.specialty = "";
	form.licenseNumber = "";
	form.enabled = true;
};

export const resetPageSelections = (state, { isProfessional }) => {
	state.visibleListPages = {};
	state.appointmentForm.professionalId = "";
	state.appointmentForm.date = "";
	state.appointmentForm.time = "";
	state.appointmentFilters.date = "";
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
	state.hidePatientSearchCard = false;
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
	state.patientOverviewPrescriptions = [];
	state.patientOverviewMedicalTests = [];
	state.patientOverviewReports = [];
	state.patientOverviewVaccines = [];
	state.patientOverviewMetrics = null;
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
