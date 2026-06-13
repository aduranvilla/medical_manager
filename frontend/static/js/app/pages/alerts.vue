<script setup>
import { computed } from "vue";
import { usePortal } from "../composables/use-portal.js";

const {
  PAGES,
  ROUTES,
  state,
  formatDate,
  formatTime,
  setPage,
  isPatient,
  visibleItems
} = usePortal();

const pageIsVisible = computed(function () {
  return !state.loading && !state.error && state.currentPage === PAGES.alerts;
});

const visibleAlerts = computed(function () {
  return visibleItems("alerts", state.alerts);
});

const alertHelpText = "En esta tarjeta se muestran mensajes no leídos, citas programadas, recetas próximas a caducar, próximas dosis de vacunas, pruebas e informes recientes y citas canceladas.";

function alertKey(item) {
  return item.type + item.date + item.title;
}

function alertClass(item) {
  return [
    item.severity.toLowerCase(),
    `alert-${item.type.toLowerCase()}`
  ];
}

</script>

<template>
  <PageBackButton v-if="pageIsVisible" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />
  <section class="grid profile-page-grid" v-if="pageIsVisible">
    <article class="card">
      <div class="card-heading">
        <h2>Mis alertas</h2>
        <div class="info-tooltip">
          <p-button class="info-button" type="button" aria-label="Información sobre Mis alertas" unstyled>i</p-button>
          <div class="tooltip-content" role="tooltip">{{ alertHelpText }}</div>
        </div>
      </div>
      <ul class="list" v-if="state.alerts.length">
        <li v-for="item in visibleAlerts" :key="alertKey(item)">
          <div class="line">
            <strong>{{ item.title }}</strong>
            <span class="status" :class="alertClass(item)">{{ item.type }}</span>
          </div>
          <div class="meta">{{ formatDate(item.date) }} <span v-if="item.type !== 'RECETA' && formatTime(item.date)">| Hora: {{ formatTime(item.date) }}</span></div>
          <div class="meta">{{ item.description }}</div>
          <div class="meta" v-if="isPatient() && item.professionalName">Doctor: {{ item.professionalName }}</div>
        </li>
      </ul>
      <MoreResultsButton list-key="alerts" :records="state.alerts" />
      <p class="empty" v-if="!state.alerts.length">No hay alertas importantes.</p>
    </article>
  </section>
</template>
