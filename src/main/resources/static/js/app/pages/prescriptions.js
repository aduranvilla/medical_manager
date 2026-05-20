export const prescriptionsTemplate = `
			<div class="page-actions" v-if="!state.loading && !state.error && state.currentPage === PAGES.prescriptions">
				<button class="button secondary-button" type="button" @click="setPage(PAGES.dashboard, ROUTES.dashboard)">
					Volver al portal
				</button>
			</div>

			<section class="grid professional-page-grid" v-if="!state.loading && !state.error && state.currentPage === PAGES.prescriptions">
				<article class="card card-wide professional-filter-card" v-if="isProfessional()">
					<h2>Recetas</h2>
					<form class="form">
						<label>
							<span>Paciente</span>
							<select v-model="state.prescriptionFilters.patientId" @change="loadPrescriptionResults" required>
								<option value="">Seleccione a un paciente</option>
								<option v-for="item in state.patients" :key="item.id" :value="String(item.id)">
									{{ formatPatientSummary(item) }}
								</option>
							</select>
						</label>
					</form>
				</article>

				<article class="card" v-if="isProfessional()">
					<h2>Recetas</h2>
					<p class="empty">Emite una receta para un paciente concreto.</p>
					<form class="form" @submit.prevent="submitPrescription">
						<label>
							<span>Paciente</span>
							<div class="readonly-field">{{ selectedPrescriptionPatientName() }}</div>
						</label>
						<label>
							<span>Medicamento</span>
							<input v-model="state.prescriptionForm.medication" type="text" maxlength="120" required>
						</label>
						<label class="prescription-dosage-field">
							<span>Dosis</span>
							<input v-model="state.prescriptionForm.dosage" type="text" maxlength="120" required>
						</label>
						<label class="prescription-instructions-field">
							<span>Instrucciones</span>
							<textarea v-model="state.prescriptionForm.instructions" rows="3" maxlength="1000" required></textarea>
						</label>
						<label>
							<span>Caducidad</span>
							<input v-model="state.prescriptionForm.expiresAt" type="date">
						</label>
						<div class="form-feedback" v-if="state.actionTarget === 'prescription' && state.actionSuccess">{{ state.actionSuccess }}</div>
						<div class="form-feedback error" v-if="state.actionTarget === 'prescription' && state.actionError">{{ state.actionError }}</div>
						<button class="button" type="submit" :disabled="state.submitting || !state.prescriptionFilters.patientId">
							{{ state.submitting ? 'Guardando...' : 'Crear receta' }}
						</button>
					</form>
				</article>

				<article class="card" v-if="isProfessional()">
					<h2>Recetas del paciente</h2>
					<div class="form-feedback" v-if="state.actionTarget === 'prescriptionToggle' && state.actionSuccess">{{ state.actionSuccess }}</div>
					<div class="form-feedback error" v-if="state.actionTarget === 'prescriptionToggle' && state.actionError">{{ state.actionError }}</div>
					<div class="form-feedback error" v-if="state.prescriptionResultError">{{ state.prescriptionResultError }}</div>
					<ul class="list" v-else-if="state.prescriptionResults.length">
						<li v-for="item in orderedPrescriptionResults()" :key="item.id">
							<div class="line">
								<strong>{{ item.medication }}</strong>
								<span class="status">{{ item.active ? 'ACTIVA' : 'INACTIVA' }}</span>
							</div>
							<div class="meta">Emisi&oacute;n: {{ formatDate(item.issuedAt) }}</div>
							<div class="meta">Expiraci&oacute;n: {{ item.expiresAt ? formatDate(item.expiresAt) : 'Sin expiraci&oacute;n' }}</div>
							<div class="meta">Dosis: {{ item.dosage }}</div>
							<div class="meta">Paciente: {{ item.patientName }}</div>
							<div class="meta">{{ item.instructions }}</div>
							<div class="list-actions">
								<button class="button secondary-button small-button" type="button" @click="togglePrescriptionActive(item)" :disabled="state.updatingPrescriptionId === item.id">
									{{ state.updatingPrescriptionId === item.id ? 'Actualizando...' : (item.active ? 'Marcar inactiva' : 'Marcar activa') }}
								</button>
							</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay recetas para el paciente seleccionado.</p>
				</article>

				<article class="card card-wide" v-if="isPatient()">
					<h2>Mis recetas</h2>
					<ul class="list" v-if="state.prescriptions.length">
						<li v-for="item in orderedPrescriptions()" :key="item.id">
							<div class="line">
								<strong>{{ item.medication }}</strong>
								<span class="status">{{ item.active ? 'ACTIVA' : 'INACTIVA' }}</span>
							</div>
							<div class="meta">Emisi&oacute;n: {{ formatDate(item.issuedAt) }}</div>
							<div class="meta">Expiraci&oacute;n: {{ item.expiresAt ? formatDate(item.expiresAt) : 'Sin expiraci&oacute;n' }}</div>
							<div class="meta">Dosis: {{ item.dosage }}</div>
							<div class="meta">Doctor: {{ item.professionalName }}</div>
							<div class="meta">{{ item.instructions }}</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay recetas registradas.</p>
				</article>
			</section>
`;
