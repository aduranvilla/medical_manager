export const medicalReportsTemplate = `
			<div class="page-actions" v-if="!state.loading && !state.error && state.currentPage === PAGES.medicalReports">
				<button class="button secondary-button" type="button" @click="setPage(PAGES.dashboard, ROUTES.dashboard)">
					Volver al portal
				</button>
			</div>

			<section class="grid professional-page-grid" v-if="!state.loading && !state.error && state.currentPage === PAGES.medicalReports">
				<article class="card card-wide professional-filter-card" v-if="isProfessional()">
					<h2>Informes m&eacute;dicos</h2>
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
					<h2>Informes M&eacute;dicos</h2>
					<p class="empty">A&ntilde;ade diagn&oacute;stico, resumen y plan de tratamiento para un paciente.</p>
					<form class="form" @submit.prevent="submitMedicalReport">
						<label>
							<span>Paciente</span>
							<div class="readonly-field">{{ selectedMedicalReportPatientName() }}</div>
						</label>
						<label>
							<span>Diagn&oacute;stico</span>
							<input v-model="state.medicalReportForm.diagnosis" type="text" maxlength="500" required>
						</label>
						<label class="medical-report-summary-field">
							<span>Resumen</span>
							<textarea v-model="state.medicalReportForm.summary" rows="3" maxlength="1000" required></textarea>
						</label>
						<label>
							<span>Plan de tratamiento</span>
							<textarea v-model="state.medicalReportForm.treatmentPlan" rows="3" maxlength="1200"></textarea>
						</label>
						<div class="form-feedback" v-if="state.actionTarget === 'medicalReport' && state.actionSuccess">{{ state.actionSuccess }}</div>
						<div class="form-feedback error" v-if="state.actionTarget === 'medicalReport' && state.actionError">{{ state.actionError }}</div>
						<button class="button" type="submit" :disabled="state.submitting || !state.medicalReportFilters.patientId">
							{{ state.submitting ? 'Guardando...' : 'Crear informe m\u00e9dico' }}
						</button>
					</form>
				</article>

				<article class="card" v-if="isProfessional()">
					<h2>Informes del paciente</h2>
					<div class="form-feedback error" v-if="state.medicalReportResultError">{{ state.medicalReportResultError }}</div>
					<ul class="list" v-else-if="state.medicalReportResults.length">
						<li v-for="item in orderedMedicalReportResults()" :key="item.id">
							<div class="line">
								<strong>{{ item.diagnosis }}</strong>
								<span class="status">CONSULTA</span>
							</div>
							<div class="meta">{{ formatDate(item.createdAt) }} | Paciente: {{ item.patientName }}</div>
							<div class="meta">{{ item.summary }}</div>
							<div class="meta" v-if="item.treatmentPlan">{{ item.treatmentPlan }}</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay informes m&eacute;dicos para el paciente seleccionado.</p>
				</article>

				<article class="card card-wide" v-if="!isProfessional()">
					<h2>Informes M&eacute;dicos</h2>
					<p class="empty">La creaci&oacute;n de informes m&eacute;dicos est&aacute; disponible para perfiles de profesional.</p>
				</article>
			</section>
`;
