export const appointmentsTemplate = `
			<div class="page-actions" v-if="!state.loading && !state.error && state.currentPage === PAGES.appointments">
				<p-button class="button secondary-button" label="Volver al portal" unstyled type="button" @click="setPage(PAGES.dashboard, ROUTES.dashboard)"></p-button>
			</div>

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
						<div class="form-feedback error" v-if="state.appointmentSlotError">{{ state.appointmentSlotError }}</div>
						<p class="empty" v-if="state.appointmentForm.professionalId && state.appointmentForm.date && !state.appointmentAvailableSlots.length && !state.appointmentSlotError">
							No hay horas disponibles para la fecha seleccionada.
						</p>
						<label class="appointment-reason-field">
							<span>Motivo</span>
							<p-input-text class="prime-portal-input" v-model="state.appointmentForm.reason" maxlength="255" required></p-input-text>
						</label>
						<label>
							<span>Notas</span>
							<textarea v-model="state.appointmentForm.notes" rows="3" maxlength="2000"></textarea>
						</label>
						<div class="form-feedback" v-if="state.actionTarget === 'appointment' && state.actionSuccess">{{ state.actionSuccess }}</div>
						<div class="form-feedback error" v-if="state.actionTarget === 'appointment' && state.actionError">{{ state.actionError }}</div>
						<p-button class="button" :label="state.submitting ? 'Enviando...' : 'Solicitar cita'" unstyled type="submit" :disabled="state.submitting || !state.appointmentForm.professionalId || !state.appointmentForm.date || !state.appointmentForm.time"></p-button>
					</form>
				</article>

				<article class="card appointment-calendar-card" v-if="isPatient()">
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
					<div class="calendar-appointments" v-if="selectedCalendarAppointments().length">
						<h3>{{ selectedCalendarDateLabel() }}</h3>
						<ul class="list">
							<li v-for="item in visibleItems('appointmentCalendarAppointments', selectedCalendarAppointments())" :key="item.id">
								<div class="line">
									<strong>{{ formatTime(item.scheduledAt) }} - {{ item.reason }}</strong>
									<span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
								</div>
								<div class="meta">Profesional: {{ item.professionalName }}</div>
								<div class="meta" v-if="item.notes">{{ item.notes }}</div>
							</li>
						</ul>
						<div class="more-results-action" v-if="hasMoreItems('appointmentCalendarAppointments', selectedCalendarAppointments())">
							<p-button class="button secondary-button small-button" label="Más resultados" unstyled type="button" @click="showMoreItems('appointmentCalendarAppointments')"></p-button>
						</div>
					</div>
				</article>

				<article class="card" :class="{ 'card-wide': isProfessional() || isPatient() }">
					<h2>{{ isPatient() ? 'Mis citas' : 'Citas' }}</h2>
					<div class="form-feedback" v-if="state.actionTarget === 'appointmentCancel' && state.actionSuccess">{{ state.actionSuccess }}</div>
					<div class="form-feedback error" v-if="state.actionTarget === 'appointmentCancel' && state.actionError">{{ state.actionError }}</div>
					<ul class="list" v-if="state.appointments.length">
						<li v-for="item in visibleItems('appointments', isPatient() ? orderedPatientAppointments() : state.appointments)" :key="item.id">
							<div class="line">
								<strong>{{ item.reason }}</strong>
								<span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
							</div>
							<div class="meta">Fecha: {{ formatDate(item.scheduledAt) }} | Hora: {{ formatTime(item.scheduledAt) }}</div>
							<div class="meta" v-if="isPatient()">Profesional: {{ item.professionalName }}</div>
							<div class="meta" v-if="isProfessional()">Paciente: {{ item.patientName }}</div>
							<div class="meta" v-if="item.notes">{{ item.notes }}</div>
							<div class="list-actions" v-if="item.status === 'SCHEDULED'">
								<p-button class="button secondary-button danger-button small-button" :label="state.cancelingAppointmentId === item.id ? 'Anulando...' : 'Anular cita'" unstyled type="button" @click="cancelAppointment(item)" :disabled="state.cancelingAppointmentId === item.id"></p-button>
							</div>
						</li>
					</ul>
					<div class="more-results-action" v-if="hasMoreItems('appointments', isPatient() ? orderedPatientAppointments() : state.appointments)">
						<p-button class="button secondary-button small-button" label="Más resultados" unstyled type="button" @click="showMoreItems('appointments')"></p-button>
					</div>
					<p class="empty" v-if="!(isPatient() ? orderedPatientAppointments() : state.appointments).length">No hay citas registradas.</p>
				</article>
			</section>
`;
