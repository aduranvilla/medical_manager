export const createInitialState = (currentPage) => ({
	loading: true,
	currentPage,
	error: null,
	actionError: null,
	actionSuccess: null,
	actionTarget: null,
	submitting: false,
	confirmDialog: {
		open: false,
		title: "",
		message: "",
		confirmLabel: "Confirmar",
		cancelLabel: "Cancelar",
		variant: "default",
		resolver: null
	},
	adminUsers: [],
	adminUserError: null,
	adminMetrics: null,
	adminMetricsError: null,
	selectedAdminUser: null,
	cancelingAppointmentId: null,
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
	quickNotes: [],
	quickNotePage: 0,
	visibleListPages: {},
	patientSearchQuery: "",
	hidePatientSearchCard: false,
	selectedPatientDetails: null,
	selectedMessageThread: null,
	patientOverviewAppointments: [],
	patientOverviewPrescriptions: [],
	patientOverviewMedicalTests: [],
	patientOverviewReports: [],
	patientOverviewVaccines: [],
	patientOverviewMetrics: null,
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
	appointmentFilters: {
		date: ""
	},
	prescriptionForm: {
		medication: "",
		dosage: "",
		instructions: "",
		expiresAt: "",
		chronic: false
	},
	prescriptionFilters: {
		patientId: ""
	},
	medicalReportForm: {
		summary: "",
		diagnosis: "",
		treatmentPlan: "",
		attachmentFile: null
	},
	medicalReportFilters: {
		patientId: ""
	},
	medicalTestForm: {
		testName: "",
		result: "",
		performedAt: "",
		notes: "",
		attachmentFile: null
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
	},
	quickNoteForm: {
		content: ""
	}
});
