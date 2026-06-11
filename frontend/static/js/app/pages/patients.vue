<script setup>
import { computed } from "vue";
import AdminMetricsChart from "../components/AdminMetricsChart.vue";
import { usePortal } from "../composables/use-portal.js";

const patientRecordPageSize = 5;

const {
  PAGES,
  ROUTES,
  state,
  normalizeStatus,
  formatAppointmentStatus,
  formatInsurance,
  formatDocumentNumber,
  formatDate,
  formatTime,
  setPage,
  isProfessional,
  loadPatientSummary,
  orderedPatientSummaryAppointments,
  orderedPatientSummaryPrescriptions,
  orderedPatientSummaryMedicalTests,
  orderedPatientSummaryReports,
  orderedPatientSummaryVaccines,
  prescriptionStatusLabel,
  prescriptionStatusClass,
  prescriptionExpirationLabel,
  visibleItems,
  filteredPatients,
  downloadPatientPdf,
  downloadMedicalReportDocument,
  downloadMedicalTestDocument
} = usePortal();

const pageIsVisible = computed(function () {
  return !state.loading && !state.error && state.currentPage === PAGES.patients;
});

const userIsProfessional = computed(function () {
  return isProfessional();
});

const patientList = computed(function () {
  return filteredPatients();
});

const visiblePatientList = computed(function () {
  return visibleItems("filteredPatients", patientList.value);
});

const selectedPatient = computed(function () {
  return state.selectedPatientDetails;
});

const patientMetrics = computed(function () {
  return state.patientOverviewMetrics;
});

const vaccines = computed(function () {
  return orderedPatientSummaryVaccines();
});

const medicalTests = computed(function () {
  return orderedPatientSummaryMedicalTests();
});

const reports = computed(function () {
  return orderedPatientSummaryReports();
});

const appointments = computed(function () {
  return orderedPatientSummaryAppointments();
});

const prescriptions = computed(function () {
  return orderedPatientSummaryPrescriptions();
});

const visibleVaccines = computed(function () {
  return visibleItems("patientOverviewVaccines", vaccines.value, patientRecordPageSize);
});

const visibleMedicalTests = computed(function () {
  return visibleItems("patientOverviewMedicalTests", medicalTests.value, patientRecordPageSize);
});

const visibleReports = computed(function () {
  return visibleItems("patientOverviewReports", reports.value, patientRecordPageSize);
});

const visibleAppointments = computed(function () {
  return visibleItems("patientOverviewAppointments", appointments.value, patientRecordPageSize);
});

const visiblePrescriptions = computed(function () {
  return visibleItems("patientOverviewPrescriptions", prescriptions.value, patientRecordPageSize);
});

function patientStatusLabel(patient) {
  if (patient.enabled) {
    return "ACTIVO";
  }
  return "INACTIVO";
}

function patientDateOfBirth(patient) {
  const date = formatDate(patient.dateOfBirth);
  if (date) {
    return date;
  }
  return "Sin registrar";
}

function patientFieldValue(value) {
  if (value) {
    return value;
  }
  return "Sin registrar";
}
</script>
<template>
  <PageBackButton v-if="pageIsVisible" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />
  <section class="grid patient-overview-grid" v-if="pageIsVisible">
    <article class="card card-wide" v-if="userIsProfessional && !state.hidePatientSearchCard">
      <h2>Buscar paciente</h2>
      <form class="form patient-search-form" @submit.prevent>
        <label>
          <span>Paciente</span>
          <input v-model="state.patientSearchQuery" type="search" placeholder="Nombre, DNI/NIE o número de seguro" autocomplete="off">
        </label>
      </form>
      <ul class="list patient-search-results" v-if="patientList.length">
        <li v-for="item in visiblePatientList" :key="item.id">
          <div class="line">
            <strong>{{ item.fullName }}</strong>
            <p-button class="button secondary-button small-button" type="button" @click="loadPatientSummary(item.id)" :disabled="state.loadingPatientOverview" unstyled>
              Ver paciente
            </p-button>
          </div>
          <div class="meta">DNI/NIE: {{ formatDocumentNumber(item.documentNumber) }}</div>
          <div class="meta">{{ formatInsurance(item.insuranceNumber) }}</div>
        </li>
      </ul>
      <MoreResultsButton list-key="filteredPatients" :records="patientList" />
      <p class="empty" v-if="!patientList.length">No hay pacientes que coincidan con la búsqueda.</p>
    </article>
    <article class="card card-wide" v-if="state.patientOverviewError">
      <div class="form-feedback error">{{ state.patientOverviewError }}</div>
    </article>
    <article class="card card-wide patient-detail-card" v-if="selectedPatient">
      <div class="card-heading">
        <h2>{{ selectedPatient.fullName }}</h2>
        <div class="patient-detail-actions">
          <span class="status" :class="{ canceled: !selectedPatient.enabled }">{{ patientStatusLabel(selectedPatient) }}</span>
          <p-button class="button secondary-button small-button" type="button" @click="downloadPatientPdf" unstyled>
            Descargar PDF
          </p-button>
        </div>
      </div>
      <div class="patient-detail-grid">
        <div class="profile-detail">
          <span>Usuario</span>
          <strong>{{ selectedPatient.username }}</strong>
        </div>
        <div class="profile-detail">
          <span>Email</span>
          <strong>{{ selectedPatient.email }}</strong>
        </div>
        <div class="profile-detail">
          <span>DNI/NIE</span>
          <strong>{{ formatDocumentNumber(selectedPatient.documentNumber) }}</strong>
        </div>
        <div class="profile-detail">
          <span>Fecha de nacimiento</span>
          <strong>{{ patientDateOfBirth(selectedPatient) }}</strong>
        </div>
        <div class="profile-detail">
          <span>Seguro</span>
          <strong>{{ formatInsurance(selectedPatient.insuranceNumber) }}</strong>
        </div>
        <div class="profile-detail">
          <span>Grupo sanguíneo</span>
          <strong>{{ patientFieldValue(selectedPatient.bloodType) }}</strong>
        </div>
        <div class="profile-detail">
          <span>Alergias</span>
          <strong>{{ patientFieldValue(selectedPatient.allergies) }}</strong>
        </div>
      </div>
    </article>
    <article class="card card-wide patient-metrics-card" v-if="patientMetrics">
      <h2>Resumen del paciente</h2>
      <div class="patient-metric-strip">
        <div class="admin-metric-tile">
          <span>Citas</span>
          <strong>{{ patientMetrics.totalAppointments }}</strong>
          <small>Total registradas</small>
        </div>
        <div class="admin-metric-tile">
          <span>Registros</span>
          <strong>{{ patientMetrics.totalClinicalRecords }}</strong>
          <small>Recetas, informes, pruebas y vacunas</small>
        </div>
        <div class="admin-metric-tile">
          <span>Recetas</span>
          <strong>{{ patientMetrics.totalPrescriptions }}</strong>
          <small>Tratamientos emitidos</small>
        </div>
        <div class="admin-metric-tile">
          <span>Informes</span>
          <strong>{{ patientMetrics.totalReports }}</strong>
          <small>Informes médicos</small>
        </div>
        <div class="admin-metric-tile">
          <span>Pruebas</span>
          <strong>{{ patientMetrics.totalMedicalTests }}</strong>
          <small>Resultados registrados</small>
        </div>
        <div class="admin-metric-tile">
          <span>Vacunas</span>
          <strong>{{ patientMetrics.totalVaccines }}</strong>
          <small>Dosis administradas</small>
        </div>
      </div>
    </article>
    <AdminMetricsChart v-if="patientMetrics" class="patient-chart-card" title="Actividad clínica del paciente" :items="patientMetrics.clinicalActivity" />
    <div class="patient-records-grid" v-if="selectedPatient">
      <article class="card patient-clinical-card">
        <h2>Vacunas</h2>
        <ul class="list" v-if="vaccines.length">
          <li v-for="item in visibleVaccines" :key="item.id">
            <div class="line">
              <strong>{{ item.name }}</strong>
              <span class="status">VACUNA</span>
            </div>
            <div class="meta">Fecha: {{ formatDate(item.administeredAt) }}</div>
            <div class="meta" v-if="item.dose">Dosis: {{ item.dose }}</div>
            <div class="meta" v-if="item.notes">Notas: {{ item.notes }}</div>
          </li>
        </ul>
        <MoreResultsButton list-key="patientOverviewVaccines" :records="vaccines" :page-size="patientRecordPageSize" />
        <p class="empty" v-if="!vaccines.length">No hay vacunas registradas.</p>
      </article>
      <article class="card patient-clinical-card">
        <h2>Pruebas médicas</h2>
        <ul class="list" v-if="medicalTests.length">
          <li v-for="item in visibleMedicalTests" :key="item.id">
            <div class="line">
              <strong>{{ item.testName }}</strong>
              <span class="status">PRUEBA</span>
            </div>
            <div class="meta">Fecha: {{ formatDate(item.performedAt) }}</div>
            <div class="meta">Resultado: {{ item.result }}</div>
            <div class="meta" v-if="item.notes">Notas: {{ item.notes }}</div>
            <div class="meta" v-if="item.document">
              <p-button class="button secondary-button small-button document-download-button" type="button" @click="downloadMedicalTestDocument(item)" unstyled>
                Descargar fichero
              </p-button>
            </div>
          </li>
        </ul>
        <MoreResultsButton list-key="patientOverviewMedicalTests" :records="medicalTests" :page-size="patientRecordPageSize" />
        <p class="empty" v-if="!medicalTests.length">No hay pruebas médicas registradas.</p>
      </article>
      <article class="card patient-clinical-card">
        <h2>Informes médicos</h2>
        <ul class="list" v-if="reports.length">
          <li v-for="item in visibleReports" :key="item.id">
            <div class="line">
              <strong>{{ item.diagnosis }}</strong>
              <span class="status">CONSULTA</span>
            </div>
            <div class="meta">Fecha: {{ formatDate(item.createdAt) }}</div>
            <div class="meta">Resumen: {{ item.summary }}</div>
            <div class="meta" v-if="item.treatmentPlan">Plan de tratamiento: {{ item.treatmentPlan }}</div>
            <div class="meta" v-if="item.document">
              <p-button class="button secondary-button small-button document-download-button" type="button" @click="downloadMedicalReportDocument(item)" unstyled>
                Descargar fichero
              </p-button>
            </div>
          </li>
        </ul>
        <MoreResultsButton list-key="patientOverviewReports" :records="reports" :page-size="patientRecordPageSize" />
        <p class="empty" v-if="!reports.length">No hay informes médicos registrados.</p>
      </article>
      <article class="card patient-clinical-card patient-records-bottom-card">
        <h2>Citas</h2>
        <ul class="list" v-if="appointments.length">
          <li v-for="item in visibleAppointments" :key="item.id">
            <div class="line">
              <strong>{{ item.reason }}</strong>
              <span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
            </div>
            <div class="meta">Fecha: {{ formatDate(item.scheduledAt) }} | Hora: {{ formatTime(item.scheduledAt) }}</div>
            <div class="meta" v-if="item.notes">Notas: {{ item.notes }}</div>
          </li>
        </ul>
        <MoreResultsButton list-key="patientOverviewAppointments" :records="appointments" :page-size="patientRecordPageSize" />
        <p class="empty" v-if="!appointments.length">No hay citas registradas.</p>
      </article>
      <article class="card patient-clinical-card patient-records-bottom-card">
        <h2>Recetas</h2>
        <ul class="list" v-if="prescriptions.length">
          <li v-for="item in visiblePrescriptions" :key="item.id">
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
        <MoreResultsButton list-key="patientOverviewPrescriptions" :records="prescriptions" :page-size="patientRecordPageSize" />
        <p class="empty" v-if="!prescriptions.length">No hay recetas registradas.</p>
      </article>
    </div>
    <article class="card card-wide" v-if="!userIsProfessional">
      <h2>Pacientes</h2>
      <p class="empty">La búsqueda de pacientes está disponible para perfiles de profesional.</p>
    </article>
  </section>
</template>
