export const alertsTemplate = `
			<div class="page-actions" v-if="!state.loading && !state.error && state.currentPage === PAGES.alerts">
				<button class="button secondary-button" type="button" @click="setPage(PAGES.dashboard, ROUTES.dashboard)">
					Volver al portal
				</button>
			</div>

			<section class="grid profile-page-grid" v-if="!state.loading && !state.error && state.currentPage === PAGES.alerts">
				<article class="card">
					<div class="card-heading">
						<h2>Mis avisos</h2>
						<div class="info-tooltip">
							<button class="info-button" type="button" aria-label="Informaci&oacute;n sobre Mis avisos">i</button>
							<div class="tooltip-content" role="tooltip" v-if="isProfessional()">
								En esta tarjeta se mostrar&aacute;n pacientes con cita hoy, futuras citas canceladas, recetas que caducan en los pr&oacute;ximos 10 d&iacute;as, e informes, pruebas y vacunas de los &uacute;ltimos 7 d&iacute;as.
							</div>
							<div class="tooltip-content" role="tooltip" v-else>
								En esta tarjeta se mostrar&aacute;n recetas que caducan en los pr&oacute;ximos 10 d&iacute;as, citas programadas, futuras citas canceladas y vacunas, pruebas e informes de los &uacute;ltimos 10 d&iacute;as.
							</div>
						</div>
					</div>
					<ul class="list" v-if="state.alerts.length">
						<li v-for="item in state.alerts" :key="item.type + item.date + item.title">
							<div class="line">
								<strong>{{ item.title }}</strong>
								<span class="status" :class="item.severity.toLowerCase()">{{ item.type }}</span>
							</div>
							<div class="meta">{{ formatDate(item.date) }} <span v-if="item.type !== 'RECETA' && formatTime(item.date)">| Hora: {{ formatTime(item.date) }}</span></div>
							<div class="meta">{{ item.description }}</div>
							<div class="meta" v-if="isPatient() && item.professionalName">Doctor: {{ item.professionalName }}</div>
							<div class="meta" v-if="isProfessional() && item.patientName">Paciente: {{ item.patientName }}</div>
						</li>
					</ul>
					<p class="empty" v-else>No hay avisos importantes.</p>
				</article>
			</section>
`;
