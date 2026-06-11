<script setup>
import { computed } from "vue";
import { usePortal } from "../composables/use-portal.js";

const {
  PAGES,
  ROUTES,
  state,
  normalizeStatus,
  formatAppointmentStatus,
  formatDate,
  formatTime,
  setPage,
  isPatient,
  orderedPrescriptions,
  prescriptionStatusLabel,
  prescriptionStatusClass,
  prescriptionExpirationLabel,
  orderedReports,
  orderedDashboardMedicalTests,
  orderedVaccineResults,
  orderedPatientAppointments,
  visibleItems,
  downloadMyClinicalPdf,
  downloadMedicalReportDocument,
  downloadMedicalTestDocument
} = usePortal();

const pageIsVisible = computed(function () {
  return !state.loading && !state.error && state.currentPage === PAGES.patientStatus;
});

const userIsPatient = computed(function () {
  return isPatient();
});

const appointments = computed(function () {
  return orderedPatientAppointments();
});

const prescriptions = computed(function () {
  return orderedPrescriptions();
});

const reports = computed(function () {
  return orderedReports();
});

const medicalTests = computed(function () {
  return orderedDashboardMedicalTests();
});

const vaccines = computed(function () {
  return orderedVaccineResults();
});

const visibleAppointments = computed(function () {
  return visibleItems("patientStatusAppointments", appointments.value);
});

const visiblePrescriptions = computed(function () {
  return visibleItems("patientStatusPrescriptions", prescriptions.value);
});

const visibleReports = computed(function () {
  return visibleItems("patientStatusReports", reports.value);
});

const visibleMedicalTests = computed(function () {
  return visibleItems("patientStatusMedicalTests", medicalTests.value);
});

const visibleVaccines = computed(function () {
  return visibleItems("patientStatusVaccines", vaccines.value);
});
</script>
<template>
  <PageBackButton v-if="pageIsVisible" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />
  <section v-if="pageIsVisible" class="grid patient-overview-grid">
    <article class="card card-wide" v-if="userIsPatient">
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
    <article class="card patient-clinical-card" v-if="userIsPatient">
      <h2>Citas</h2>
      <ul class="list" v-if="state.appointments.length">
        <li v-for="item in visibleAppointments" :key="item.id">
          <div class="line">
            <strong>{{ item.reason }}</strong>
            <span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
          </div>
          <div class="meta">Fecha: {{ formatDate(item.scheduledAt) }} | Hora: {{ formatTime(item.scheduledAt) }}</div>
          <div class="meta" v-if="item.notes">{{ item.notes }}</div>
          <div class="meta">Profesional: {{ item.professionalName }}</div>
        </li>
      </ul>
      <MoreResultsButton list-key="patientStatusAppointments" :records="appointments" />
      <p class="empty" v-if="!state.appointments.length">No hay citas registradas.</p>
    </article>
    <article class="card patient-clinical-card" v-if="userIsPatient">
      <h2>Recetas</h2>
      <ul class="list" v-if="state.prescriptions.length">
        <li v-for="item in visiblePrescriptions" :key="item.id">
          <div class="line">
            <strong>{{ item.medication }}</strong>
            <span class="status" :class="prescriptionStatusClass(item)">{{ prescriptionStatusLabel(item) }}</span>
          </div>
          <div class="meta">{{ item.dosage }} | Emisión: {{ formatDate(item.issuedAt) }}</div>
          <div class="meta">Caducidad: {{ prescriptionExpirationLabel(item) }}</div>
          <div class="meta">{{ item.instructions }}</div>
          <div class="meta">Profesional: {{ item.professionalName }}</div>
        </li>
      </ul>
      <MoreResultsButton list-key="patientStatusPrescriptions" :records="prescriptions" />
      <p class="empty" v-if="!state.prescriptions.length">No hay recetas registradas.</p>
    </article>
    <article class="card patient-clinical-card" v-if="userIsPatient">
      <h2>Informes médicos</h2>
      <ul class="list" v-if="state.reports.length">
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
          <div class="meta">Profesional: {{ item.professionalName }}</div>
        </li>
      </ul>
      <MoreResultsButton list-key="patientStatusReports" :records="reports" />
      <p class="empty" v-if="!state.reports.length">No hay informes médicos registrados.</p>
    </article>
    <article class="card patient-clinical-card" v-if="userIsPatient">
      <h2>Pruebas médicas</h2>
      <ul class="list" v-if="state.dashboardMedicalTests.length">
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
          <div class="meta">Profesional: {{ item.professionalName }}</div>
        </li>
      </ul>
      <MoreResultsButton list-key="patientStatusMedicalTests" :records="medicalTests" />
      <p class="empty" v-if="!state.dashboardMedicalTests.length">No hay pruebas médicas registradas.</p>
    </article>
    <article class="card card-wide" v-if="userIsPatient">
      <h2>Vacunas</h2>
      <ul class="list" v-if="state.vaccineResults.length">
        <li v-for="item in visibleVaccines" :key="item.id">
          <div class="line">
            <strong>{{ item.name }}</strong>
            <span class="status">VACUNA</span>
          </div>
          <div class="meta">{{ formatDate(item.administeredAt) }}</div>
          <div class="meta" v-if="item.dose">Dosis: {{ item.dose }}</div>
          <div class="meta" v-if="item.notes">{{ item.notes }}</div>
          <div class="meta">Profesional: {{ item.professionalName }}</div>
        </li>
      </ul>
      <MoreResultsButton list-key="patientStatusVaccines" :records="vaccines" />
      <p class="empty" v-if="!state.vaccineResults.length">No hay vacunas registradas.</p>
    </article>
    <article class="card card-wide" v-if="!userIsPatient">
      <h2>Mi historial clínico</h2>
      <p class="empty">Esta vista está disponible para perfiles de paciente.</p>
    </article>
  </section>
</template>
