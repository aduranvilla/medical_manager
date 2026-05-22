export const createInitialState = (currentPage) => ({
	loading: true,
	currentPage,
	error: null,
	actionError: null,
	actionSuccess: null,
	actionTarget: null,
	submitting: false,
	adminUsers: [],
	adminUserError: null,
	selectedAdminUser: null,
	cancelingAppointmentId: null,
	updatingPrescriptionId: null,
	profileEditing: false,
	me: null,
	alerts: [],
	appointments: [],
	appointmentAvailableSlots: [],
	appointmentSlotError: null,
	prescriptions: [],
	reports: [],
	dashboardMedicalTests: [],
	prescriptionResults: [],
	prescriptionResultError: null,
	medicalReportResults: [],
	medicalReportResultError: null,
	medicalTests: [],
	medicalTestError: null,
	vaccineResults: [],
	vaccineResultError: null,
	messageThreads: [],
	messages: [],
	messageThreadError: null,
	messageError: null,
	loadingMessages: false,
	visibleListCounts: {},
	patientSearchQuery: "",
	selectedPatientDetails: null,
	selectedMessageThread: null,
	patientOverviewAppointments: [],
	patientOverviewMedicalTests: [],
	patientOverviewReports: [],
	patientOverviewVaccines: [],
	patientOverviewError: null,
	loadingPatientOverview: false,
	professionals: [],
	patients: [],
	calendarYear: new Date().getFullYear(),
	calendarMonth: new Date().getMonth(),
	selectedCalendarDate: "",
	profileForm: {
		username: "",
		fullName: "",
		email: "",
		documentNumber: "",
		dateOfBirth: "",
		insuranceNumber: "",
		bloodType: "",
		allergies: "",
		specialty: "",
		licenseNumber: ""
	},
	adminUserForm: {
		id: "",
		username: "",
		fullName: "",
		email: "",
		documentNumber: "",
		role: "",
		enabled: true
	},
	adminUserCreateForm: {
		username: "",
		password: "",
		fullName: "",
		email: "",
		documentNumber: "",
		role: "PATIENT",
		specialty: "",
		licenseNumber: "",
		enabled: true
	},
	passwordForm: {
		currentPassword: "",
		newPassword: ""
	},
	appointmentForm: {
		professionalId: "",
		date: "",
		time: "",
		scheduledAt: "",
		reason: "",
		notes: ""
	},
	prescriptionForm: {
		medication: "",
		dosage: "",
		instructions: "",
		expiresAt: ""
	},
	prescriptionFilters: {
		patientId: ""
	},
	medicalReportForm: {
		summary: "",
		diagnosis: "",
		treatmentPlan: ""
	},
	medicalReportFilters: {
		patientId: ""
	},
	medicalTestForm: {
		testName: "",
		result: "",
		performedAt: "",
		notes: ""
	},
	medicalTestFilters: {
		patientId: "",
		professionalId: ""
	},
	vaccineForm: {
		name: "",
		dose: "",
		administeredAt: "",
		notes: ""
	},
	vaccineFilters: {
		patientId: ""
	},
	messageForm: {
		patientId: "",
		professionalId: "",
		content: ""
	}
});
