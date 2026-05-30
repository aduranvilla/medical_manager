import { resetFields } from "../../utils/form-helpers.js";
import {
	API_BASE,
	createMedicalReport,
	createMedicalTest,
	createPrescription,
	createVaccine,
	getPrescriptionsPage,
	getReportsPage,
	updatePrescriptionStatus
} from "../../services/portal-api-service.js";
import { confirmAction, redirectTo } from "../../services/browser-service.js";
import { pageContent } from "../page-content.js";

export function useClinicalRecordActions(state, {
	resetActionMessages,
	runSubmit,
	loadMedicalTests,
	loadPrescriptionResults,
	loadMedicalReportResults,
	loadVaccineResults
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

	const togglePrescriptionActive = async (prescription) => {
		const nextStatus = prescription.active ? "inactiva" : "activa";
		if (!confirmAction(`¿Quieres marcar esta receta como ${nextStatus}?`)) {
			return;
		}

		resetActionMessages();
		state.actionTarget = "prescriptionToggle";
		state.updatingPrescriptionId = prescription.id;
		try {
			await updatePrescriptionStatus(prescription.id, !prescription.active);
			state.prescriptions = pageContent(await getPrescriptionsPage());
			await loadPrescriptionResults({ resetMessages: false });
			state.actionSuccess = `La receta se ha marcado como ${nextStatus}.`;
		} catch (error) {
			state.actionError = error.message;
		} finally {
			state.updatingPrescriptionId = null;
		}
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
				expiresAt: state.prescriptionForm.expiresAt || null
			}),
			form: state.prescriptionForm,
			fields: ["medication", "dosage", "instructions", "expiresAt"],
			reload: async () => {
				state.prescriptions = pageContent(await getPrescriptionsPage());
				await loadPrescriptionResults({ resetMessages: false });
			},
			successMessage: "La receta se ha registrado correctamente."
		});
	};

	const submitMedicalReport = async () => {
		await submitClinicalRecord({
			actionTargetName: "medicalReport",
			createRecord: createMedicalReport,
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
			},
			successMessage: "El informe médico se ha creado correctamente."
		});
	};

	const submitMedicalTest = async () => {
		await submitClinicalRecord({
			actionTargetName: "medicalTest",
			createRecord: createMedicalTest,
			buildRequest: () => ({
				patientId: Number(state.medicalTestFilters.patientId),
				testName: state.medicalTestForm.testName,
				result: state.medicalTestForm.result,
				performedAt: state.medicalTestForm.performedAt,
				notes: state.medicalTestForm.notes
			}),
			form: state.medicalTestForm,
			fields: ["testName", "result", "performedAt", "notes"],
			reload: loadMedicalTests,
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
			reload: loadVaccineResults,
			successMessage: "La vacuna se ha registrado correctamente."
		});
	};

	return {
		downloadPatientPdf,
		downloadMyClinicalPdf,
		togglePrescriptionActive,
		submitPrescription,
		submitMedicalReport,
		submitMedicalTest,
		submitVaccine
	};
}
