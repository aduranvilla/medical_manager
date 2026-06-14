<script setup>
import { computed } from "vue";
import { usePortal } from "../composables/use-portal.js";

const {
  PAGES,
  ROUTES,
  state,
  normalizeStatus,
  formatAppointmentStatus,
  formatProfessionalSummary,
  formatDate,
  formatTime,
  setPage,
  openPatientHistory,
  isPatient,
  isProfessional,
  loadAppointmentSlots,
  orderedPatientAppointments,
  filteredProfessionalAppointments,
  visibleItems,
  submitAppointment,
  cancelAppointment
} = usePortal();

const pageIsVisible = computed(function () {
  return !state.loading && !state.error && state.currentPage === PAGES.appointments;
});

const userIsPatient = computed(function () {
  return isPatient();
});

const userIsProfessional = computed(function () {
  return isProfessional();
});

const appointmentList = computed(function () {
  if (userIsPatient.value) {
    return orderedPatientAppointments();
  }
  return filteredProfessionalAppointments();
});

const visibleAppointments = computed(function () {
  return visibleItems("appointments", appointmentList.value);
});

const timeSelectDisabled = computed(function () {
  return !state.appointmentForm.professionalId || !state.appointmentForm.date || !state.appointmentAvailableSlots.length;
});

const timePlaceholder = computed(function () {
  if (state.appointmentForm.professionalId && state.appointmentForm.date) {
    return "Seleccione una hora";
  }
  return "Seleccione doctor y fecha";
});

const noAvailableSlots = computed(function () {
  return state.appointmentForm.professionalId && state.appointmentForm.date && !state.appointmentAvailableSlots.length && !state.appointmentSlotError;
});

const submittingAppointment = computed(function () {
  return state.submitting && state.actionTarget === "appointment";
});

const appointmentFormIsReady = computed(function () {
  return state.appointmentForm.professionalId && state.appointmentForm.date && state.appointmentForm.time;
});

const appointmentTitle = computed(function () {
  if (userIsPatient.value) {
    return "Mis citas";
  }
  return "Todas las citas";
});

const todayDate = computed(function () {
  const now = new Date();
  const timezoneOffset = now.getTimezoneOffset() * 60000;
  return new Date(now.getTime() - timezoneOffset).toISOString().slice(0, 10);
});

function actionSuccess(target) {
  return state.actionTarget === target && state.actionSuccess;
}

function actionError(target) {
  return state.actionTarget === target && state.actionError;
}

function canCancelAppointment(item) {
  return item.status === "SCHEDULED";
}

function cancelButtonLabel(item) {
  if (state.cancelingAppointmentId === item.id) {
    return "Anulando...";
  }
  return "Anular cita";
}
</script>
<template>
  <PageBackButton v-if="pageIsVisible" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />
  <section v-if="pageIsVisible" class="grid appointment-page-grid">
    <article class="card" v-if="userIsPatient">
      <h2>Solicitar cita</h2>
      <p class="empty">Selecciona el doctor, la fecha y el motivo de la consulta.</p>
      <form class="form" @submit.prevent="submitAppointment">
        <label class="appointment-professional-field">
          <span>Doctor</span>
          <select v-model="state.appointmentForm.professionalId" @change="loadAppointmentSlots" required>
            <option value="">Seleccione a un profesional</option>
            <option v-for="item in state.professionals" :key="item.id" :value="String(item.id)">
              {{ formatProfessionalSummary(item) }}
            </option>
          </select>
        </label>
        <label class="appointment-date-field">
          <span>Fecha</span>
          <input v-model="state.appointmentForm.date" type="date" :min="todayDate" @change="loadAppointmentSlots" required>
        </label>
        <label class="appointment-time-field">
          <span>Hora</span>
          <select v-model="state.appointmentForm.time" :disabled="timeSelectDisabled" required>
            <option value="">{{ timePlaceholder }}</option>
            <option v-for="slot in state.appointmentAvailableSlots" :key="slot" :value="slot">
              {{ slot }}
            </option>
          </select>
        </label>
        <FeedbackMessage error v-if="state.appointmentSlotError">{{ state.appointmentSlotError }}</FeedbackMessage>
        <EmptyState v-if="noAvailableSlots">No hay horas disponibles para la fecha seleccionada.</EmptyState>
        <label class="appointment-reason-field">
          <span>Motivo</span>
          <p-input-text class="prime-portal-input" v-model="state.appointmentForm.reason" maxlength="255" required></p-input-text>
        </label>
        <label>
          <span>Notas</span>
          <textarea v-model="state.appointmentForm.notes" rows="3" maxlength="2000"></textarea>
        </label>
        <FeedbackMessage v-if="actionSuccess('appointment')">{{ state.actionSuccess }}</FeedbackMessage>
        <FeedbackMessage error v-if="actionError('appointment')">{{ state.actionError }}</FeedbackMessage>
        <p-button class="button" :label="submittingAppointment ? 'Enviando...' : 'Solicitar cita'" unstyled type="submit" :disabled="state.submitting || !appointmentFormIsReady"></p-button>
      </form>
    </article>
    <AppointmentCalendar v-if="userIsPatient" card-class="appointment-calendar-card" list-key="appointmentCalendarAppointments" person-label="Profesional" person-name-field="professionalName" />
    <article class="card appointment-filter-card" v-if="userIsProfessional">
      <h2>Filtros</h2>
      <form class="form">
        <label>
          <span>Filtrar por día</span>
          <input v-model="state.appointmentFilters.date" type="date">
        </label>
        <div class="appointment-filter-actions" v-if="state.appointmentFilters.date">
          <p-button class="button secondary-button small-button" type="button" @click="state.appointmentFilters.date = ''" unstyled>
            Limpiar filtro
          </p-button>
        </div>
      </form>
    </article>
    <article class="card card-wide">
      <div class="card-heading">
        <h2>{{ appointmentTitle }}</h2>
      </div>
      <FeedbackMessage v-if="actionSuccess('appointmentCancel')">{{ state.actionSuccess }}</FeedbackMessage>
      <FeedbackMessage error v-if="actionError('appointmentCancel')">{{ state.actionError }}</FeedbackMessage>
      <ul class="list" v-if="appointmentList.length">
        <li v-for="item in visibleAppointments" :key="item.id">
          <div class="line">
            <strong>{{ item.reason }}</strong>
            <span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
          </div>
          <div class="meta">Fecha: {{ formatDate(item.scheduledAt) }} | Hora: {{ formatTime(item.scheduledAt) }}</div>
          <div class="meta" v-if="item.notes">{{ item.notes }}</div>
          <div class="meta" v-if="userIsPatient">Profesional: {{ item.professionalName }}</div>
          <div class="meta" v-if="userIsProfessional">Paciente: {{ item.patientName }}</div>
          <div class="list-actions" v-if="userIsProfessional || canCancelAppointment(item)">
            <p-button v-if="userIsProfessional" class="button secondary-button small-button" type="button" @click="openPatientHistory(item.patientId)" unstyled>
              Ver paciente
            </p-button>
            <p-button v-if="canCancelAppointment(item)" class="button secondary-button danger-button small-button" :label="cancelButtonLabel(item)" unstyled type="button" @click="cancelAppointment(item)" :disabled="state.cancelingAppointmentId === item.id"></p-button>
          </div>
        </li>
      </ul>
      <MoreResultsButton list-key="appointments" :records="appointmentList" />
      <EmptyState v-if="!appointmentList.length">No hay citas registradas.</EmptyState>
    </article>
  </section>
</template>
