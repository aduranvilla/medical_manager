<template>
	<article class="card" :class="cardClass">
		<div class="calendar-heading">
			<p-button class="calendar-nav-button" type="button" @click="changeCalendarMonth(-1)" aria-label="Mes anterior" unstyled>&lt;</p-button>
			<h2>{{ calendarMonthLabel() }}</h2>
			<p-button class="calendar-nav-button" type="button" @click="changeCalendarMonth(1)" aria-label="Mes siguiente" unstyled>&gt;</p-button>
		</div>
		<div class="calendar-weekdays">
			<span>Lun</span>
			<span>Mar</span>
			<span>Mie</span>
			<span>Jue</span>
			<span>Vie</span>
			<span>Sab</span>
			<span>Dom</span>
		</div>
		<div class="calendar-grid">
			<p-button class="calendar-day" v-for="day in professionalCalendarDays()" :key="day.key" type="button" :class="{ 'outside-month': !day.currentMonth, today: day.today, 'has-appointments': day.appointmentCount > 0, selected: day.key === state.selectedCalendarDate }" :disabled="day.appointmentCount === 0" @click="selectCalendarDay(day)" unstyled>
				<span>{{ day.day }}</span>
				<strong v-if="day.appointmentCount">{{ day.appointmentCount }}</strong>
			</p-button>
		</div>
		<div class="calendar-appointments" v-if="isProfessional() && selectedCalendarAppointmentCount()">
			<h3>{{ selectedCalendarDateLabel() }}</h3>
			<div class="line">
				<strong>{{ selectedCalendarAppointmentCount() }} {{ selectedCalendarAppointmentCount() === 1 ? 'cita programada' : 'citas programadas' }}</strong>
				<p-button class="button secondary-button small-button" type="button" @click="openAppointmentsForDate(state.selectedCalendarDate)" unstyled>
					Ver citas
				</p-button>
			</div>
		</div>
		<div class="calendar-appointments" v-if="isPatient() && selectedCalendarAppointments().length">
			<h3>{{ selectedCalendarDateLabel() }}</h3>
			<ul class="list">
				<li v-for="item in visibleItems(listKey, selectedCalendarAppointments())" :key="item.id">
					<div class="line">
						<strong>{{ item.reason }}</strong>
						<span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
					</div>
					<div class="meta">Hora: {{ formatTime(item.scheduledAt) }}</div>
					<div class="meta">{{ personLabel }}: {{ item[personNameField] }}</div>
					<div class="meta" v-if="item.notes">{{ item.notes }}</div>
				</li>
			</ul>
			<MoreResultsButton :list-key="listKey" :records="selectedCalendarAppointments()" />
		</div>
	</article>
</template>

<script setup>
import { usePortal } from "../composables/use-portal.js";

defineProps({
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
	calendarMonthLabel,
	professionalCalendarDays,
	changeCalendarMonth,
	selectCalendarDay,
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
</script>
