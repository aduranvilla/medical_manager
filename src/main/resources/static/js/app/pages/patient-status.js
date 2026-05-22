export const patientStatusTemplate = `
			<div class="page-actions" v-if="!state.loading && !state.error && state.currentPage === PAGES.patientStatus">
				<p-button class="button secondary-button" type="button" @click="setPage(PAGES.dashboard, ROUTES.dashboard)" unstyled>
					Volver al portal
				</p-button>
			</div>

			<section class="grid patient-overview-grid" v-if="!state.loading && !state.error && state.currentPage === PAGES.patientStatus">
				<article class="card card-wide" v-if="isPatient()">
					<div class="card-heading">
						<h2>Mi historial clínico</h2>
						<p-button class="button secondary-button small-button" type="button" @click="downloadMyClinicalPdf" unstyled>
							Descargar PDF
						</p-button>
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
							<span>Informes médicos</span>
							<strong>{{ state.reports.length }}</strong>
						</div>
						<div class="profile-detail">
							<span>Pruebas médicas</span>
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
						<li v-for="item in visibleItems('patientStatusAppointments', state.appointments)" :key="item.id">
							<div class="line">
								<strong>{{ item.reason }}</strong>
								<span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
							</div>
							<div class="meta">Fecha: {{ formatDate(item.scheduledAt) }} | Hora: {{ formatTime(item.scheduledAt) }}</div>
							<div class="meta">Profesional: {{ item.professionalName }}</div>
							<div class="meta" v-if="item.notes">{{ item.notes }}</div>
						</li>
					</ul>
					<div class="more-results-action" v-if="hasMoreItems('patientStatusAppointments', state.appointments)">
						<p-button class="button secondary-button small-button" label="Más resultados" unstyled type="button" @click="showMoreItems('patientStatusAppointments')"></p-button>
					</div>
					<p class="empty" v-if="!state.appointments.length">No hay citas registradas.</p>
				</article>

				<article class="card patient-clinical-card" v-if="isPatient()">
					<h2>Recetas</h2>
					<ul class="list" v-if="state.prescriptions.length">
						<li v-for="item in visibleItems('patientStatusPrescriptions', orderedPrescriptions())" :key="item.id">
							<div class="line">
								<strong>{{ item.medication }}</strong>
								<span class="status">{{ item.active ? 'ACTIVA' : 'INACTIVA' }}</span>
							</div>
							<div class="meta">{{ item.dosage }} | Emisión: {{ formatDate(item.issuedAt) }}</div>
							<div class="meta">Profesional: {{ item.professionalName }}</div>
							<div class="meta" v-if="item.expiresAt">Caduca: {{ formatDate(item.expiresAt) }}</div>
							<div class="meta">{{ item.instructions }}</div>
						</li>
					</ul>
					<div class="more-results-action" v-if="hasMoreItems('patientStatusPrescriptions', orderedPrescriptions())">
						<p-button class="button secondary-button small-button" label="Más resultados" unstyled type="button" @click="showMoreItems('patientStatusPrescriptions')"></p-button>
					</div>
					<p class="empty" v-if="!state.prescriptions.length">No hay recetas registradas.</p>
				</article>

				<article class="card patient-clinical-card" v-if="isPatient()">
					<h2>Informes médicos</h2>
					<ul class="list" v-if="state.reports.length">
						<li v-for="item in visibleItems('patientStatusReports', orderedReports())" :key="item.id">
							<div class="line">
								<strong>{{ item.diagnosis }}</strong>
								<span class="status">INFORME</span>
							</div>
							<div class="meta">{{ formatDate(item.createdAt) }} | Profesional: {{ item.professionalName }}</div>
							<div class="meta">{{ item.summary }}</div>
							<div class="meta" v-if="item.treatmentPlan">{{ item.treatmentPlan }}</div>
						</li>
					</ul>
					<div class="more-results-action" v-if="hasMoreItems('patientStatusReports', orderedReports())">
						<p-button class="button secondary-button small-button" label="Más resultados" unstyled type="button" @click="showMoreItems('patientStatusReports')"></p-button>
					</div>
					<p class="empty" v-if="!state.reports.length">No hay informes médicos registrados.</p>
				</article>

				<article class="card patient-clinical-card" v-if="isPatient()">
					<h2>Pruebas médicas</h2>
					<ul class="list" v-if="state.dashboardMedicalTests.length">
						<li v-for="item in visibleItems('patientStatusMedicalTests', orderedDashboardMedicalTests())" :key="item.id">
							<div class="line">
								<strong>{{ item.testName }}</strong>
								<span class="status">PRUEBA</span>
							</div>
							<div class="meta">{{ formatDate(item.performedAt) }} | Profesional: {{ item.professionalName }}</div>
							<div class="meta">{{ item.result }}</div>
							<div class="meta" v-if="item.notes">{{ item.notes }}</div>
						</li>
					</ul>
					<div class="more-results-action" v-if="hasMoreItems('patientStatusMedicalTests', orderedDashboardMedicalTests())">
						<p-button class="button secondary-button small-button" label="Más resultados" unstyled type="button" @click="showMoreItems('patientStatusMedicalTests')"></p-button>
					</div>
					<p class="empty" v-if="!state.dashboardMedicalTests.length">No hay pruebas médicas registradas.</p>
				</article>

				<article class="card card-wide" v-if="isPatient()">
					<h2>Vacunas</h2>
					<ul class="list" v-if="state.vaccineResults.length">
						<li v-for="item in visibleItems('patientStatusVaccines', orderedVaccineResults())" :key="item.id">
							<div class="line">
								<strong>{{ item.name }}</strong>
								<span class="status">VACUNA</span>
							</div>
							<div class="meta">{{ formatDate(item.administeredAt) }} | Profesional: {{ item.professionalName }}</div>
							<div class="meta" v-if="item.dose">Dosis: {{ item.dose }}</div>
							<div class="meta" v-if="item.notes">{{ item.notes }}</div>
						</li>
					</ul>
					<div class="more-results-action" v-if="hasMoreItems('patientStatusVaccines', orderedVaccineResults())">
						<p-button class="button secondary-button small-button" label="Más resultados" unstyled type="button" @click="showMoreItems('patientStatusVaccines')"></p-button>
					</div>
					<p class="empty" v-if="!state.vaccineResults.length">No hay vacunas registradas.</p>
				</article>

				<article class="card card-wide" v-if="!isPatient()">
					<h2>Mi historial clínico</h2>
					<p class="empty">Esta vista está disponible para perfiles de paciente.</p>
				</article>
			</section>
`;
