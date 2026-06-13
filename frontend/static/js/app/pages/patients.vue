<script setup>
import { computed } from "vue";
import { usePortal } from "../composables/use-portal.js";

const {
  PAGES,
  ROUTES,
  state,
  formatInsurance,
  formatDocumentNumber,
  setPage,
  isProfessional,
  openPatientHistory,
  visibleItems,
  filteredPatients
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
</script>

<template>
  <PageBackButton v-if="pageIsVisible" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />
  <section class="grid patient-overview-grid" v-if="pageIsVisible">
    <article class="card card-wide" v-if="userIsProfessional">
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
            <p-button class="button secondary-button small-button" type="button" @click="openPatientHistory(item.id)" :disabled="state.loadingPatientOverview" unstyled>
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
    <article class="card card-wide" v-if="!userIsProfessional">
      <h2>Pacientes</h2>
      <p class="empty">La búsqueda de pacientes está disponible para perfiles de profesional.</p>
    </article>
  </section>
</template>
