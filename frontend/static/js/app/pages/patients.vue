<script>
import AdminMetricsChart from "../components/AdminMetricsChart.vue";
import { usePortal } from "../composables/use-portal.js";

export default {
	components: {
		AdminMetricsChart
	},
	setup() {
		return usePortal();
	}
};
</script>

<template>
<PageBackButton v-if="!state.loading && !state.error && state.currentPage === PAGES.patients" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />

			<section class="grid patient-overview-grid" v-if="!state.loading && !state.error && state.currentPage === PAGES.patients">
				<article class="card card-wide" v-if="isProfessional() && !state.hidePatientSearchCard">
					<h2>Buscar paciente</h2>
					<form class="form patient-search-form" @submit.prevent>
						<label>
							<span>Paciente</span>
							<input v-model="state.patientSearchQuery" type="search" placeholder="Nombre, DNI/NIE o número de seguro" autocomplete="off">
						</label>
					</form>
					<ul class="list patient-search-results" v-if="filteredPatients().length">
						<li v-for="item in visibleItems('filteredPatients', filteredPatients())" :key="item.id">
							<div class="line">
								<strong>{{ item.fullName }}</strong>
								<p-button class="button secondary-button small-button" type="button" @click="loadPatientOverview(item.id)" :disabled="state.loadingPatientOverview" unstyled>
									Ver paciente
								</p-button>
							</div>
							<div class="meta">DNI/NIE: {{ formatDocumentNumber(item.documentNumber) }}</div>
							<div class="meta">{{ formatInsurance(item.insuranceNumber) }}</div>
						</li>
					</ul>
					<MoreResultsButton list-key="filteredPatients" :records="filteredPatients()" />
					<p class="empty" v-if="!filteredPatients().length">No hay pacientes que coincidan con la búsqueda.</p>
				</article>

				<article class="card card-wide" v-if="state.patientOverviewError">
					<div class="form-feedback error">{{ state.patientOverviewError }}</div>
				</article>

				<article class="card card-wide patient-detail-card" v-if="state.selectedPatientDetails">
					<div class="card-heading">
						<h2>{{ state.selectedPatientDetails.fullName }}</h2>
						<div class="patient-detail-actions">
							<span class="status" :class="{ canceled: !state.selectedPatientDetails.enabled }">{{ state.selectedPatientDetails.enabled ? 'ACTIVO' : 'INACTIVO' }}</span>
							<p-button class="button secondary-button small-button" type="button" @click="downloadPatientPdf" unstyled>
								Descargar PDF
							</p-button>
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
							<span>Grupo sanguíneo</span>
							<strong>{{ state.selectedPatientDetails.bloodType || 'Sin registrar' }}</strong>
						</div>
						<div class="profile-detail">
							<span>Alergias</span>
							<strong>{{ state.selectedPatientDetails.allergies || 'Sin registrar' }}</strong>
						</div>
					</div>
				</article>

				<article class="card card-wide patient-metrics-card" v-if="state.patientOverviewMetrics">
					<h2>Resumen del paciente</h2>
					<div class="patient-metric-strip">
						<div class="admin-metric-tile">
							<span>Citas</span>
							<strong>{{ state.patientOverviewMetrics.totalAppointments }}</strong>
							<small>Total registradas</small>
						</div>
						<div class="admin-metric-tile">
							<span>Registros</span>
							<strong>{{ state.patientOverviewMetrics.totalClinicalRecords }}</strong>
							<small>Recetas, informes, pruebas y vacunas</small>
						</div>
						<div class="admin-metric-tile">
							<span>Recetas</span>
							<strong>{{ state.patientOverviewMetrics.totalPrescriptions }}</strong>
							<small>Tratamientos emitidos</small>
						</div>
						<div class="admin-metric-tile">
							<span>Informes</span>
							<strong>{{ state.patientOverviewMetrics.totalReports }}</strong>
							<small>Informes médicos</small>
						</div>
						<div class="admin-metric-tile">
							<span>Pruebas</span>
							<strong>{{ state.patientOverviewMetrics.totalMedicalTests }}</strong>
							<small>Resultados registrados</small>
						</div>
						<div class="admin-metric-tile">
							<span>Vacunas</span>
							<strong>{{ state.patientOverviewMetrics.totalVaccines }}</strong>
							<small>Dosis administradas</small>
						</div>
					</div>
				</article>

				<AdminMetricsChart
					v-if="state.patientOverviewMetrics"
					class="patient-chart-card"
					title="Actividad clínica del paciente"
					:items="state.patientOverviewMetrics.clinicalActivity"
				/>

				<div class="patient-records-grid" v-if="state.selectedPatientDetails">
					<article class="card patient-clinical-card">
						<h2>Vacunas</h2>
						<ul class="list" v-if="state.patientOverviewVaccines.length">
							<li v-for="item in visibleItems('patientOverviewVaccines', orderedPatientOverviewVaccines(), 5)" :key="item.id">
								<div class="line">
									<strong>{{ item.name }}</strong>
									<span class="status">VACUNA</span>
								</div>
								<div class="meta">Fecha: {{ formatDate(item.administeredAt) }}</div>
								<div class="meta" v-if="item.dose">Dosis: {{ item.dose }}</div>
								<div class="meta" v-if="item.notes">Notas: {{ item.notes }}</div>
							</li>
						</ul>
						<MoreResultsButton list-key="patientOverviewVaccines" :records="orderedPatientOverviewVaccines()" :page-size="5" />
						<p class="empty" v-if="!state.patientOverviewVaccines.length">No hay vacunas registradas.</p>
					</article>

					<article class="card patient-clinical-card">
						<h2>Pruebas médicas</h2>
						<ul class="list" v-if="state.patientOverviewMedicalTests.length">
							<li v-for="item in visibleItems('patientOverviewMedicalTests', orderedPatientOverviewMedicalTests(), 5)" :key="item.id">
								<div class="line">
									<strong>{{ item.testName }}</strong>
									<span class="status">PRUEBA</span>
								</div>
								<div class="meta">Fecha: {{ formatDate(item.performedAt) }}</div>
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
						<MoreResultsButton list-key="patientOverviewMedicalTests" :records="orderedPatientOverviewMedicalTests()" :page-size="5" />
						<p class="empty" v-if="!state.patientOverviewMedicalTests.length">No hay pruebas médicas registradas.</p>
					</article>

					<article class="card patient-clinical-card">
						<h2>Informes médicos</h2>
						<ul class="list" v-if="state.patientOverviewReports.length">
							<li v-for="item in visibleItems('patientOverviewReports', orderedPatientOverviewReports(), 5)" :key="item.id">
								<div class="line">
									<strong>{{ item.diagnosis }}</strong>
									<span class="status">CONSULTA</span>
								</div>
								<div class="meta">Fecha: {{ formatDate(item.createdAt) }}</div>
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
						<MoreResultsButton list-key="patientOverviewReports" :records="orderedPatientOverviewReports()" :page-size="5" />
						<p class="empty" v-if="!state.patientOverviewReports.length">No hay informes médicos registrados.</p>
					</article>

					<article class="card patient-clinical-card patient-records-bottom-card">
						<h2>Citas</h2>
						<ul class="list" v-if="state.patientOverviewAppointments.length">
							<li v-for="item in visibleItems('patientOverviewAppointments', orderedPatientOverviewAppointments(), 5)" :key="item.id">
								<div class="line">
									<strong>{{ item.reason }}</strong>
									<span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
								</div>
								<div class="meta">Fecha: {{ formatDate(item.scheduledAt) }} | Hora: {{ formatTime(item.scheduledAt) }}</div>
								<div class="meta" v-if="item.notes">Notas: {{ item.notes }}</div>
							</li>
						</ul>
						<MoreResultsButton list-key="patientOverviewAppointments" :records="orderedPatientOverviewAppointments()" :page-size="5" />
						<p class="empty" v-if="!state.patientOverviewAppointments.length">No hay citas registradas.</p>
					</article>

					<article class="card patient-clinical-card patient-records-bottom-card">
						<h2>Recetas</h2>
						<ul class="list" v-if="state.patientOverviewPrescriptions.length">
							<li v-for="item in visibleItems('patientOverviewPrescriptions', orderedPatientOverviewPrescriptions(), 5)" :key="item.id">
								<div class="line">
									<strong>{{ item.medication }}</strong>
									<span class="status" :class="prescriptionStatusClass(item)">{{ prescriptionStatusLabel(item) }}</span>
								</div>
								<div class="meta">Emisión: {{ formatDate(item.issuedAt) }}</div>
								<div class="meta">Expiración: {{ prescriptionExpirationLabel(item) }}</div>
								<div class="meta">Dosis: {{ item.dosage }}</div>
								<div class="meta">Instrucciones: {{ item.instructions }}</div>
							</li>
						</ul>
						<MoreResultsButton list-key="patientOverviewPrescriptions" :records="orderedPatientOverviewPrescriptions()" :page-size="5" />
						<p class="empty" v-if="!state.patientOverviewPrescriptions.length">No hay recetas registradas.</p>
					</article>
				</div>

				<article class="card card-wide" v-if="!isProfessional()">
					<h2>Pacientes</h2>
					<p class="empty">La búsqueda de pacientes está disponible para perfiles de profesional.</p>
				</article>
			</section>
</template>
