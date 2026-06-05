<script>
import { usePortal } from "../composables/use-portal.js";

export default {
	setup() {
		return usePortal();
	}
};
</script>

<template>
<PageBackButton v-if="!state.loading && !state.error && state.currentPage === PAGES.medicalTests" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />

			<section class="grid medical-tests-grid" v-if="!state.loading && !state.error && state.currentPage === PAGES.medicalTests">
				<article class="card card-wide medical-tests-filter-card">
					<h2>Pruebas médicas</h2>
					<form class="form medical-tests-filter">
						<label v-if="isProfessional()">
							<span>Paciente</span>
							<select v-model="state.medicalTestFilters.patientId" @change="loadMedicalTests" required>
								<option value="">Seleccione a un paciente</option>
								<option v-for="item in state.patients" :key="item.id" :value="String(item.id)">
									{{ formatPatientSummary(item) }}
								</option>
							</select>
						</label>
						<label v-if="isPatient()">
							<span>Profesional</span>
							<select v-model="state.medicalTestFilters.professionalId" @change="loadMedicalTests" required>
								<option value="">Seleccione a un profesional</option>
								<option v-for="item in state.professionals" :key="item.id" :value="String(item.id)">
									{{ formatProfessionalSummary(item) }}
								</option>
							</select>
						</label>
					</form>
				</article>

				<article class="card medical-test-entry-card" v-if="isProfessional()">
					<h2>Nueva prueba médica</h2>
					<p class="empty">Registra una prueba realizada a un paciente.</p>
					<form class="form" @submit.prevent="submitMedicalTest">
						<label>
							<span>Paciente</span>
							<div class="readonly-field">{{ selectedMedicalTestPatientName() }}</div>
						</label>
						<label>
							<span>Fecha y hora</span>
							<input v-model="state.medicalTestForm.performedAt" type="datetime-local" required>
						</label>
						<label class="medical-test-name-field">
							<span>Nombre de la prueba</span>
							<input v-model="state.medicalTestForm.testName" type="text" maxlength="160" required>
						</label>
						<label class="medical-test-result-field">
							<span>Resultado</span>
							<textarea v-model="state.medicalTestForm.result" rows="3" maxlength="1200" required></textarea>
						</label>
						<label class="medical-test-notes-field">
							<span>Notas</span>
							<textarea v-model="state.medicalTestForm.notes" rows="3" maxlength="1200"></textarea>
						</label>
						<label class="clinical-file-field">
							<span>Documento PDF</span>
							<span class="file-picker-button">
								Adjuntar PDF
								<input id="medical-test-attachment" type="file" accept="application/pdf" @change="selectMedicalTestAttachment">
							</span>
							<div class="file-selection-row">
								<small class="file-picker-name">
									{{ state.medicalTestForm.attachmentFile?.name || 'Ningún archivo seleccionado' }}
								</small>
								<p-button
									v-if="state.medicalTestForm.attachmentFile"
									class="button secondary-button small-button file-clear-button"
									type="button"
									@click="clearMedicalTestAttachment"
									unstyled
								>
									Quitar archivo
								</p-button>
							</div>
						</label>
						<div class="form-feedback" v-if="state.actionTarget === 'medicalTest' && state.actionSuccess">{{ state.actionSuccess }}</div>
						<div class="form-feedback error" v-if="state.actionTarget === 'medicalTest' && state.actionError">{{ state.actionError }}</div>
						<p-button class="button" type="submit" :disabled="state.submitting || !state.medicalTestFilters.patientId" unstyled>
							{{ state.submitting ? 'Guardando...' : 'Crear prueba médica' }}
						</p-button>
					</form>
				</article>

				<article class="card medical-tests-results-card" :class="{ 'card-wide': isPatient() }">
					<h2>Pruebas Realizadas</h2>
					<div class="form-feedback error" v-if="state.medicalTestError">{{ state.medicalTestError }}</div>
					<ul class="list" v-else-if="state.medicalTests.length">
						<li v-for="item in visibleItems('medicalTests', orderedMedicalTests())" :key="item.id">
							<div class="line">
								<strong>{{ item.testName }}</strong>
								<span class="status">PRUEBA</span>
							</div>
							<div class="meta" v-if="isProfessional()">Fecha: {{ formatDate(item.performedAt) }} | Paciente: {{ item.patientName }}</div>
							<div class="meta" v-if="isPatient()">Fecha: {{ formatDate(item.performedAt) }} | Profesional: {{ item.professionalName }}</div>
							<div class="meta">Resultado: {{ item.result }}</div>
							<div class="meta" v-if="item.notes">Notas: {{ item.notes }}</div>
							<div class="meta" v-if="item.attachments?.length">
								<p-button
									v-for="attachment in item.attachments"
									:key="attachment.id"
									class="button secondary-button small-button attachment-download-button"
									type="button"
									@click="downloadMedicalTestAttachment(item, attachment)"
									unstyled
								>
									Descargar fichero
								</p-button>
							</div>
						</li>
					</ul>
					<MoreResultsButton list-key="medicalTests" :records="orderedMedicalTests()" />
					<p class="empty" v-if="!state.medicalTests.length">No hay pruebas médicas registradas.</p>
				</article>
			</section>
</template>
