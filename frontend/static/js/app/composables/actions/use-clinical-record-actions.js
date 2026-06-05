import { resetFields } from "../../utils/form-helpers.js";
import {
	API_BASE,
	createMedicalReport,
	createMedicalTest,
	createPrescription,
	createVaccine,
	getPrescriptionsPage,
	getReportsPage,
	uploadMedicalReportAttachment,
	uploadMedicalTestAttachment
} from "../../services/portal-api-service.js";
import { redirectTo } from "../../services/browser-service.js";
import { pageContent } from "../page-content.js";

const MAX_ATTACHMENT_BYTES = 10 * 1024 * 1024;
const PDF_ATTACHMENT_ERROR = "El PDF no puede superar 10 MB";

export function useClinicalRecordActions(state, {
	resetActionMessages,
	runSubmit,
	loadMedicalTests,
	loadPrescriptionResults,
	loadMedicalReportResults,
	loadVaccineResults,
	loadAlerts
}) {
	const downloadPatientPdf = () => {
		if (!state.selectedPatientDetails) {
			return;
		}
		redirectTo(`${API_BASE}/patients/${state.selectedPatientDetails.id}/pdfs`);
	};

	const downloadMyClinicalPdf = () => {
		redirectTo(`${API_BASE}/patients/me/pdfs`);
	};

	const downloadMedicalReportAttachment = (report, attachment) => {
		redirectTo(`${API_BASE}/medical-reports/${report.id}/attachments/${attachment.id}`);
	};

	const downloadMedicalTestAttachment = (medicalTest, attachment) => {
		redirectTo(`${API_BASE}/medical-tests/${medicalTest.id}/attachments/${attachment.id}`);
	};

	const validateAttachmentFile = (file) => {
		if (!file) {
			return null;
		}
		if (file.size > MAX_ATTACHMENT_BYTES) {
			return PDF_ATTACHMENT_ERROR;
		}
		if (file.type && file.type !== "application/pdf") {
			return "Solo se permiten archivos PDF";
		}
		return null;
	};

	const setAttachmentError = (actionTargetName, message) => {
		resetActionMessages();
		state.actionTarget = actionTargetName;
		state.actionError = message;
	};

	const selectAttachment = (event, form, actionTargetName) => {
		const file = event.target.files[0] || null;
		const error = validateAttachmentFile(file);
		if (error) {
			form.attachmentFile = null;
			event.target.value = "";
			setAttachmentError(actionTargetName, error);
			return;
		}
		form.attachmentFile = file;
		resetActionMessages();
	};

	const selectMedicalReportAttachment = (event) => {
		selectAttachment(event, state.medicalReportForm, "medicalReport");
	};

	const selectMedicalTestAttachment = (event) => {
		selectAttachment(event, state.medicalTestForm, "medicalTest");
	};

	const clearAttachment = (form, inputId) => {
		form.attachmentFile = null;
		const input = document.getElementById(inputId);
		if (input) {
			input.value = "";
		}
	};

	const clearMedicalReportAttachment = () => {
		clearAttachment(state.medicalReportForm, "medical-report-attachment");
	};

	const clearMedicalTestAttachment = () => {
		clearAttachment(state.medicalTestForm, "medical-test-attachment");
	};

	const submitClinicalRecord = async ({ actionTargetName, createRecord, buildRequest, form, fields, reload, successMessage }) => {
		await runSubmit(actionTargetName, async () => {
			await createRecord(buildRequest());
			resetFields(form, fields);
			await reload();
			state.actionSuccess = successMessage;
		});
	};

	const submitPrescription = async () => {
		await submitClinicalRecord({
			actionTargetName: "prescription",
			createRecord: createPrescription,
			buildRequest: () => ({
				patientId: Number(state.prescriptionFilters.patientId),
				medication: state.prescriptionForm.medication,
				dosage: state.prescriptionForm.dosage,
				instructions: state.prescriptionForm.instructions,
				expiresAt: state.prescriptionForm.chronic ? null : state.prescriptionForm.expiresAt || null,
				chronic: state.prescriptionForm.chronic
			}),
			form: state.prescriptionForm,
			fields: ["medication", "dosage", "instructions", "expiresAt", "chronic"],
			reload: async () => {
				state.prescriptions = pageContent(await getPrescriptionsPage());
				await loadPrescriptionResults({ resetMessages: false });
				await loadAlerts();
			},
			successMessage: "La receta se ha registrado correctamente."
		});
	};

	const submitMedicalReport = async () => {
		await submitClinicalRecord({
			actionTargetName: "medicalReport",
			createRecord: async (request) => {
				const attachmentError = validateAttachmentFile(state.medicalReportForm.attachmentFile);
				if (attachmentError) {
					throw new Error(attachmentError);
				}
				const medicalReport = await createMedicalReport(request);
				if (state.medicalReportForm.attachmentFile) {
					await uploadMedicalReportAttachment(medicalReport.id, state.medicalReportForm.attachmentFile);
				}
				state.medicalReportForm.attachmentFile = null;
			},
			buildRequest: () => ({
				patientId: Number(state.medicalReportFilters.patientId),
				summary: state.medicalReportForm.summary,
				diagnosis: state.medicalReportForm.diagnosis,
				treatmentPlan: state.medicalReportForm.treatmentPlan
			}),
			form: state.medicalReportForm,
			fields: ["summary", "diagnosis", "treatmentPlan"],
			reload: async () => {
				state.reports = pageContent(await getReportsPage());
				await loadMedicalReportResults();
				await loadAlerts();
			},
			successMessage: "El informe médico se ha creado correctamente."
		});
	};

	const submitMedicalTest = async () => {
		await submitClinicalRecord({
			actionTargetName: "medicalTest",
			createRecord: async (request) => {
				const attachmentError = validateAttachmentFile(state.medicalTestForm.attachmentFile);
				if (attachmentError) {
					throw new Error(attachmentError);
				}
				const medicalTest = await createMedicalTest(request);
				if (state.medicalTestForm.attachmentFile) {
					await uploadMedicalTestAttachment(medicalTest.id, state.medicalTestForm.attachmentFile);
				}
				state.medicalTestForm.attachmentFile = null;
			},
			buildRequest: () => ({
				patientId: Number(state.medicalTestFilters.patientId),
				testName: state.medicalTestForm.testName,
				result: state.medicalTestForm.result,
				performedAt: state.medicalTestForm.performedAt,
				notes: state.medicalTestForm.notes
			}),
			form: state.medicalTestForm,
			fields: ["testName", "result", "performedAt", "notes"],
			reload: async () => {
				await loadMedicalTests();
				await loadAlerts();
			},
			successMessage: "La prueba médica se ha registrado correctamente."
		});
	};

	const submitVaccine = async () => {
		await submitClinicalRecord({
			actionTargetName: "vaccine",
			createRecord: createVaccine,
			buildRequest: () => ({
				patientId: Number(state.vaccineFilters.patientId),
				name: state.vaccineForm.name,
				dose: state.vaccineForm.dose,
				administeredAt: state.vaccineForm.administeredAt,
				notes: state.vaccineForm.notes
			}),
			form: state.vaccineForm,
			fields: ["name", "dose", "administeredAt", "notes"],
			reload: async () => {
				await loadVaccineResults();
				await loadAlerts();
			},
			successMessage: "La vacuna se ha registrado correctamente."
		});
	};

	return {
		downloadPatientPdf,
		downloadMyClinicalPdf,
		downloadMedicalReportAttachment,
		downloadMedicalTestAttachment,
		selectMedicalReportAttachment,
		selectMedicalTestAttachment,
		clearMedicalReportAttachment,
		clearMedicalTestAttachment,
		submitPrescription,
		submitMedicalReport,
		submitMedicalTest,
		submitVaccine
	};
}
