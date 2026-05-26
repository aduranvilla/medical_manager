export const medicalTestsTemplate = `
			<div class="page-actions" v-if="!state.loading && !state.error && state.currentPage === PAGES.medicalTests">
				<p-button class="button secondary-button" type="button" @click="setPage(PAGES.dashboard, ROUTES.dashboard)" unstyled>
					Volver al portal
				</p-button>
			</div>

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
						<label>
							<span>Notas</span>
							<textarea v-model="state.medicalTestForm.notes" rows="3" maxlength="1200"></textarea>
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
							<div class="meta" v-if="isProfessional()">{{ formatDate(item.performedAt) }} | Paciente: {{ item.patientName }}</div>
							<div class="meta" v-if="isPatient()">{{ formatDate(item.performedAt) }} | Profesional: {{ item.professionalName }}</div>
							<div class="meta">{{ item.result }}</div>
							<div class="meta" v-if="item.notes">{{ item.notes }}</div>
						</li>
					</ul>
					<div class="more-results-action" v-if="hasMoreItems('medicalTests', orderedMedicalTests())">
						<p-button class="button secondary-button small-button" label="Más resultados" unstyled type="button" @click="showMoreItems('medicalTests')"></p-button>
					</div>
					<p class="empty" v-if="!state.medicalTests.length">No hay pruebas médicas registradas.</p>
				</article>
			</section>
`;
