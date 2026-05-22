export const alertsTemplate = `
			<div class="page-actions" v-if="!state.loading && !state.error && state.currentPage === PAGES.alerts">
				<p-button class="button secondary-button" type="button" @click="setPage(PAGES.dashboard, ROUTES.dashboard)" unstyled>
					Volver al portal
				</p-button>
			</div>

			<section class="grid profile-page-grid" v-if="!state.loading && !state.error && state.currentPage === PAGES.alerts">
				<article class="card">
					<div class="card-heading">
						<h2>Mis avisos</h2>
						<div class="info-tooltip">
							<p-button class="info-button" type="button" aria-label="Información sobre Mis avisos" unstyled>i</p-button>
							<div class="tooltip-content" role="tooltip" v-if="isProfessional()">
								En esta tarjeta se mostrarán pacientes con cita hoy, futuras citas canceladas, recetas que caducan en los próximos 10 días, e informes, pruebas y vacunas de los últimos 7 días.
							</div>
							<div class="tooltip-content" role="tooltip" v-else>
								En esta tarjeta se mostrarán recetas que caducan en los próximos 10 días, citas programadas, futuras citas canceladas y vacunas, pruebas e informes de los últimos 10 días.
							</div>
						</div>
					</div>
					<ul class="list" v-if="state.alerts.length">
						<li v-for="item in visibleItems('alerts', state.alerts)" :key="item.type + item.date + item.title">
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
					<div class="more-results-action" v-if="hasMoreItems('alerts', state.alerts)">
						<p-button class="button secondary-button small-button" label="Más resultados" unstyled type="button" @click="showMoreItems('alerts')"></p-button>
					</div>
					<p class="empty" v-if="!state.alerts.length">No hay avisos importantes.</p>
				</article>
			</section>
`;
