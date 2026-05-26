export const vaccinesTemplate = `
			<div class="page-actions" v-if="!state.loading && !state.error && state.currentPage === PAGES.vaccines">
				<p-button class="button secondary-button" type="button" @click="setPage(PAGES.dashboard, ROUTES.dashboard)" unstyled>
					Volver al portal
				</p-button>
			</div>

			<section class="grid professional-page-grid" v-if="!state.loading && !state.error && state.currentPage === PAGES.vaccines">
				<article class="card card-wide professional-filter-card" v-if="isProfessional()">
					<h2>Vacunas</h2>
					<form class="form">
						<label>
							<span>Paciente</span>
							<select v-model="state.vaccineFilters.patientId" @change="loadVaccineResults" required>
								<option value="">Seleccione a un paciente</option>
								<option v-for="item in state.patients" :key="item.id" :value="String(item.id)">
									{{ formatPatientSummary(item) }}
								</option>
							</select>
						</label>
					</form>
				</article>

				<article class="card" v-if="isProfessional()">
					<h2>Vacunas</h2>
					<p class="empty">Registra una vacuna administrada a un paciente.</p>
					<form class="form" @submit.prevent="submitVaccine">
						<label>
							<span>Paciente</span>
							<div class="readonly-field">{{ selectedVaccinePatientName() }}</div>
						</label>
						<label>
							<span>Fecha</span>
							<input v-model="state.vaccineForm.administeredAt" type="date" required>
						</label>
						<label class="vaccine-name-field">
							<span>Vacuna</span>
							<input v-model="state.vaccineForm.name" type="text" maxlength="160" required>
						</label>
						<label class="vaccine-dose-field">
							<span>Dosis</span>
							<input v-model="state.vaccineForm.dose" type="text" maxlength="120">
						</label>
						<label class="vaccine-notes-field">
							<span>Notas</span>
							<textarea v-model="state.vaccineForm.notes" rows="3" maxlength="1200"></textarea>
						</label>
						<div class="form-feedback" v-if="state.actionTarget === 'vaccine' && state.actionSuccess">{{ state.actionSuccess }}</div>
						<div class="form-feedback error" v-if="state.actionTarget === 'vaccine' && state.actionError">{{ state.actionError }}</div>
						<p-button class="button" type="submit" :disabled="state.submitting || !state.vaccineFilters.patientId" unstyled>
							{{ state.submitting ? 'Guardando...' : 'Crear vacuna' }}
						</p-button>
					</form>
				</article>

				<article class="card" :class="{ 'card-wide': isPatient() }">
					<h2>{{ isPatient() ? 'Mis vacunas' : 'Vacunas del paciente' }}</h2>
					<div class="form-feedback error" v-if="state.vaccineResultError">{{ state.vaccineResultError }}</div>
					<ul class="list" v-else-if="state.vaccineResults.length">
						<li v-for="item in visibleItems('vaccineResults', orderedVaccineResults())" :key="item.id">
							<div class="line">
								<strong>{{ item.name }}</strong>
								<span class="status">VACUNA</span>
							</div>
							<div class="meta" v-if="isProfessional()">{{ formatDate(item.administeredAt) }} | Paciente: {{ item.patientName }}</div>
							<div class="meta" v-if="isPatient()">{{ formatDate(item.administeredAt) }} | Profesional: {{ item.professionalName }}</div>
							<div class="meta" v-if="item.dose">Dosis: {{ item.dose }}</div>
							<div class="meta" v-if="item.notes">{{ item.notes }}</div>
						</li>
					</ul>
					<div class="more-results-action" v-if="hasMoreItems('vaccineResults', orderedVaccineResults())">
						<p-button class="button secondary-button small-button" label="Más resultados" unstyled type="button" @click="showMoreItems('vaccineResults')"></p-button>
					</div>
					<p class="empty" v-if="!state.vaccineResults.length">No hay vacunas registradas.</p>
				</article>
			</section>
`;
