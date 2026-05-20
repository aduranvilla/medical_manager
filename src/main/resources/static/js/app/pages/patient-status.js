export const patientStatusTemplate = `
			<div class="page-actions" v-if="!state.loading && !state.error && state.currentPage === PAGES.patientStatus">
				<button class="button secondary-button" type="button" @click="setPage(PAGES.dashboard, ROUTES.dashboard)">
					Volver al portal
				</button>
			</div>

			<section class="grid patient-overview-grid" v-if="!state.loading && !state.error && state.currentPage === PAGES.patientStatus">
				<article class="card card-wide" v-if="isPatient()">
					<div class="card-heading">
						<h2>Mi historial cl&iacute;nico</h2>
						<button class="button secondary-button small-button" type="button" @click="downloadMyClinicalPdf">
							Descargar PDF
						</button>
					</div>
					<div class="patient-detail-grid">
						<div class="profile-detail">
							<span>Citas</span>
							<strong>{{ state.appointments.length }}</strong>
						</div>
						<div class="profile-detail">
							<span>Recetas</span>
							<strong>{{ state.prescriptions.length }}</strong>
						</div>
						<div class="profile-detail">
							<span>Informes m&eacute;dicos</span>
							<strong>{{ state.reports.length }}</strong>
						</div>
						<div class="profile-detail">
							<span>Pruebas m&eacute;dicas</span>
							<strong>{{ state.dashboardMedicalTests.length }}</strong>
						</div>
						<div class="profile-detail">
							<span>Vacunas</span>
							<strong>{{ state.vaccineResults.length }}</strong>
						</div>
					</div>
				</article>

				<article class="card patient-clinical-card" v-if="isPatient()">
					<h2>Citas</h2>
					<ul class="list" v-if="state.appointments.length">
						<li v-for="item in state.appointments" :key="item.id">
							<div class="line">
								<strong>{{ item.reason }}</strong>
								<span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
							</div>
							<div class="meta">Fecha: {{ formatDate(item.scheduledAt) }} | Hora: {{ formatTime(item.scheduledAt) }}</div>
							<div class="meta">Profesional: {{ item.professionalName }}</div>
							<div class="meta" v-if="item.notes">{{ item.notes }}</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay citas registradas.</p>
				</article>

				<article class="card patient-clinical-card" v-if="isPatient()">
					<h2>Recetas</h2>
					<ul class="list" v-if="state.prescriptions.length">
						<li v-for="item in orderedPrescriptions()" :key="item.id">
							<div class="line">
								<strong>{{ item.medication }}</strong>
								<span class="status">{{ item.active ? 'ACTIVA' : 'INACTIVA' }}</span>
							</div>
							<div class="meta">{{ item.dosage }} | Emisi&oacute;n: {{ formatDate(item.issuedAt) }}</div>
							<div class="meta">Profesional: {{ item.professionalName }}</div>
							<div class="meta" v-if="item.expiresAt">Caduca: {{ formatDate(item.expiresAt) }}</div>
							<div class="meta">{{ item.instructions }}</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay recetas registradas.</p>
				</article>

				<article class="card patient-clinical-card" v-if="isPatient()">
					<h2>Informes m&eacute;dicos</h2>
					<ul class="list" v-if="state.reports.length">
						<li v-for="item in orderedReports()" :key="item.id">
							<div class="line">
								<strong>{{ item.diagnosis }}</strong>
								<span class="status">INFORME</span>
							</div>
							<div class="meta">{{ formatDate(item.createdAt) }} | Profesional: {{ item.professionalName }}</div>
							<div class="meta">{{ item.summary }}</div>
							<div class="meta" v-if="item.treatmentPlan">{{ item.treatmentPlan }}</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay informes m&eacute;dicos registrados.</p>
				</article>

				<article class="card patient-clinical-card" v-if="isPatient()">
					<h2>Pruebas m&eacute;dicas</h2>
					<ul class="list" v-if="state.dashboardMedicalTests.length">
						<li v-for="item in orderedDashboardMedicalTests()" :key="item.id">
							<div class="line">
								<strong>{{ item.testName }}</strong>
								<span class="status">PRUEBA</span>
							</div>
							<div class="meta">{{ formatDate(item.performedAt) }} | Profesional: {{ item.professionalName }}</div>
							<div class="meta">{{ item.result }}</div>
							<div class="meta" v-if="item.notes">{{ item.notes }}</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay pruebas m&eacute;dicas registradas.</p>
				</article>

				<article class="card card-wide" v-if="isPatient()">
					<h2>Vacunas</h2>
					<ul class="list" v-if="state.vaccineResults.length">
						<li v-for="item in orderedVaccineResults()" :key="item.id">
							<div class="line">
								<strong>{{ item.name }}</strong>
								<span class="status">VACUNA</span>
							</div>
							<div class="meta">{{ formatDate(item.administeredAt) }} | Profesional: {{ item.professionalName }}</div>
							<div class="meta" v-if="item.dose">Dosis: {{ item.dose }}</div>
							<div class="meta" v-if="item.notes">{{ item.notes }}</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay vacunas registradas.</p>
				</article>

				<article class="card card-wide" v-if="!isPatient()">
					<h2>Mi historial cl&iacute;nico</h2>
					<p class="empty">Esta vista esta disponible para perfiles de paciente.</p>
				</article>
			</section>
`;
