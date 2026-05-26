export const dashboardTemplate = `
			<section class="grid" :class="{ 'professional-dashboard-grid': isProfessional(), 'patient-dashboard-grid': isPatient() }" v-if="!state.loading && !state.error && state.currentPage === PAGES.dashboard">
				<div class="patient-actions-column" v-if="isPatient()">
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
							Ver recetas
						</p-button>
					</article>

					<article class="card portal-action-card">
						<div>
							<h2>Pruebas médicas</h2>
							<p class="empty">Consulta todas las pruebas médicas realizadas.</p>
						</div>
						<p-button class="button secondary-button" type="button" @click="setPage(PAGES.medicalTests, ROUTES.medicalTests)" unstyled>
							Consultar pruebas médicas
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
							Ver mensajes
						</p-button>
					</article>

				</div>

				<div class="professional-actions-column" v-if="isProfessional()">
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
							<h2>Recetas</h2>
							<p class="empty">Emite o consulta recetas para un paciente concreto.</p>
						</div>
						<p-button class="button secondary-button" type="button" @click="setPage(PAGES.prescriptions, ROUTES.prescriptions)" unstyled>
							Crear receta
						</p-button>
					</article>

					<article class="card portal-action-card professional-action-card">
						<div>
							<h2>Informes Médicos</h2>
							<p class="empty">Añade diagnóstico, resumen y plan de tratamiento para un paciente.</p>
						</div>
						<p-button class="button secondary-button" type="button" @click="setPage(PAGES.medicalReports, ROUTES.medicalReports)" unstyled>
							Crear informe médico
						</p-button>
					</article>

					<article class="card portal-action-card professional-action-card">
						<div>
							<h2>Pruebas médicas</h2>
							<p class="empty">Registra o consulta pruebas médicas realizadas a un paciente.</p>
						</div>
						<p-button class="button secondary-button" type="button" @click="setPage(PAGES.medicalTests, ROUTES.medicalTests)" unstyled>
							Consultar pruebas médicas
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
							Ver mensajes
						</p-button>
					</article>
				</div>

				<div class="professional-side-column" v-if="isProfessional()">
					<article class="card professional-calendar-card">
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
								<li v-for="item in visibleItems('dashboardProfessionalCalendarAppointments', selectedCalendarAppointments())" :key="item.id">
									<div class="line">
										<strong>{{ formatTime(item.scheduledAt) }} - {{ item.reason }}</strong>
										<span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
									</div>
									<div class="meta">Paciente: {{ item.patientName }}</div>
									<div class="meta" v-if="item.notes">{{ item.notes }}</div>
								</li>
							</ul>
							<div class="more-results-action" v-if="hasMoreItems('dashboardProfessionalCalendarAppointments', selectedCalendarAppointments())">
								<p-button class="button secondary-button small-button" label="Más resultados" unstyled type="button" @click="showMoreItems('dashboardProfessionalCalendarAppointments')"></p-button>
							</div>
						</div>
					</article>

					<article class="card professional-upcoming-card">
						<h2>Próximas citas</h2>
						<ul class="list" v-if="upcomingProfessionalAppointments().length">
							<li v-for="item in upcomingProfessionalAppointments()" :key="item.id">
								<div class="line">
									<strong>{{ item.reason }}</strong>
									<span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
								</div>
								<div class="meta">Fecha: {{ formatDate(item.scheduledAt) }} | Hora: {{ formatTime(item.scheduledAt) }}</div>
								<div class="meta">Paciente: {{ item.patientName }}</div>
								<div class="meta" v-if="item.notes">{{ item.notes }}</div>
							</li>
						</ul>
						<p class="empty" v-else>No hay próximas citas programadas.</p>
					</article>
				</div>

				<article class="card card-wide patient-alerts-card" v-if="isProfessional()">
					<div class="card-heading">
						<h2>Mis avisos</h2>
						<div class="patient-detail-actions">
							<p-button class="button secondary-button small-button" type="button" @click="setPage(PAGES.alerts, ROUTES.alerts)" unstyled>
								Ver todos
							</p-button>
							<div class="info-tooltip">
								<p-button class="info-button" type="button" aria-label="Información sobre Mis avisos" unstyled>i</p-button>
								<div class="tooltip-content" role="tooltip">
									En esta tarjeta se mostrarán pacientes con cita de hoy, futuras citas canceladas, recetas que caducan en los próximos 10 días, e informes, pruebas y vacunas de los últimos 7 días.
								</div>
							</div>
						</div>
					</div>
					<ul class="list" v-if="dashboardAlerts().length">
						<li v-for="item in dashboardAlerts()" :key="item.type + item.date + item.title">
							<div class="line">
								<strong>{{ item.title }}</strong>
								<span class="status" :class="item.severity.toLowerCase()">{{ item.type }}</span>
							</div>
							<div class="meta">{{ formatDate(item.date) }} <span v-if="item.type !== 'RECETA' && formatTime(item.date)">| Hora: {{ formatTime(item.date) }}</span></div>
							<div class="meta">{{ item.description }}</div>
							<div class="meta" v-if="item.patientName">Paciente: {{ item.patientName }}</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay avisos importantes.</p>
				</article>

				<div class="patient-side-column" v-if="isPatient()">
					<article class="card patient-calendar-card">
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
								<li v-for="item in visibleItems('dashboardPatientCalendarAppointments', selectedCalendarAppointments())" :key="item.id">
									<div class="line">
										<strong>{{ formatTime(item.scheduledAt) }} - {{ item.reason }}</strong>
										<span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
									</div>
									<div class="meta">Profesional: {{ item.professionalName }}</div>
									<div class="meta" v-if="item.notes">{{ item.notes }}</div>
								</li>
							</ul>
							<div class="more-results-action" v-if="hasMoreItems('dashboardPatientCalendarAppointments', selectedCalendarAppointments())">
								<p-button class="button secondary-button small-button" label="Más resultados" unstyled type="button" @click="showMoreItems('dashboardPatientCalendarAppointments')"></p-button>
							</div>
						</div>
					</article>

					<article class="card patient-upcoming-card">
						<h2>Próximas citas</h2>
						<ul class="list" v-if="upcomingProfessionalAppointments().length">
							<li v-for="item in upcomingProfessionalAppointments()" :key="item.id">
								<div class="line">
									<strong>{{ item.reason }}</strong>
									<span class="status" :class="normalizeStatus(item.status)">{{ formatAppointmentStatus(item.status) }}</span>
								</div>
								<div class="meta">Fecha: {{ formatDate(item.scheduledAt) }} | Hora: {{ formatTime(item.scheduledAt) }}</div>
								<div class="meta">Profesional: {{ item.professionalName }}</div>
								<div class="meta" v-if="item.notes">{{ item.notes }}</div>
							</li>
						</ul>
						<p class="empty" v-else>No hay próximas citas programadas.</p>
					</article>
				</div>

				<article class="card card-wide patient-alerts-card" v-if="isPatient()">
					<div class="card-heading">
						<h2>Mis avisos</h2>
						<div class="patient-detail-actions">
							<p-button class="button secondary-button small-button" type="button" @click="setPage(PAGES.alerts, ROUTES.alerts)" unstyled>
								Ver todos
							</p-button>
							<div class="info-tooltip">
								<p-button class="info-button" type="button" aria-label="Información sobre Mis avisos" unstyled>i</p-button>
								<div class="tooltip-content" role="tooltip">
									En esta tarjeta se mostrarán recetas que caducan en los próximos 10 días, citas programadas, futuras citas canceladas y vacunas, pruebas e informes de los últimos 10 días.
								</div>
							</div>
						</div>
					</div>
					<ul class="list" v-if="dashboardAlerts().length">
						<li v-for="item in dashboardAlerts()" :key="item.type + item.date + item.title">
							<div class="line">
								<strong>{{ item.title }}</strong>
								<span class="status" :class="item.severity.toLowerCase()">{{ item.type }}</span>
							</div>
							<div class="meta">{{ formatDate(item.date) }} <span v-if="item.type !== 'RECETA' && formatTime(item.date)">| Hora: {{ formatTime(item.date) }}</span></div>
							<div class="meta">{{ item.description }}</div>
							<div class="meta" v-if="item.professionalName">Doctor: {{ item.professionalName }}</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay avisos importantes.</p>
				</article>

			</section>
`;
