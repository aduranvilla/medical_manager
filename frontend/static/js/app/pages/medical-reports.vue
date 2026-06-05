<script>
import { usePortal } from "../composables/use-portal.js";

export default {
	setup() {
		return usePortal();
	}
};
</script>

<template>
<PageBackButton v-if="!state.loading && !state.error && state.currentPage === PAGES.medicalReports" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />

			<section class="grid professional-page-grid" v-if="!state.loading && !state.error && state.currentPage === PAGES.medicalReports">
				<article class="card card-wide professional-filter-card" v-if="isProfessional()">
					<h2>Informes médicos</h2>
					<form class="form">
						<label>
							<span>Paciente</span>
							<select v-model="state.medicalReportFilters.patientId" @change="loadMedicalReportResults" required>
								<option value="">Seleccione a un paciente</option>
								<option v-for="item in state.patients" :key="item.id" :value="String(item.id)">
									{{ formatPatientSummary(item) }}
								</option>
							</select>
						</label>
					</form>
				</article>

				<article class="card" v-if="isProfessional()">
					<h2>Informes Médicos</h2>
					<p class="empty">Añade diagnóstico, resumen y plan de tratamiento para un paciente.</p>
					<form class="form" @submit.prevent="submitMedicalReport">
						<label>
							<span>Paciente</span>
							<div class="readonly-field">{{ selectedMedicalReportPatientName() }}</div>
						</label>
						<label>
							<span>Diagnóstico</span>
							<input v-model="state.medicalReportForm.diagnosis" type="text" maxlength="500" required>
						</label>
						<label class="medical-report-summary-field">
							<span>Resumen</span>
							<textarea v-model="state.medicalReportForm.summary" rows="3" maxlength="1000" required></textarea>
						</label>
						<label class="medical-report-treatment-field">
							<span>Plan de tratamiento</span>
							<textarea v-model="state.medicalReportForm.treatmentPlan" rows="3" maxlength="1200"></textarea>
						</label>
						<label class="clinical-file-field">
							<span>Documento PDF</span>
							<span class="file-picker-button">
								Adjuntar PDF
								<input id="medical-report-attachment" type="file" accept="application/pdf" @change="selectMedicalReportAttachment">
							</span>
							<div class="file-selection-row">
								<small class="file-picker-name">
									{{ state.medicalReportForm.attachmentFile?.name || 'Ningún archivo seleccionado' }}
								</small>
								<p-button
									v-if="state.medicalReportForm.attachmentFile"
									class="button secondary-button small-button file-clear-button"
									type="button"
									@click="clearMedicalReportAttachment"
									unstyled
								>
									Quitar archivo
								</p-button>
							</div>
						</label>
						<div class="form-feedback" v-if="state.actionTarget === 'medicalReport' && state.actionSuccess">{{ state.actionSuccess }}</div>
						<div class="form-feedback error" v-if="state.actionTarget === 'medicalReport' && state.actionError">{{ state.actionError }}</div>
						<p-button class="button" type="submit" :disabled="state.submitting || !state.medicalReportFilters.patientId" unstyled>
							{{ state.submitting ? 'Guardando...' : 'Crear informe médico' }}
						</p-button>
					</form>
				</article>

				<article class="card" v-if="isProfessional()">
					<h2>Informes del paciente</h2>
					<div class="form-feedback error" v-if="state.medicalReportResultError">{{ state.medicalReportResultError }}</div>
					<ul class="list" v-else-if="state.medicalReportResults.length">
						<li v-for="item in visibleItems('medicalReportResults', orderedMedicalReportResults())" :key="item.id">
							<div class="line">
								<strong>{{ item.diagnosis }}</strong>
								<span class="status">CONSULTA</span>
							</div>
							<div class="meta">Fecha: {{ formatDate(item.createdAt) }} | Paciente: {{ item.patientName }}</div>
							<div class="meta">Resumen: {{ item.summary }}</div>
							<div class="meta" v-if="item.treatmentPlan">Plan de tratamiento: {{ item.treatmentPlan }}</div>
							<div class="meta" v-if="item.attachments?.length">
								<p-button
									v-for="attachment in item.attachments"
									:key="attachment.id"
									class="button secondary-button small-button attachment-download-button"
									type="button"
									@click="downloadMedicalReportAttachment(item, attachment)"
									unstyled
								>
									Descargar fichero
								</p-button>
							</div>
						</li>
					</ul>
					<MoreResultsButton list-key="medicalReportResults" :records="orderedMedicalReportResults()" />
					<p class="empty" v-if="!state.medicalReportResults.length">No hay informes médicos para el paciente seleccionado.</p>
				</article>

				<article class="card card-wide" v-if="!isProfessional()">
					<h2>Informes Médicos</h2>
					<p class="empty">La creación de informes médicos está disponible para perfiles de profesional.</p>
				</article>
			</section>
</template>
