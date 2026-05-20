export const patientsTemplate = `
			<div class="page-actions" v-if="!state.loading && !state.error && state.currentPage === PAGES.patients">
				<button class="button secondary-button" type="button" @click="setPage(PAGES.dashboard, ROUTES.dashboard)">
					Volver al portal
				</button>
			</div>

			<section class="grid patient-overview-grid" v-if="!state.loading && !state.error && state.currentPage === PAGES.patients">
				<article class="card card-wide" v-if="isProfessional()">
					<h2>Buscar paciente</h2>
					<form class="form patient-search-form" @submit.prevent>
						<label>
							<span>Paciente</span>
							<input v-model="state.patientSearchQuery" type="search" placeholder="Nombre, DNI/NIE o numero de seguro" autocomplete="off">
						</label>
					</form>
					<ul class="list patient-search-results" v-if="filteredPatients().length">
						<li v-for="item in filteredPatients()" :key="item.id">
							<div class="line">
								<strong>{{ item.fullName }}</strong>
								<button class="button secondary-button small-button" type="button" @click="loadPatientOverview(item.id)" :disabled="state.loadingPatientOverview">
									Ver paciente
								</button>
							</div>
							<div class="meta">DNI/NIE: {{ formatDocumentNumber(item.documentNumber) }}</div>
							<div class="meta">{{ formatInsurance(item.insuranceNumber) }}</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay pacientes que coincidan con la busqueda.</p>
				</article>

				<article class="card card-wide" v-if="state.patientOverviewError">
					<div class="form-feedback error">{{ state.patientOverviewError }}</div>
				</article>

				<article class="card card-wide patient-detail-card" v-if="state.selectedPatientDetails">
					<div class="card-heading">
						<h2>{{ state.selectedPatientDetails.fullName }}</h2>
						<div class="patient-detail-actions">
							<span class="status" :class="{ canceled: !state.selectedPatientDetails.enabled }">{{ state.selectedPatientDetails.enabled ? 'ACTIVO' : 'INACTIVO' }}</span>
							<button class="button secondary-button small-button" type="button" @click="downloadPatientPdf">
								Descargar PDF
							</button>
						</div>
					</div>
					<div class="patient-detail-grid">
						<div class="profile-detail">
							<span>Usuario</span>
							<strong>{{ state.selectedPatientDetails.username }}</strong>
						</div>
						<div class="profile-detail">
							<span>Email</span>
							<strong>{{ state.selectedPatientDetails.email }}</strong>
						</div>
						<div class="profile-detail">
							<span>DNI/NIE</span>
							<strong>{{ formatDocumentNumber(state.selectedPatientDetails.documentNumber) }}</strong>
						</div>
						<div class="profile-detail">
							<span>Fecha de nacimiento</span>
							<strong>{{ formatDate(state.selectedPatientDetails.dateOfBirth) || 'Sin registrar' }}</strong>
						</div>
						<div class="profile-detail">
							<span>Seguro</span>
							<strong>{{ formatInsurance(state.selectedPatientDetails.insuranceNumber) }}</strong>
						</div>
						<div class="profile-detail">
							<span>Grupo sanguineo</span>
							<strong>{{ state.selectedPatientDetails.bloodType || 'Sin registrar' }}</strong>
						</div>
						<div class="profile-detail">
							<span>Alergias</span>
							<strong>{{ state.selectedPatientDetails.allergies || 'Sin registrar' }}</strong>
						</div>
					</div>
				</article>

				<article class="card patient-clinical-card" v-if="state.selectedPatientDetails">
					<h2>Pruebas m&eacute;dicas</h2>
					<ul class="list" v-if="state.patientOverviewMedicalTests.length">
						<li v-for="item in orderedPatientOverviewMedicalTests()" :key="item.id">
							<div class="line">
								<strong>{{ item.testName }}</strong>
								<span class="status">PRUEBA</span>
							</div>
							<div class="meta">{{ formatDate(item.performedAt) }}</div>
							<div class="meta">{{ item.result }}</div>
							<div class="meta" v-if="item.notes">{{ item.notes }}</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay pruebas m&eacute;dicas registradas.</p>
				</article>

				<article class="card patient-clinical-card" v-if="state.selectedPatientDetails">
					<h2>Informes m&eacute;dicos</h2>
					<ul class="list" v-if="state.patientOverviewReports.length">
						<li v-for="item in orderedPatientOverviewReports()" :key="item.id">
							<div class="line">
								<strong>{{ item.diagnosis }}</strong>
								<span class="status">CONSULTA</span>
							</div>
							<div class="meta">{{ formatDate(item.createdAt) }}</div>
							<div class="meta">{{ item.summary }}</div>
							<div class="meta" v-if="item.treatmentPlan">{{ item.treatmentPlan }}</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay informes m&eacute;dicos registrados.</p>
				</article>

				<article class="card card-wide" v-if="state.selectedPatientDetails">
					<h2>Vacunas</h2>
					<ul class="list" v-if="state.patientOverviewVaccines.length">
						<li v-for="item in orderedPatientOverviewVaccines()" :key="item.id">
							<div class="line">
								<strong>{{ item.name }}</strong>
								<span class="status">VACUNA</span>
							</div>
							<div class="meta">{{ formatDate(item.administeredAt) }}</div>
							<div class="meta" v-if="item.dose">Dosis: {{ item.dose }}</div>
							<div class="meta" v-if="item.notes">{{ item.notes }}</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay vacunas registradas.</p>
				</article>

				<article class="card card-wide" v-if="state.selectedPatientDetails">
					<h2>Citas</h2>
					<ul class="list" v-if="state.patientOverviewAppointments.length">
						<li v-for="item in state.patientOverviewAppointments" :key="item.id">
							<div class="line">
								<strong>{{ item.reason }}</strong>
								<span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
							</div>
							<div class="meta">Fecha: {{ formatDate(item.scheduledAt) }} | Hora: {{ formatTime(item.scheduledAt) }}</div>
							<div class="meta" v-if="item.notes">{{ item.notes }}</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay citas registradas.</p>
				</article>

				<article class="card card-wide" v-if="!isProfessional()">
					<h2>Pacientes</h2>
					<p class="empty">La busqueda de pacientes esta disponible para perfiles de profesional.</p>
				</article>
			</section>
`;
