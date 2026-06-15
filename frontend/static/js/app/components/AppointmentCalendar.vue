<script setup>
import { computed, ref } from "vue";
import FullCalendar from "@fullcalendar/vue3";
import dayGridPlugin from "@fullcalendar/daygrid";
import interactionPlugin from "@fullcalendar/interaction";
import esLocale from "@fullcalendar/core/locales/es";
import { usePortal } from "../composables/use-portal.js";

const props = defineProps({
  cardClass: {
    type: String,
    default: ""
  },
  listKey: {
    type: String,
    required: true
  },
  personLabel: {
    type: String,
    required: true
  },
  personNameField: {
    type: String,
    required: true
  }
});

const {
  state,
  selectCalendarDate,
  selectedCalendarAppointments,
  selectedCalendarAppointmentCount,
  selectedCalendarDateLabel,
  openAppointmentsForDate,
  visibleItems,
  formatTime,
  formatAppointmentStatus,
  normalizeStatus,
  isPatient,
  isProfessional
} = usePortal();

const currentCalendarDate = ref(new Date());

const selectedAppointments = computed(function () {
  return selectedCalendarAppointments();
});

const visibleSelectedAppointments = computed(function () {
  return visibleItems(props.listKey, selectedAppointments.value);
});

const selectedAppointmentCount = computed(function () {
  return selectedCalendarAppointmentCount();
});

const selectedDateLabel = computed(function () {
  return selectedCalendarDateLabel();
});

const showProfessionalAppointments = computed(function () {
  return isProfessional() && selectedAppointmentCount.value > 0;
});

const showPatientAppointments = computed(function () {
  return isPatient() && selectedAppointments.value.length > 0;
});

const selectedAppointmentSummary = computed(function () {
  if (selectedAppointmentCount.value === 1) {
    return "1 cita programada";
  }
  return selectedAppointmentCount.value + " citas programadas";
});

function calendarDateKey(date) {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

function formatCalendarTitle(date) {
	const month = date.toLocaleDateString("es-ES", { month: "long" });
	const capitalizedMonth = month.charAt(0).toUpperCase() + month.slice(1);
	return `${capitalizedMonth} ${date.getFullYear()}`;
}

const calendarTitle = computed(function () {
  return formatCalendarTitle(currentCalendarDate.value);
});

const calendarEvents = computed(function () {
  const events = [];
  for (const appointment of state.appointments) {
    if (appointment.status !== "SCHEDULED") {
      continue;
    }
    events.push({
      id: String(appointment.id),
      title: appointment.reason,
      start: appointment.scheduledAt,
      allDay: false
    });
  }
  return events;
});

const calendarOptions = computed(function () {
  return {
    plugins: [dayGridPlugin, interactionPlugin],
    initialView: "dayGridMonth",
    locale: esLocale,
    firstDay: 1,
    height: "auto",
    fixedWeekCount: false,
    showNonCurrentDates: true,
    dayMaxEvents: 2,
    eventTimeFormat: {
      hour: "2-digit",
      minute: "2-digit",
      hour12: false
    },
    titleFormat: {
      year: "numeric",
      month: "long"
    },
    headerToolbar: {
      left: "prev",
      center: "",
      right: "next"
    },
    events: calendarEvents.value,
    datesSet(info) {
      currentCalendarDate.value = info.view.currentStart;
    },
    dayCellDidMount(info) {
      info.el.addEventListener("click", function () {
        selectCalendarDate(calendarDateKey(info.date));
      });
    },
    eventClick(info) {
      info.jsEvent.stopPropagation();
      selectCalendarDate(info.event.startStr.split("T")[0]);
    }
  };
});
</script>

<template>
  <article class="card" :class="props.cardClass">
    <div class="calendar-heading">
      <h2>{{ calendarTitle }}</h2>
    </div>
    <div>
      <FullCalendar class="appointment-full-calendar" :options="calendarOptions" />
    </div>
    <div class="calendar-appointments" v-if="showProfessionalAppointments">
      <h3>{{ selectedDateLabel }}</h3>
      <div class="line">
        <strong>{{ selectedAppointmentSummary }}</strong>
        <p-button class="button secondary-button small-button" type="button" @click="openAppointmentsForDate(state.selectedCalendarDate)" unstyled>
          Ver citas
        </p-button>
      </div>
    </div>
    <div class="calendar-appointments" v-if="showPatientAppointments">
      <h3>{{ selectedDateLabel }}</h3>
      <ul class="list">
        <li v-for="item in visibleSelectedAppointments" :key="item.id">
          <div class="line">
            <strong>{{ item.reason }}</strong>
            <span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
          </div>
          <div class="meta">Hora: {{ formatTime(item.scheduledAt) }}</div>
          <div class="meta" v-if="item.notes">{{ item.notes }}</div>
          <div class="meta">{{ props.personLabel }}: {{ item[props.personNameField] }}</div>
        </li>
      </ul>
      <MoreResultsButton :list-key="props.listKey" :records="selectedAppointments" />
    </div>
  </article>
</template>
