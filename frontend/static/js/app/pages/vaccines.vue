<script setup>
import { computed } from "vue";
import { usePortal } from "../composables/use-portal.js";

const {
  PAGES,
  ROUTES,
  state,
  formatPatientSummary,
  formatDate,
  setPage,
  isPatient,
  isProfessional,
  loadVaccines,
  orderedVaccineResults,
  selectedVaccinePatientName,
  visibleItems,
  submitVaccine
} = usePortal();

const pageIsVisible = computed(function () {
  return !state.loading && !state.error && state.currentPage === PAGES.vaccines;
});

const userIsPatient = computed(function () {
  return isPatient();
});

const userIsProfessional = computed(function () {
  return isProfessional();
});

const selectedPatientId = computed(function () {
  return state.vaccineFilters.patientId;
});

const canManageVaccines = computed(function () {
  return userIsProfessional.value && selectedPatientId.value;
});

const vaccineResults = computed(function () {
  return orderedVaccineResults();
});

const visibleVaccines = computed(function () {
  return visibleItems("vaccineResults", vaccineResults.value);
});

const savingVaccine = computed(function () {
  return state.submitting && state.actionTarget === "vaccine";
});

const vaccineSubmitLabel = computed(function () {
  if (savingVaccine.value) {
    return "Guardando...";
  }
  return "Crear vacuna";
});

const vaccineListTitle = computed(function () {
  if (userIsPatient.value) {
    return "Mis vacunas";
  }
  return "Vacunas del paciente";
});
</script>

<template>
  <PageBackButton v-if="pageIsVisible" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />
  <section class="grid professional-page-grid" v-if="pageIsVisible">
    <article class="card card-wide professional-filter-card" v-if="userIsProfessional">
      <h2>Vacunas</h2>
      <form class="form">
        <label>
          <span>Paciente</span>
          <select v-model="state.vaccineFilters.patientId" @change="loadVaccines" required>
            <option value="">Seleccione a un paciente</option>
            <option v-for="item in state.patients" :key="item.id" :value="String(item.id)">
              {{ formatPatientSummary(item) }}
            </option>
          </select>
        </label>
      </form>
    </article>
    <p class="empty professional-selection-message" v-if="userIsProfessional && !selectedPatientId">
      Selecciona un paciente para registrar o consultar sus vacunas.
    </p>
    <article class="card" v-if="canManageVaccines">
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
        <p-button class="button" type="submit" :disabled="state.submitting || !selectedPatientId" unstyled>
          {{ vaccineSubmitLabel }}
        </p-button>
      </form>
    </article>
    <article class="card" :class="{ 'card-wide': userIsPatient }" v-if="userIsPatient || selectedPatientId">
      <h2>{{ vaccineListTitle }}</h2>
      <div class="form-feedback error" v-if="state.vaccineResultError">{{ state.vaccineResultError }}</div>
      <ul class="list" v-else-if="state.vaccineResults.length">
        <li v-for="item in visibleVaccines" :key="item.id">
          <div class="line">
            <strong>{{ item.name }}</strong>
            <span class="status">VACUNA</span>
          </div>
          <div class="meta">{{ formatDate(item.administeredAt) }}</div>
          <div class="meta" v-if="item.dose">Dosis: {{ item.dose }}</div>
          <div class="meta" v-if="item.notes">{{ item.notes }}</div>
          <div class="meta" v-if="userIsProfessional">Paciente: {{ item.patientName }}</div>
          <div class="meta" v-if="userIsPatient">Profesional: {{ item.professionalName }}</div>
        </li>
      </ul>
      <MoreResultsButton list-key="vaccineResults" :records="vaccineResults" />
      <p class="empty" v-if="!state.vaccineResults.length">No hay vacunas registradas.</p>
    </article>
  </section>
</template>
