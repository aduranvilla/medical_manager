export function createInitialState(currentPage) {
	return {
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
		adminUserSearchQuery: "",
		adminUserRoleFilter: "",
		adminMetrics: null,
		adminMetricsError: null,
		selectedAdminUser: null,
		cancelingAppointmentId: null,
		profileEditing: false,
		profileImageVersion: "",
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
		messageConversations: [],
		messages: [],
		messageConversationError: null,
		messageError: null,
		loadingMessages: false,
		quickNotes: [],
		quickNotePage: 0,
		visibleListPages: {},
		patientSearchQuery: "",
		selectedPatientDetails: null,
		selectedMessageConversation: null,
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
		selectedCalendarDate: "",
		profileForm: {
			username: "",
			fullName: "",
			email: "",
			documentNumber: "",
			phoneNumber: "",
			dateOfBirth: "",
			insuranceNumber: "",
			bloodType: "",
			allergies: "",
			address: "",
			speciality: "",
			licenseNumber: "",
			hasProfileImage: false,
			imageFile: null
		},
		adminUserForm: {
			id: "",
			username: "",
			password: "",
			fullName: "",
			email: "",
			documentNumber: "",
			phoneNumber: "",
			role: "",
			dateOfBirth: "",
			insuranceNumber: "",
			speciality: "",
			licenseNumber: "",
			enabled: true
		},
		adminUserCreateForm: {
			username: "",
			password: "",
			fullName: "",
			email: "",
			documentNumber: "",
			phoneNumber: "",
			role: "PATIENT",
			dateOfBirth: "",
			insuranceNumber: "",
			speciality: "",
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
			documentFile: null
		},
		medicalTestForm: {
			testName: "",
			result: "",
			performedAt: "",
			notes: "",
			documentFile: null
		},
		medicalResultFilters: {
			patientId: "",
			professionalId: ""
		},
		medicalResultActiveTab: "tests",
		vaccineForm: {
			name: "",
			singleDose: false,
			doseType: "",
			customDose: "",
			administeredAt: "",
			nextDoseAt: "",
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
	}
}
