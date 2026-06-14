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
  isPatient,
  isProfessional,
  orderedPrescriptions,
  orderedReports,
  orderedDashboardMedicalTests,
  orderedVaccineResults,
  orderedPatientAppointments,
  orderedPatientSummaryAppointments,
  orderedPatientSummaryPrescriptions,
  orderedPatientSummaryMedicalTests,
  orderedPatientSummaryReports,
  orderedPatientSummaryVaccines,
  prescriptionStatusLabel,
  prescriptionStatusClass,
  prescriptionExpirationLabel,
  visibleItems,
  downloadMyClinicalPdf,
  downloadPatientPdf,
  downloadMedicalReportDocument,
  downloadMedicalTestDocument
} = usePortal();

const pageIsVisible = computed(function () {
  return !state.loading && !state.error && (state.currentPage === PAGES.patientStatus || state.currentPage === PAGES.patientHistory);
});

const patientOverviewView = computed(function () {
  return state.currentPage === PAGES.patientHistory && isProfessional();
});

const patientHistoryView = computed(function () {
  return state.currentPage === PAGES.patientStatus && isPatient();
});

const canViewHistory = computed(function () {
  return patientHistoryView.value || (patientOverviewView.value && selectedPatient.value);
});

const pendingPatientOverview = computed(function () {
  return patientOverviewView.value && state.loadingPatientOverview && !selectedPatient.value;
});

const selectedPatient = computed(function () {
  return state.selectedPatientDetails;
});

const patientMetrics = computed(function () {
  return state.patientOverviewMetrics;
});

const appointments = computed(function () {
  if (patientOverviewView.value) {
    return orderedPatientSummaryAppointments();
  }
  return orderedPatientAppointments();
});

const prescriptions = computed(function () {
  if (patientOverviewView.value) {
    return orderedPatientSummaryPrescriptions();
  }
  return orderedPrescriptions();
});

const reports = computed(function () {
  if (patientOverviewView.value) {
    return orderedPatientSummaryReports();
  }
  return orderedReports();
});

const medicalTests = computed(function () {
  if (patientOverviewView.value) {
    return orderedPatientSummaryMedicalTests();
  }
  return orderedDashboardMedicalTests();
});

const vaccines = computed(function () {
  if (patientOverviewView.value) {
    return orderedPatientSummaryVaccines();
  }
  return orderedVaccineResults();
});

const listKeyPrefix = computed(function () {
  if (patientOverviewView.value) {
    return "patientOverview";
  }
  return "patientStatus";
});

const recordPageSize = computed(function () {
  if (patientOverviewView.value) {
    return patientRecordPageSize;
  }
  return undefined;
});

const visibleAppointments = computed(function () {
  return visibleItems(`${listKeyPrefix.value}Appointments`, appointments.value, recordPageSize.value);
});

const visiblePrescriptions = computed(function () {
  return visibleItems(`${listKeyPrefix.value}Prescriptions`, prescriptions.value, recordPageSize.value);
});

const visibleReports = computed(function () {
  return visibleItems(`${listKeyPrefix.value}Reports`, reports.value, recordPageSize.value);
});

const visibleMedicalTests = computed(function () {
  return visibleItems(`${listKeyPrefix.value}MedicalTests`, medicalTests.value, recordPageSize.value);
});

const visibleVaccines = computed(function () {
  return visibleItems(`${listKeyPrefix.value}Vaccines`, vaccines.value, recordPageSize.value);
});

const summaryCounts = computed(function () {
  if (patientOverviewView.value && patientMetrics.value) {
    return {
      appointments: patientMetrics.value.totalAppointments,
      prescriptions: patientMetrics.value.totalPrescriptions,
      reports: patientMetrics.value.totalReports,
      medicalTests: patientMetrics.value.totalMedicalTests,
      vaccines: patientMetrics.value.totalVaccines
    };
  }

  return {
    appointments: state.appointments.length,
    prescriptions: state.prescriptions.length,
    reports: state.reports.length,
    medicalTests: state.dashboardMedicalTests.length,
    vaccines: state.vaccineResults.length
  };
});

const backPage = computed(function () {
  return PAGES.dashboard;
});

const backRoute = computed(function () {
  return ROUTES.dashboard;
});

const historyTitle = computed(function () {
  if (patientOverviewView.value && selectedPatient.value) {
    return selectedPatient.value.fullName;
  }
  return "Mi historial clínico";
});

const emptyAccessTitle = computed(function () {
  if (state.currentPage === PAGES.patientHistory) {
    return "Historial del paciente";
  }
  return "Mi historial clínico";
});
</script>

<template>
  <div class="page-actions" v-if="pageIsVisible">
    <p-button class="button secondary-button" type="button" @click="setPage(backPage, backRoute)" unstyled>
      Volver al portal
    </p-button>
    <p-button
        v-if="patientOverviewView"
        class="button secondary-button"
        type="button"
        @click="setPage(PAGES.patients, ROUTES.patients)"
        unstyled
    >
      Volver a pacientes
    </p-button>
  </div>
  <section v-if="pageIsVisible" class="grid patient-overview-grid">
    <article class="card card-wide" v-if="state.patientOverviewError">
      <div class="form-feedback error">{{ state.patientOverviewError }}</div>
    </article>
    <article class="card card-wide patient-detail-card" v-if="canViewHistory">
      <div class="card-heading">
        <h2>{{ historyTitle }}</h2>
        <div class="patient-detail-actions">
          <span v-if="patientOverviewView && selectedPatient" class="status" :class="{ canceled: !selectedPatient.enabled }">{{ selectedPatient.enabled ? "ACTIVO" : "INACTIVO" }}</span>
          <p-button class="button secondary-button small-button" type="button" @click="patientOverviewView ? downloadPatientPdf() : downloadMyClinicalPdf()" unstyled>
            Descargar PDF
          </p-button>
        </div>
      </div>
      <div class="patient-detail-grid" v-if="patientOverviewView && selectedPatient">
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
          <strong>{{ formatDate(selectedPatient.dateOfBirth) || "Sin registrar" }}</strong>
        </div>
        <div class="profile-detail">
          <span>Seguro</span>
          <strong>{{ formatInsurance(selectedPatient.insuranceNumber) }}</strong>
        </div>
        <div class="profile-detail">
          <span>Grupo sanguíneo</span>
          <strong>{{ selectedPatient.bloodType || "Sin registrar" }}</strong>
        </div>
        <div class="profile-detail">
          <span>Alergias</span>
          <strong>{{ selectedPatient.allergies || "Sin registrar" }}</strong>
        </div>
        <div class="profile-detail">
          <span>Dirección</span>
          <strong>{{ selectedPatient.address || "Sin registrar" }}</strong>
        </div>
      </div>
      <div class="patient-detail-grid" v-else>
        <div class="profile-detail">
          <span>Citas</span>
          <strong>{{ summaryCounts.appointments }}</strong>
        </div>
        <div class="profile-detail">
          <span>Recetas</span>
          <strong>{{ summaryCounts.prescriptions }}</strong>
        </div>
        <div class="profile-detail">
          <span>Informes médicos</span>
          <strong>{{ summaryCounts.reports }}</strong>
        </div>
        <div class="profile-detail">
          <span>Pruebas médicas</span>
          <strong>{{ summaryCounts.medicalTests }}</strong>
        </div>
        <div class="profile-detail">
          <span>Vacunas</span>
          <strong>{{ summaryCounts.vaccines }}</strong>
        </div>
      </div>
    </article>
    <article class="card card-wide patient-metrics-card" v-if="patientOverviewView && patientMetrics">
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
    <AdminMetricsChart v-if="patientOverviewView && patientMetrics" class="patient-chart-card" title="Actividad clínica del paciente" :items="patientMetrics.clinicalActivity" />
    <div class="patient-records-grid" v-if="canViewHistory">
      <article class="card patient-clinical-card patient-records-bottom-card">
        <h2>Citas</h2>
        <ul class="list patient-record-list" v-if="appointments.length">
          <li v-for="item in visibleAppointments" :key="item.id">
            <div class="line">
              <strong>{{ item.reason }}</strong>
              <span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
            </div>
            <div class="meta">Fecha: {{ formatDate(item.scheduledAt) }}</div>
            <div class="meta">Hora: {{ formatTime(item.scheduledAt) }}</div>
            <div class="meta" v-if="item.notes">{{ item.notes }}</div>
            <div class="meta" v-if="patientHistoryView && item.professionalName">Profesional: {{ item.professionalName }}</div>
          </li>
        </ul>
        <MoreResultsButton :list-key="`${listKeyPrefix}Appointments`" :records="appointments" :page-size="recordPageSize" />
        <p class="empty" v-if="!appointments.length">No hay citas registradas.</p>
      </article>
      <article class="card patient-clinical-card patient-records-bottom-card">
        <h2>Recetas</h2>
        <ul class="list patient-record-list" v-if="prescriptions.length">
          <li v-for="item in visiblePrescriptions" :key="item.id">
            <div class="line">
              <strong>{{ item.medication }}</strong>
              <span class="status" :class="prescriptionStatusClass(item)">{{ prescriptionStatusLabel(item) }}</span>
            </div>
            <div class="meta">Emisión: {{ formatDate(item.issuedAt) }}</div>
            <div class="meta">Expiración: {{ prescriptionExpirationLabel(item) }}</div>
            <div class="meta">Dosis: {{ item.dosage }}</div>
            <div class="meta">Instrucciones: {{ item.instructions }}</div>
            <div class="meta" v-if="patientHistoryView && item.professionalName">Profesional: {{ item.professionalName }}</div>
          </li>
        </ul>
        <MoreResultsButton :list-key="`${listKeyPrefix}Prescriptions`" :records="prescriptions" :page-size="recordPageSize" />
        <p class="empty" v-if="!prescriptions.length">No hay recetas registradas.</p>
      </article>
      <article class="card patient-clinical-card">
        <h2>Pruebas médicas</h2>
        <ul class="list patient-record-list" v-if="medicalTests.length">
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
            <div class="meta" v-if="patientHistoryView && item.professionalName">Profesional: {{ item.professionalName }}</div>
          </li>
        </ul>
        <MoreResultsButton :list-key="`${listKeyPrefix}MedicalTests`" :records="medicalTests" :page-size="recordPageSize" />
        <p class="empty" v-if="!medicalTests.length">No hay pruebas médicas registradas.</p>
      </article>
      <article class="card patient-clinical-card">
        <h2>Informes médicos</h2>
        <ul class="list patient-record-list" v-if="reports.length">
          <li v-for="item in visibleReports" :key="item.id">
            <div class="line">
              <strong>{{ item.diagnosis }}</strong>
              <span class="status">INFORME</span>
            </div>
            <div class="meta">Fecha: {{ formatDate(item.createdAt) }}</div>
            <div class="meta">Resumen: {{ item.summary }}</div>
            <div class="meta" v-if="item.treatmentPlan">Plan de tratamiento: {{ item.treatmentPlan }}</div>
            <div class="meta" v-if="item.document">
              <p-button class="button secondary-button small-button document-download-button" type="button" @click="downloadMedicalReportDocument(item)" unstyled>
                Descargar fichero
              </p-button>
            </div>
            <div class="meta" v-if="patientHistoryView && item.professionalName">Profesional: {{ item.professionalName }}</div>
          </li>
        </ul>
        <MoreResultsButton :list-key="`${listKeyPrefix}Reports`" :records="reports" :page-size="recordPageSize" />
        <p class="empty" v-if="!reports.length">No hay informes médicos registrados.</p>
      </article>
      <article class="card patient-clinical-card">
        <h2>Vacunas</h2>
        <ul class="list patient-record-list" v-if="vaccines.length">
          <li v-for="item in visibleVaccines" :key="item.id">
            <div class="line">
              <strong>{{ item.name }}</strong>
              <span class="status">VACUNA</span>
            </div>
            <div class="meta">Fecha: {{ formatDate(item.administeredAt) }}</div>
            <div class="meta" v-if="item.dose">Dosis: {{ item.dose }}</div>
            <div class="meta" v-if="item.nextDoseAt">Próxima dosis: {{ formatDate(item.nextDoseAt) }}</div>
            <div class="meta" v-if="item.notes">{{ item.notes }}</div>
            <div class="meta" v-if="patientHistoryView && item.professionalName">Profesional: {{ item.professionalName }}</div>
          </li>
        </ul>
        <MoreResultsButton :list-key="`${listKeyPrefix}Vaccines`" :records="vaccines" :page-size="recordPageSize" />
        <p class="empty" v-if="!vaccines.length">No hay vacunas registradas.</p>
      </article>
    </div>
    <article class="card card-wide" v-if="!canViewHistory && !pendingPatientOverview && !state.patientOverviewError">
      <h2>{{ emptyAccessTitle }}</h2>
      <p class="empty">Esta vista no está disponible para tu perfil.</p>
    </article>
  </section>
</template>
