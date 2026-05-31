import { resetFields } from "../../utils/form-helpers.js";
import {
	API_BASE,
	createMedicalReport,
	createMedicalTest,
	createPrescription,
	createVaccine,
	getPrescriptionsPage,
	getReportsPage
} from "../../services/portal-api-service.js";
import { redirectTo } from "../../services/browser-service.js";
import { pageContent } from "../page-content.js";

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
				await loadAlerts();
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
		submitPrescription,
		submitMedicalReport,
		submitMedicalTest,
		submitVaccine
	};
}
