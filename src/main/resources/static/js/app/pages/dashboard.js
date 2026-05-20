export const dashboardTemplate = `
			<section class="grid" :class="{ 'professional-dashboard-grid': isProfessional(), 'patient-dashboard-grid': isPatient() }" v-if="!state.loading && !state.error && state.currentPage === PAGES.dashboard">
				<div class="patient-actions-column" v-if="isPatient()">
					<article class="card portal-action-card">
						<div>
							<h2>Mi historial</h2>
							<p class="empty">Consulta el estado completo de tus citas, recetas, informes, pruebas y vacunas.</p>
						</div>
						<button class="button secondary-button" type="button" @click="setPage(PAGES.patientStatus, ROUTES.patientStatus)">
							Ver historial
						</button>
					</article>

					<article class="card portal-action-card">
						<div>
							<h2>Citas</h2>
							<p class="empty">Solicita una cita con un profesional sanitario.</p>
						</div>
						<button class="button secondary-button" type="button" @click="setPage(PAGES.appointments, ROUTES.appointments)">
							Solicitar cita
						</button>
					</article>

					<article class="card portal-action-card">
						<div>
							<h2>Recetas</h2>
							<p class="empty">Consulta las recetas que tienes asignadas.</p>
						</div>
						<button class="button secondary-button" type="button" @click="setPage(PAGES.prescriptions, ROUTES.prescriptions)">
							Ver recetas
						</button>
					</article>

					<article class="card portal-action-card">
						<div>
							<h2>Pruebas m&eacute;dicas</h2>
							<p class="empty">Consulta todas las pruebas m&eacute;dicas realizadas.</p>
						</div>
						<button class="button secondary-button" type="button" @click="setPage(PAGES.medicalTests, ROUTES.medicalTests)">
							Consultar pruebas m&eacute;dicas
						</button>
					</article>

					<article class="card portal-action-card">
						<div>
							<h2>Vacunas</h2>
							<p class="empty">Consulta las vacunas que tienes suministradas.</p>
						</div>
						<button class="button secondary-button" type="button" @click="setPage(PAGES.vaccines, ROUTES.vaccines)">
							Consultar vacunas
						</button>
					</article>

					<article class="card portal-action-card">
						<div>
							<h2>Mensajer&iacute;a</h2>
							<p class="empty">Comun&iacute;cate con tus profesionales sanitarios.</p>
						</div>
						<button class="button secondary-button" type="button" @click="setPage(PAGES.messages, ROUTES.messages)">
							Ver mensajes
						</button>
					</article>

				</div>

				<div class="professional-actions-column" v-if="isProfessional()">
					<article class="card portal-action-card professional-action-card">
						<div>
							<h2>Pacientes</h2>
							<p class="empty">Busca un paciente y consulta su informacion clinica.</p>
						</div>
						<button class="button secondary-button" type="button" @click="setPage(PAGES.patients, ROUTES.patients)">
							Buscar pacientes
						</button>
					</article>

					<article class="card portal-action-card professional-action-card">
						<div>
							<h2>Recetas</h2>
							<p class="empty">Emite o consulta recetas para un paciente concreto.</p>
						</div>
						<button class="button secondary-button" type="button" @click="setPage(PAGES.prescriptions, ROUTES.prescriptions)">
							Crear receta
						</button>
					</article>

					<article class="card portal-action-card professional-action-card">
						<div>
							<h2>Informes M&eacute;dicos</h2>
							<p class="empty">A&ntilde;ade diagn&oacute;stico, resumen y plan de tratamiento para un paciente.</p>
						</div>
						<button class="button secondary-button" type="button" @click="setPage(PAGES.medicalReports, ROUTES.medicalReports)">
							Crear informe m&eacute;dico
						</button>
					</article>

					<article class="card portal-action-card professional-action-card">
						<div>
							<h2>Pruebas m&eacute;dicas</h2>
							<p class="empty">Registra o consulta pruebas m&eacute;dicas realizadas a un paciente.</p>
						</div>
						<button class="button secondary-button" type="button" @click="setPage(PAGES.medicalTests, ROUTES.medicalTests)">
							Consultar pruebas m&eacute;dicas
						</button>
					</article>

					<article class="card portal-action-card professional-action-card">
						<div>
							<h2>Vacunas</h2>
							<p class="empty">Registra o consulta vacunas para un paciente concreto.</p>
						</div>
						<button class="button secondary-button" type="button" @click="setPage(PAGES.vaccines, ROUTES.vaccines)">
							Registrar vacunas
						</button>
					</article>

					<article class="card portal-action-card professional-action-card">
						<div>
							<h2>Mensajer&iacute;a</h2>
							<p class="empty">Responde consultas y realiza seguimiento de pacientes por chat.</p>
						</div>
						<button class="button secondary-button" type="button" @click="setPage(PAGES.messages, ROUTES.messages)">
							Ver mensajes
						</button>
					</article>
				</div>

				<div class="professional-side-column" v-if="isProfessional()">
					<article class="card professional-calendar-card">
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
									<div class="meta">Paciente: {{ item.patientName }}</div>
									<div class="meta" v-if="item.notes">{{ item.notes }}</div>
								</li>
							</ul>
						</div>
					</article>

					<article class="card professional-upcoming-card">
						<h2>Pr&oacute;ximas citas</h2>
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
						<p class="empty" v-else>No hay pr&oacute;ximas citas programadas.</p>
					</article>
				</div>

				<article class="card card-wide patient-alerts-card" v-if="isProfessional()">
					<div class="card-heading">
						<h2>Mis avisos</h2>
						<div class="patient-detail-actions">
							<button class="button secondary-button small-button" type="button" @click="setPage(PAGES.alerts, ROUTES.alerts)">
								Ver todos
							</button>
							<div class="info-tooltip">
								<button class="info-button" type="button" aria-label="Informaci&oacute;n sobre Mis avisos">i</button>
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

					<article class="card patient-upcoming-card">
						<h2>Pr&oacute;ximas citas</h2>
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
						<p class="empty" v-else>No hay pr&oacute;ximas citas programadas.</p>
					</article>
				</div>

				<article class="card card-wide patient-alerts-card" v-if="isPatient()">
					<div class="card-heading">
						<h2>Mis avisos</h2>
						<div class="patient-detail-actions">
							<button class="button secondary-button small-button" type="button" @click="setPage(PAGES.alerts, ROUTES.alerts)">
								Ver todos
							</button>
							<div class="info-tooltip">
								<button class="info-button" type="button" aria-label="Informaci&oacute;n sobre Mis avisos">i</button>
								<div class="tooltip-content" role="tooltip">
									En esta tarjeta se mostrar&aacute;n recetas que caducan en los pr&oacute;ximos 10 d&iacute;as, citas programadas, futuras citas canceladas y vacunas, pruebas e informes de los &uacute;ltimos 10 d&iacute;as.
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
