import { resetFields } from "../../utils/form-helpers.js";
import {
	API_BASE,
	createMedicalReport,
	createMedicalTest,
	createPrescription,
	createVaccine,
	uploadMedicalReportDocument,
	uploadMedicalTestDocument
} from "../../services/api.js";

const MAX_DOCUMENT_BYTES = 10 * 1024 * 1024;
const PDF_DOCUMENT_ERROR = "El PDF no puede superar 10 MB";

function validateDocumentFile(file) {
	if (!file) {
		return null;
	}
	if (file.size > MAX_DOCUMENT_BYTES) {
		return PDF_DOCUMENT_ERROR;
	}
	if (file.type && file.type !== "application/pdf") {
		return "Solo se permiten archivos PDF";
	}
	return null;
}

export function useClinicalRecordActions(state, {
	resetActionMessages,
	runSubmit,
	loadMedicalTests,
	loadPrescriptions,
	loadMedicalReports,
	loadVaccines
}) {
	function downloadUrl(url) {
		window.location.href = url;
	}

	function downloadPatientPdf() {
		if (!state.selectedPatientDetails) {
			return;
		}
		downloadUrl(`${API_BASE}/patients/${state.selectedPatientDetails.id}/document`);
	}

	function downloadMyClinicalPdf() {
		downloadUrl(`${API_BASE}/patients/me/document`);
	}

	function downloadMedicalReportDocument(report) {
		downloadUrl(`${API_BASE}/medical-reports/${report.id}/document`);
	}

	function downloadMedicalTestDocument(medicalTest) {
		downloadUrl(`${API_BASE}/medical-tests/${medicalTest.id}/document`);
	}

	function setDocumentError(actionTargetName, message) {
		resetActionMessages();
		state.actionTarget = actionTargetName;
		state.actionError = message;
	}

	function selectedInputFile(event) {
		if (event.target.files[0]) {
			return event.target.files[0];
		}
		return null;
	}

	function selectDocument(event, form, actionTargetName) {
		const file = selectedInputFile(event);
		const error = validateDocumentFile(file);

		if (error) {
			form.documentFile = null;
			event.target.value = "";
			setDocumentError(actionTargetName, error);
			return;
		}

		form.documentFile = file;
		resetActionMessages();
	}

	function selectMedicalReportDocument(event) {
		selectDocument(event, state.medicalReportForm, "medicalReport");
	}

	function selectMedicalTestDocument(event) {
		selectDocument(event, state.medicalTestForm, "medicalTest");
	}

	function clearDocument(form, inputId) {
		form.documentFile = null;

		const input = document.getElementById(inputId);
		if (input) {
			input.value = "";
		}
	}

	function clearMedicalReportDocument() {
		clearDocument(state.medicalReportForm, "medical-report-document");
	}

	function clearMedicalTestDocument() {
		clearDocument(state.medicalTestForm, "medical-test-document");
	}

	async function submitClinicalRecord({
											actionTargetName,
											createRecord,
											buildRequest,
											form,
											fields,
											reload,
											successMessage
										}) {
		await runSubmit(actionTargetName, async function () {
			await createRecord(buildRequest());
			resetFields(form, fields);
			await reload();
			state.actionSuccess = successMessage;
		});
	}

	function prescriptionExpirationDate() {
		if (!state.prescriptionForm.expiresAt) {
			return null;
		}
		if (state.prescriptionForm.chronic) {
			return null;
		}
		return state.prescriptionForm.expiresAt;
	}

	function prescriptionRequest() {
		return {
			patientId: Number(state.prescriptionFilters.patientId),
			medication: state.prescriptionForm.medication,
			dosage: state.prescriptionForm.dosage,
			instructions: state.prescriptionForm.instructions,
			expiresAt: prescriptionExpirationDate(),
			chronic: state.prescriptionForm.chronic
		};
	}

	async function reloadPrescriptions() {
		await loadPrescriptions({ resetMessages: false });
	}

	async function submitPrescription() {
		await submitClinicalRecord({
			actionTargetName: "prescription",
			createRecord: createPrescription,
			buildRequest: prescriptionRequest,
			form: state.prescriptionForm,
			fields: ["medication", "dosage", "instructions", "expiresAt", "chronic"],
			reload: reloadPrescriptions,
			successMessage: "La receta se ha registrado correctamente."
		});
	}

	function medicalReportRequest() {
		return {
			patientId: Number(state.medicalResultFilters.patientId),
			summary: state.medicalReportForm.summary,
			diagnosis: state.medicalReportForm.diagnosis,
			treatmentPlan: state.medicalReportForm.treatmentPlan
		};
	}

	async function createMedicalReportWithDocument(request) {
		const file = state.medicalReportForm.documentFile;
		const documentError = validateDocumentFile(file);

		if (documentError) {
			throw new Error(documentError);
		}

		const medicalReport = await createMedicalReport(request);

		if (file) {
			await uploadMedicalReportDocument(medicalReport.id, file);
		}

		state.medicalReportForm.documentFile = null;
	}

	async function submitMedicalReport() {
		await submitClinicalRecord({
			actionTargetName: "medicalReport",
			createRecord: createMedicalReportWithDocument,
			buildRequest: medicalReportRequest,
			form: state.medicalReportForm,
			fields: ["summary", "diagnosis", "treatmentPlan"],
			reload: loadMedicalReports,
			successMessage: "El informe médico se ha creado correctamente."
		});
	}

	function medicalTestRequest() {
		return {
			patientId: Number(state.medicalResultFilters.patientId),
			testName: state.medicalTestForm.testName,
			result: state.medicalTestForm.result,
			performedAt: state.medicalTestForm.performedAt,
			notes: state.medicalTestForm.notes
		};
	}

	async function createMedicalTestWithDocument(request) {
		const file = state.medicalTestForm.documentFile;
		const documentError = validateDocumentFile(file);

		if (documentError) {
			throw new Error(documentError);
		}

		const medicalTest = await createMedicalTest(request);

		if (file) {
			await uploadMedicalTestDocument(medicalTest.id, file);
		}

		state.medicalTestForm.documentFile = null;
	}

	async function submitMedicalTest() {
		await submitClinicalRecord({
			actionTargetName: "medicalTest",
			createRecord: createMedicalTestWithDocument,
			buildRequest: medicalTestRequest,
			form: state.medicalTestForm,
			fields: ["testName", "result", "performedAt", "notes"],
			reload: loadMedicalTests,
			successMessage: "La prueba médica se ha registrado correctamente."
		});
	}

	function vaccineRequest() {
		return {
			patientId: Number(state.vaccineFilters.patientId),
			name: state.vaccineForm.name,
			dose: vaccineDose(),
			administeredAt: state.vaccineForm.administeredAt,
			nextDoseAt: vaccineNextDoseAt(),
			notes: state.vaccineForm.notes
		};
	}

	function vaccineDose() {
		if (state.vaccineForm.singleDose) {
			return "Dosis única";
		}
		if (state.vaccineForm.doseType === "Otra") {
			return state.vaccineForm.customDose;
		}
		return state.vaccineForm.doseType;
	}

	function vaccineNextDoseAt() {
		if (state.vaccineForm.singleDose) {
			return null;
		}
		return state.vaccineForm.nextDoseAt || null;
	}

	async function submitVaccine() {
		await submitClinicalRecord({
			actionTargetName: "vaccine",
			createRecord: createVaccine,
			buildRequest: vaccineRequest,
			form: state.vaccineForm,
			fields: ["name", "singleDose", "doseType", "customDose", "administeredAt", "nextDoseAt", "notes"],
			reload: loadVaccines,
			successMessage: "La vacuna se ha registrado correctamente."
		});
	}

	return {
		downloadPatientPdf,
		downloadMyClinicalPdf,
		downloadMedicalReportDocument,
		downloadMedicalTestDocument,
		selectMedicalReportDocument,
		selectMedicalTestDocument,
		clearMedicalReportDocument,
		clearMedicalTestDocument,
		submitPrescription,
		submitMedicalReport,
		submitMedicalTest,
		submitVaccine
	};
}
