<script>
import { usePortal } from "../composables/use-portal.js";

export default {
	setup() {
		return usePortal();
	}
};
</script>

<template>
<PageBackButton v-if="!state.loading && !state.error && state.currentPage === PAGES.appointments" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />

	<section class="grid appointment-page-grid" v-if="!state.loading && !state.error && state.currentPage === PAGES.appointments">
		<article class="card" v-if="isPatient()">
			<h2>Solicitar cita</h2>
			<p class="empty">Selecciona el doctor, la fecha y el motivo de la consulta.</p>
			<form class="form" @submit.prevent="submitAppointment">
				<label class="appointment-professional-field">
					<span>Doctor</span>
					<select v-model="state.appointmentForm.professionalId" @change="loadAppointmentAvailableSlots" required>
						<option value="">Seleccione a un profesional</option>
						<option v-for="item in state.professionals" :key="item.id" :value="String(item.id)">
							{{ formatProfessionalSummary(item) }}
						</option>
					</select>
				</label>
				<label class="appointment-date-field">
					<span>Fecha</span>
					<input v-model="state.appointmentForm.date" type="date" @change="loadAppointmentAvailableSlots" required>
				</label>
				<label class="appointment-time-field">
					<span>Hora</span>
					<select v-model="state.appointmentForm.time" :disabled="!state.appointmentForm.professionalId || !state.appointmentForm.date || !state.appointmentAvailableSlots.length" required>
						<option value="">{{ state.appointmentForm.professionalId && state.appointmentForm.date ? 'Seleccione una hora' : 'Seleccione doctor y fecha' }}</option>
						<option v-for="slot in state.appointmentAvailableSlots" :key="slot" :value="slot">
							{{ slot }}
						</option>
					</select>
				</label>
				<FeedbackMessage error v-if="state.appointmentSlotError">{{ state.appointmentSlotError }}</FeedbackMessage>
				<EmptyState v-if="state.appointmentForm.professionalId && state.appointmentForm.date && !state.appointmentAvailableSlots.length && !state.appointmentSlotError">
					No hay horas disponibles para la fecha seleccionada.
				</EmptyState>
				<label class="appointment-reason-field">
					<span>Motivo</span>
					<p-input-text class="prime-portal-input" v-model="state.appointmentForm.reason" maxlength="255" required></p-input-text>
				</label>
				<label>
					<span>Notas</span>
					<textarea v-model="state.appointmentForm.notes" rows="3" maxlength="2000"></textarea>
				</label>
				<FeedbackMessage v-if="state.actionTarget === 'appointment' && state.actionSuccess">{{ state.actionSuccess }}</FeedbackMessage>
				<FeedbackMessage error v-if="state.actionTarget === 'appointment' && state.actionError">{{ state.actionError }}</FeedbackMessage>
				<p-button class="button" :label="state.submitting ? 'Enviando...' : 'Solicitar cita'" unstyled type="submit" :disabled="state.submitting || !state.appointmentForm.professionalId || !state.appointmentForm.date || !state.appointmentForm.time"></p-button>
			</form>
		</article>

		<AppointmentCalendar
			v-if="isPatient()"
			card-class="appointment-calendar-card"
			list-key="appointmentCalendarAppointments"
			person-label="Profesional"
			person-name-field="professionalName"
		/>

		<article class="card appointment-filter-card" v-if="isProfessional()">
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

		<article class="card" :class="{ 'card-wide': isProfessional() || isPatient() }">
			<div class="card-heading">
				<h2>{{ isPatient() ? 'Mis citas' : 'Todas las citas' }}</h2>
			</div>
			<FeedbackMessage v-if="state.actionTarget === 'appointmentCancel' && state.actionSuccess">{{ state.actionSuccess }}</FeedbackMessage>
			<FeedbackMessage error v-if="state.actionTarget === 'appointmentCancel' && state.actionError">{{ state.actionError }}</FeedbackMessage>
			<ul class="list" v-if="(isPatient() ? orderedPatientAppointments() : filteredProfessionalAppointments()).length">
				<li v-for="item in visibleItems('appointments', isPatient() ? orderedPatientAppointments() : filteredProfessionalAppointments())" :key="item.id">
					<div class="line">
						<strong>{{ item.reason }}</strong>
						<span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
					</div>
					<div class="meta">Fecha: {{ formatDate(item.scheduledAt) }} | Hora: {{ formatTime(item.scheduledAt) }}</div>
					<div class="meta" v-if="isPatient()">Profesional: {{ item.professionalName }}</div>
					<div class="meta" v-if="isProfessional()">Paciente: {{ item.patientName }}</div>
					<div class="meta" v-if="item.notes">{{ item.notes }}</div>
					<div class="list-actions" v-if="isProfessional() || item.status === 'SCHEDULED'">
						<p-button v-if="isProfessional()" class="button secondary-button small-button" type="button" @click="openPatientHistory(item.patientId)" unstyled>
							Ver paciente
						</p-button>
						<p-button v-if="item.status === 'SCHEDULED'" class="button secondary-button danger-button small-button" :label="state.cancelingAppointmentId === item.id ? 'Anulando...' : 'Anular cita'" unstyled type="button" @click="cancelAppointment(item)" :disabled="state.cancelingAppointmentId === item.id"></p-button>
					</div>
				</li>
			</ul>
			<MoreResultsButton list-key="appointments" :records="isPatient() ? orderedPatientAppointments() : filteredProfessionalAppointments()" />
			<EmptyState v-if="!(isPatient() ? orderedPatientAppointments() : filteredProfessionalAppointments()).length">No hay citas registradas.</EmptyState>
		</article>
	</section>
</template>
