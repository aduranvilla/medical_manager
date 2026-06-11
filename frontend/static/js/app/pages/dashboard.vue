<script setup>
import { computed } from "vue";
import { usePortal } from "../composables/use-portal.js";

const {
  PAGES,
  QUICK_NOTE_CHARACTER_LIMIT,
  ROUTES,
  FUTURE_APPOINTMENT_PAGE_SIZE,
  state,
  normalizeStatus,
  formatAppointmentStatus,
  formatDate,
  formatShortDateTime,
  formatTime,
  setPage,
  openPatientHistory,
  isPatient,
  isProfessional,
  dashboardAlerts,
  visibleQuickNotes,
  hasOlderQuickNotes,
  hasNewerQuickNotes,
  quickNoteCharacterCount,
  futureProfessionalAppointments,
  visibleItems,
  unreadMessageConversationCount,
  submitQuickNote,
  removeQuickNote,
  toggleQuickNoteAsDone,
  showOlderQuickNotes,
  showNewerQuickNotes
} = usePortal();

const userIsPatient = computed(function () {
  return isPatient();
});

const userIsProfessional = computed(function () {
  return isProfessional();
});

const unreadConversations = computed(function () {
  return unreadMessageConversationCount();
});

const upcomingAppointments = computed(function () {
  return futureProfessionalAppointments();
});

const visibleProfessionalAppointments = computed(function () {
  return visibleItems(
      "dashboardProfessionalUpcomingAppointments",
      upcomingAppointments.value,
      FUTURE_APPOINTMENT_PAGE_SIZE
  );
});

const visiblePatientAppointments = computed(function () {
  return visibleItems(
      "dashboardPatientUpcomingAppointments",
      upcomingAppointments.value,
      FUTURE_APPOINTMENT_PAGE_SIZE
  );
});

const quickNotes = computed(function () {
  return visibleQuickNotes();
});

const alerts = computed(function () {
  return dashboardAlerts();
});

function alertClass(item) {
  const severity = item.severity ? item.severity.toLowerCase() : "";
  return [
    severity,
    { "message-status": item.type === "MENSAJE" }
  ];
}

</script>
<template>
  <section class="grid" :class="{ 'professional-dashboard-grid': userIsProfessional, 'patient-dashboard-grid': userIsPatient }" v-if="!state.loading && !state.error && state.currentPage === PAGES.dashboard">
    <div class="patient-actions-column" v-if="userIsPatient">
      <article class="card portal-action-card">
        <div>
          <h2>Mi historial</h2>
          <p class="empty">Consulta el estado completo de tus citas, recetas, informes, pruebas y vacunas.</p>
        </div>
        <p-button class="button secondary-button" type="button" @click="setPage(PAGES.patientStatus, ROUTES.patientStatus)" unstyled>
          Ver historial
        </p-button>
      </article>
      <article class="card portal-action-card">
        <div>
          <h2>Citas</h2>
          <p class="empty">Solicita una cita con un profesional sanitario.</p>
        </div>
        <p-button class="button secondary-button" type="button" @click="setPage(PAGES.appointments, ROUTES.appointments)" unstyled>
          Solicitar cita
        </p-button>
      </article>
      <article class="card portal-action-card">
        <div>
          <h2>Recetas</h2>
          <p class="empty">Consulta las recetas que tienes asignadas.</p>
        </div>
        <p-button class="button secondary-button" type="button" @click="setPage(PAGES.prescriptions, ROUTES.prescriptions)" unstyled>
          Consultar recetas
        </p-button>
      </article>
      <article class="card portal-action-card">
        <div>
          <h2>Resultados médicos</h2>
          <p class="empty">Consulta tus pruebas e informes médicos.</p>
        </div>
        <p-button class="button secondary-button" type="button" @click="setPage(PAGES.medicalResults, ROUTES.medicalResults)" unstyled>
          Consultar resultados
        </p-button>
      </article>
      <article class="card portal-action-card">
        <div>
          <h2>Vacunas</h2>
          <p class="empty">Consulta las vacunas que tienes suministradas.</p>
        </div>
        <p-button class="button secondary-button" type="button" @click="setPage(PAGES.vaccines, ROUTES.vaccines)" unstyled>
          Consultar vacunas
        </p-button>
      </article>
      <article class="card portal-action-card">
        <div>
          <h2>Mensajería</h2>
          <p class="empty">Comunícate con tus profesionales sanitarios.</p>
        </div>
        <p-button class="button secondary-button" type="button" @click="setPage(PAGES.messages, ROUTES.messages)" unstyled>
          Mensajes
          <span class="button-count" v-if="unreadConversations">{{ unreadConversations }}</span>
        </p-button>
      </article>
    </div>
    <div class="professional-actions-column" v-if="userIsProfessional">
      <article class="card portal-action-card professional-action-card">
        <div>
          <h2>Pacientes</h2>
          <p class="empty">Busca un paciente y consulta su información clínica.</p>
        </div>
        <p-button class="button secondary-button" type="button" @click="setPage(PAGES.patients, ROUTES.patients)" unstyled>
          Buscar pacientes
        </p-button>
      </article>
      <article class="card portal-action-card professional-action-card">
        <div>
          <h2>Citas</h2>
          <p class="empty">Consulta y gestiona las citas con tus pacientes.</p>
        </div>
        <p-button class="button secondary-button" type="button" @click="setPage(PAGES.appointments, ROUTES.appointments)" unstyled>
          Gestionar citas
        </p-button>
      </article>
      <article class="card portal-action-card professional-action-card">
        <div>
          <h2>Resultados médicos</h2>
          <p class="empty">Registra o consulta pruebas e informes de un paciente.</p>
        </div>
        <p-button class="button secondary-button" type="button" @click="setPage(PAGES.medicalResults, ROUTES.medicalResults)" unstyled>
          Gestionar resultados
        </p-button>
      </article>
      <article class="card portal-action-card professional-action-card">
        <div>
          <h2>Recetas</h2>
          <p class="empty">Emite o consulta recetas para un paciente concreto.</p>
        </div>
        <p-button class="button secondary-button" type="button" @click="setPage(PAGES.prescriptions, ROUTES.prescriptions)" unstyled>
          Crear receta
        </p-button>
      </article>
      <article class="card portal-action-card professional-action-card">
        <div>
          <h2>Vacunas</h2>
          <p class="empty">Registra o consulta vacunas para un paciente concreto.</p>
        </div>
        <p-button class="button secondary-button" type="button" @click="setPage(PAGES.vaccines, ROUTES.vaccines)" unstyled>
          Registrar vacunas
        </p-button>
      </article>
      <article class="card portal-action-card professional-action-card">
        <div>
          <h2>Mensajería</h2>
          <p class="empty">Responde consultas y realiza seguimiento de pacientes por chat.</p>
        </div>
        <p-button class="button secondary-button" type="button" @click="setPage(PAGES.messages, ROUTES.messages)" unstyled>
          Mensajes
          <span class="button-count" v-if="unreadConversations">{{ unreadConversations }}</span>
        </p-button>
      </article>
    </div>
    <div class="professional-side-column" v-if="userIsProfessional">
      <AppointmentCalendar card-class="professional-calendar-card" list-key="dashboardProfessionalCalendarAppointments" person-label="Paciente" person-name-field="patientName" />
      <article class="card professional-upcoming-card">
        <div class="card-heading">
          <h2>Próximas citas</h2>
          <p-button class="button secondary-button small-button" type="button" @click="setPage(PAGES.appointments, ROUTES.appointments)" unstyled>
            Ver todas
          </p-button>
        </div>
        <ul class="list" v-if="upcomingAppointments.length">
          <li v-for="item in visibleProfessionalAppointments" :key="item.id">
            <div class="line">
              <strong>{{ item.reason }}</strong>
              <span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
            </div>
            <div class="meta">Fecha: {{ formatDate(item.scheduledAt) }} | Hora: {{ formatTime(item.scheduledAt) }}</div>
            <div class="meta" v-if="item.notes">{{ item.notes }}</div>
            <div class="meta">Paciente: {{ item.patientName }}</div>
            <div class="list-actions">
              <p-button class="button secondary-button small-button" type="button" @click="openPatientHistory(item.patientId)" unstyled>
                Ver paciente
              </p-button>
            </div>
          </li>
        </ul>
        <MoreResultsButton v-if="upcomingAppointments.length" list-key="dashboardProfessionalUpcomingAppointments" :records="upcomingAppointments" :page-size="FUTURE_APPOINTMENT_PAGE_SIZE" />
        <p class="empty" v-if="!upcomingAppointments.length">No hay próximas citas programadas.</p>
      </article>
    </div>
    <article class="card professional-quick-notes-card" v-if="userIsProfessional">
      <div class="card-heading">
        <h2>Notas rápidas</h2>
      </div>
      <div class="quick-notes-layout">
        <form class="form quick-notes-form" @submit.prevent="submitQuickNote">
          <label>
            <span>Nueva nota</span>
            <textarea v-model="state.quickNoteForm.content" rows="5" :maxlength="QUICK_NOTE_CHARACTER_LIMIT" placeholder="Ej. Revisar resultados de analítica"></textarea>
          </label>
          <div class="quick-note-submit-area">
            <div class="quick-note-character-count">{{ quickNoteCharacterCount() }}/{{ QUICK_NOTE_CHARACTER_LIMIT }}</div>
            <p-button class="button" type="submit" :disabled="!state.quickNoteForm.content.trim()" unstyled>
              Guardar nota
            </p-button>
          </div>
        </form>
        <div class="quick-notes-panel">
          <ul class="list quick-notes-list" v-if="quickNotes.length">
            <li v-for="note in quickNotes" :key="note.id" :class="{ 'quick-note-done': note.done }">
              <div class="line">
                <strong class="quick-note-date">{{ formatShortDateTime(note.createdAt) }}</strong>
                <div class="quick-note-actions">
                  <p-button class="button secondary-button small-button quick-note-done-button" type="button" @click="toggleQuickNoteAsDone(note.id)" unstyled>
                    {{ note.done ? "Reabrir" : "Marcar hecha" }}
                  </p-button>
                  <p-button class="button secondary-button danger-button small-button" type="button" @click="removeQuickNote(note.id)" unstyled>
                    Borrar
                  </p-button>
                </div>
              </div>
              <div class="meta quick-note-content">{{ note.content }}</div>
            </li>
          </ul>
          <p class="empty quick-notes-empty" v-else>No hay notas rápidas.</p>
          <div class="quick-notes-pagination" v-if="hasNewerQuickNotes() || hasOlderQuickNotes()">
            <p-button class="button secondary-button small-button" type="button" @click="showNewerQuickNotes" :disabled="!hasNewerQuickNotes()" unstyled>
              Mostrar recientes
            </p-button>
            <p-button class="button secondary-button small-button" type="button" @click="showOlderQuickNotes" :disabled="!hasOlderQuickNotes()" unstyled>
              Mostrar anteriores
            </p-button>
          </div>
        </div>
      </div>
    </article>
    <div class="patient-side-column" v-if="userIsPatient">
      <AppointmentCalendar card-class="patient-calendar-card" list-key="dashboardPatientCalendarAppointments" person-label="Profesional" person-name-field="professionalName" />
      <article class="card patient-upcoming-card">
        <div class="card-heading">
          <h2>Próximas citas</h2>
          <p-button class="button secondary-button small-button" type="button" @click="setPage(PAGES.appointments, ROUTES.appointments)" unstyled>
            Ver todas
          </p-button>
        </div>
        <ul class="list" v-if="upcomingAppointments.length">
          <li v-for="item in visiblePatientAppointments" :key="item.id">
            <div class="line">
              <strong>{{ item.reason }}</strong>
              <span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
            </div>
            <div class="meta">Fecha: {{ formatDate(item.scheduledAt) }} | Hora: {{ formatTime(item.scheduledAt) }}</div>
            <div class="meta" v-if="item.notes">{{ item.notes }}</div>
            <div class="meta">Profesional: {{ item.professionalName }}</div>
          </li>
        </ul>
        <MoreResultsButton v-if="upcomingAppointments.length" list-key="dashboardPatientUpcomingAppointments" :records="upcomingAppointments" :page-size="FUTURE_APPOINTMENT_PAGE_SIZE" />
        <p class="empty" v-if="!upcomingAppointments.length">No hay próximas citas programadas.</p>
      </article>
    </div>
    <article class="card card-wide patient-alerts-card" v-if="userIsPatient">
      <div class="card-heading">
        <h2>Mis avisos</h2>
        <div class="patient-detail-actions">
          <p-button class="button secondary-button small-button" type="button" @click="setPage(PAGES.alerts, ROUTES.alerts)" unstyled>
            Ver todos
          </p-button>
          <div class="info-tooltip">
            <p-button class="info-button" type="button" aria-label="Información sobre Mis avisos" unstyled>i</p-button>
            <div class="tooltip-content" role="tooltip">
              En esta tarjeta se mostrarán mensajes no leídos, recetas que caducan en los próximos 10 días, citas programadas, futuras citas canceladas y vacunas, pruebas e informes de los últimos 10 días.
            </div>
          </div>
        </div>
      </div>
      <ul class="list" v-if="alerts.length">
        <li v-for="item in alerts" :key="item.type + item.date + item.title">
          <div class="line">
            <strong>{{ item.title }}</strong>
            <span class="status" :class="alertClass(item)">{{ item.type }}</span>
          </div>
          <div class="meta">{{ formatDate(item.date) }} <span v-if="item.type !== 'RECETA' && formatTime(item.date)">| Hora: {{ formatTime(item.date) }}</span></div>
          <div class="meta">{{ item.description }}</div>
          <div class="meta" v-if="item.professionalName">Doctor: {{ item.professionalName }}</div>
        </li>
      </ul>
      <p class="empty" v-else>No hay avisos importantes.</p>
    </article>
  </section>
</template>
