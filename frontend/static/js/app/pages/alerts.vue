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

const alertHelpText = "En esta tarjeta se muestran los mensajes no leídos, recetas próximas a caducar, citas programadas, citas canceladas y actividad clínica reciente.";

function alertKey(item) {
  return item.type + item.date + item.title;
}

function alertClass(item) {
  return [
    item.severity.toLowerCase(),
    { "message-status": item.type === "MENSAJE" }
  ];
}

</script>

<template>
  <PageBackButton v-if="pageIsVisible" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />
  <section class="grid profile-page-grid" v-if="pageIsVisible">
    <article class="card">
      <div class="card-heading">
        <h2>Mis avisos</h2>
        <div class="info-tooltip">
          <p-button class="info-button" type="button" aria-label="Información sobre Mis avisos" unstyled>i</p-button>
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
      <p class="empty" v-if="!state.alerts.length">No hay avisos importantes.</p>
    </article>
  </section>
</template>
