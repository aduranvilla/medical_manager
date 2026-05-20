export const appointmentsTemplate = `
			<div class="page-actions" v-if="!state.loading && !state.error && state.currentPage === PAGES.appointments">
				<button class="button secondary-button" type="button" @click="setPage(PAGES.dashboard, ROUTES.dashboard)">
					Volver al portal
				</button>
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
							<input v-model="state.appointmentForm.reason" type="text" maxlength="255" required>
						</label>
						<label>
							<span>Notas</span>
							<textarea v-model="state.appointmentForm.notes" rows="3" maxlength="2000"></textarea>
						</label>
						<div class="form-feedback" v-if="state.actionTarget === 'appointment' && state.actionSuccess">{{ state.actionSuccess }}</div>
						<div class="form-feedback error" v-if="state.actionTarget === 'appointment' && state.actionError">{{ state.actionError }}</div>
						<button class="button" type="submit" :disabled="state.submitting || !state.appointmentForm.professionalId || !state.appointmentForm.date || !state.appointmentForm.time">
							{{ state.submitting ? 'Enviando...' : 'Solicitar cita' }}
						</button>
					</form>
				</article>

				<article class="card appointment-calendar-card" v-if="isPatient()">
					<div class="calendar-heading">
						<button class="calendar-nav-button" type="button" @click="changeCalendarMonth(-1)" aria-label="Mes anterior">&lt;</button>
						<h2>{{ calendarMonthLabel() }}</h2>
						<button class="calendar-nav-button" type="button" @click="changeCalendarMonth(1)" aria-label="Mes siguiente">&gt;</button>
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
						<button class="calendar-day" v-for="day in professionalCalendarDays()" :key="day.key" type="button" :class="{ 'outside-month': !day.currentMonth, today: day.today, 'has-appointments': day.appointmentCount > 0, selected: day.key === state.selectedCalendarDate }" :disabled="day.appointmentCount === 0" @click="selectCalendarDay(day)">
							<span>{{ day.day }}</span>
							<strong v-if="day.appointmentCount">{{ day.appointmentCount }}</strong>
						</button>
					</div>
					<div class="calendar-appointments" v-if="selectedCalendarAppointments().length">
						<h3>{{ selectedCalendarDateLabel() }}</h3>
						<ul class="list">
							<li v-for="item in selectedCalendarAppointments()" :key="item.id">
								<div class="line">
									<strong>{{ formatTime(item.scheduledAt) }} - {{ item.reason }}</strong>
									<span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
								</div>
								<div class="meta">Profesional: {{ item.professionalName }}</div>
								<div class="meta" v-if="item.notes">{{ item.notes }}</div>
							</li>
						</ul>
					</div>
				</article>

				<article class="card" :class="{ 'card-wide': isProfessional() || isPatient() }">
					<h2>{{ isPatient() ? 'Mis citas' : 'Citas' }}</h2>
					<div class="form-feedback" v-if="state.actionTarget === 'appointmentCancel' && state.actionSuccess">{{ state.actionSuccess }}</div>
					<div class="form-feedback error" v-if="state.actionTarget === 'appointmentCancel' && state.actionError">{{ state.actionError }}</div>
					<ul class="list" v-if="state.appointments.length">
						<li v-for="item in (isPatient() ? orderedPatientAppointments() : state.appointments)" :key="item.id">
							<div class="line">
								<strong>{{ item.reason }}</strong>
								<span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
							</div>
							<div class="meta">Fecha: {{ formatDate(item.scheduledAt) }} | Hora: {{ formatTime(item.scheduledAt) }}</div>
							<div class="meta" v-if="isPatient()">Profesional: {{ item.professionalName }}</div>
							<div class="meta" v-if="isProfessional()">Paciente: {{ item.patientName }}</div>
							<div class="meta" v-if="item.notes">{{ item.notes }}</div>
							<div class="list-actions" v-if="item.status === 'SCHEDULED'">
								<button class="button secondary-button danger-button small-button" type="button" @click="cancelAppointment(item)" :disabled="state.cancelingAppointmentId === item.id">
									{{ state.cancelingAppointmentId === item.id ? 'Anulando...' : 'Anular cita' }}
								</button>
							</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay citas registradas.</p>
				</article>
			</section>
`;
