<script>
import AdminMetricsChart from "../components/AdminMetricsChart.vue";
import { usePortal } from "../composables/use-portal.js";

export default {
	components: {
		AdminMetricsChart
	},
	setup() {
		return usePortal();
	}
};
</script>

<template>
<section class="grid admin-users-grid" :class="{ 'admin-user-selected': state.selectedAdminUser }" v-if="!state.loading && !state.error && state.currentPage === PAGES.adminUsers">
				<article class="card admin-metrics-card" v-if="state.adminMetrics">
					<div class="card-heading">
						<h2>Resumen administrativo</h2>
						<p-button class="button secondary-button small-button" type="button" @click="loadAdminPanel" unstyled>
							Actualizar
						</p-button>
					</div>
					<div class="admin-metric-strip">
						<div class="admin-metric-tile">
							<span>Usuarios</span>
							<strong>{{ state.adminMetrics.totalUsers }}</strong>
							<small>{{ state.adminMetrics.activeUsers }} activos | {{ state.adminMetrics.inactiveUsers }} inactivos</small>
						</div>
						<div class="admin-metric-tile">
							<span>Citas</span>
							<strong>{{ state.adminMetrics.totalAppointments }}</strong>
							<small>{{ state.adminMetrics.scheduledAppointments }} programadas</small>
						</div>
						<div class="admin-metric-tile">
							<span>Mensajes</span>
							<strong>{{ state.adminMetrics.totalMessages }}</strong>
							<small>{{ state.adminMetrics.unreadMessages }} sin leer</small>
						</div>
						<div class="admin-metric-tile">
							<span>Registros</span>
							<strong>{{ state.adminMetrics.totalClinicalRecords }}</strong>
							<small>Actividad clínica</small>
						</div>
					</div>
				</article>

				<div class="form-feedback error admin-metrics-error" v-if="state.adminMetricsError">{{ state.adminMetricsError }}</div>

				<AdminMetricsChart
					v-if="state.adminMetrics"
					title="Usuarios por rol"
					type="doughnut"
					:items="state.adminMetrics.usersByRole"
				/>
				<AdminMetricsChart
					v-if="state.adminMetrics"
					title="Citas por estado"
					horizontal
					:items="state.adminMetrics.appointmentsByStatus"
				/>
				<AdminMetricsChart
					v-if="state.adminMetrics"
					title="Actividad clínica"
					:items="state.adminMetrics.clinicalActivity"
				/>
				<AdminMetricsChart
					v-if="state.adminMetrics"
					title="Últimos 30 días"
					:items="state.adminMetrics.recentActivity"
				/>

				<article class="card card-wide admin-user-create-card">
					<h2>Crear usuario</h2>
					<form class="form admin-user-create-form" @submit.prevent="submitAdminUserCreate">
						<label>
							<span>Usuario</span>
							<input v-model="state.adminUserCreateForm.username" type="text" maxlength="80" required>
						</label>
						<label>
							<span>Contrase&ntilde;a</span>
							<input v-model="state.adminUserCreateForm.password" type="password" minlength="6" maxlength="80" required>
						</label>
						<label>
							<span>Rol</span>
							<select v-model="state.adminUserCreateForm.role" required>
								<option value="PATIENT">Paciente</option>
								<option value="PROFESSIONAL">Profesional</option>
								<option value="ADMIN">Administrador</option>
							</select>
						</label>
						<label>
							<span>Nombre completo</span>
							<input v-model="state.adminUserCreateForm.fullName" type="text" maxlength="120" required>
						</label>
						<label>
							<span>Email</span>
							<input v-model="state.adminUserCreateForm.email" type="email" maxlength="120" required>
						</label>
						<label>
							<span>DNI/NIE</span>
							<input v-model="state.adminUserCreateForm.documentNumber" type="text" maxlength="20" required>
						</label>
						<label v-if="state.adminUserCreateForm.role === 'PROFESSIONAL'">
							<span>Especialidad</span>
							<input v-model="state.adminUserCreateForm.specialty" type="text" maxlength="120" :required="state.adminUserCreateForm.role === 'PROFESSIONAL'">
						</label>
						<label v-if="state.adminUserCreateForm.role === 'PROFESSIONAL'">
							<span>N&uacute;mero de licencia</span>
							<input v-model="state.adminUserCreateForm.licenseNumber" type="text" maxlength="60" :required="state.adminUserCreateForm.role === 'PROFESSIONAL'">
						</label>
						<label class="admin-enabled-field">
							<span>Acceso habilitado</span>
							<input v-model="state.adminUserCreateForm.enabled" type="checkbox">
						</label>
						<div class="form-feedback" v-if="state.actionTarget === 'adminUserCreate' && state.actionSuccess">{{ state.actionSuccess }}</div>
						<div class="form-feedback error" v-if="state.actionTarget === 'adminUserCreate' && state.actionError">{{ state.actionError }}</div>
						<div class="form-actions">
							<button class="button" type="submit" :disabled="state.submitting">
								{{ state.submitting ? 'Creando...' : 'Crear usuario' }}
							</button>
						</div>
					</form>
				</article>

				<article class="card admin-users-list-card">
					<h2>Administración de usuarios</h2>
					<div class="form-feedback error" v-if="state.adminUserError">{{ state.adminUserError }}</div>
					<ul class="list admin-user-list" v-else-if="state.adminUsers.length">
						<li v-for="item in visibleItems('adminUsers', orderedAdminUsers(), 5)" :key="item.id" :class="{ selected: state.selectedAdminUser && state.selectedAdminUser.id === item.id }">
							<div class="line">
								<strong>{{ item.fullName }}</strong>
								<span class="status" :class="{ canceled: !item.enabled }">{{ item.enabled ? 'ACTIVO' : 'INACTIVO' }}</span>
							</div>
							<div class="meta">Usuario: {{ item.username }} | Rol: {{ formatRole(item.role) }}</div>
							<div class="meta">Email: {{ item.email }}</div>
							<div class="list-actions">
								<p-button class="button secondary-button small-button" type="button" @click="editAdminUser(item)" unstyled>
									Editar usuario
								</p-button>
								<p-button v-if="item.username !== state.me.username" class="button secondary-button danger-button small-button" type="button" @click="removeAdminUser(item)" :disabled="state.submitting" unstyled>
									Eliminar usuario
								</p-button>
							</div>
						</li>
					</ul>
					<MoreResultsButton list-key="adminUsers" :records="orderedAdminUsers()" :page-size="5" />
					<p class="empty" v-if="!orderedAdminUsers().length">No hay usuarios registrados.</p>
				</article>

				<article class="card admin-user-edit-card">
					<h2>{{ state.selectedAdminUser ? 'Editar usuario' : 'Seleccione un usuario' }}</h2>
					<p class="empty" v-if="!state.selectedAdminUser">Elija un usuario de la lista para modificar sus datos o habilitar/deshabilitar su acceso.</p>
					<form class="form" v-if="state.selectedAdminUser" @submit.prevent="submitAdminUser">
						<div class="form-feedback warning" v-if="state.selectedAdminUser.username === state.me.username">
							No puede eliminar ni deshabilitar su propio perfil de administrador.
						</div>
						<label>
							<span>Usuario</span>
							<input v-model="state.adminUserForm.username" type="text" maxlength="80" required>
						</label>
						<label>
							<span>Rol</span>
							<div class="readonly-field">{{ formatRole(state.adminUserForm.role) }}</div>
						</label>
						<label class="profile-full-name-field">
							<span>Nombre completo</span>
							<input v-model="state.adminUserForm.fullName" type="text" maxlength="120" required>
						</label>
						<label class="profile-email-field">
							<span>Email</span>
							<input v-model="state.adminUserForm.email" type="email" maxlength="120" required>
						</label>
						<label class="profile-document-number-field">
							<span>DNI/NIE</span>
							<input v-model="state.adminUserForm.documentNumber" type="text" maxlength="20" required>
						</label>
						<label class="admin-enabled-field">
							<span>Acceso habilitado</span>
							<input v-model="state.adminUserForm.enabled" type="checkbox" :disabled="state.selectedAdminUser.username === state.me.username">
						</label>
						<div class="form-feedback" v-if="state.actionTarget === 'adminUser' && state.actionSuccess">{{ state.actionSuccess }}</div>
						<div class="form-feedback error" v-if="state.actionTarget === 'adminUser' && state.actionError">{{ state.actionError }}</div>
						<div class="form-feedback" v-if="state.actionTarget === 'adminUserDelete' && state.actionSuccess">{{ state.actionSuccess }}</div>
						<div class="form-feedback error" v-if="state.actionTarget === 'adminUserDelete' && state.actionError">{{ state.actionError }}</div>
						<div class="form-actions">
							<p-button class="button" type="submit" :disabled="state.submitting" unstyled>
								{{ state.submitting ? 'Guardando...' : 'Guardar cambios' }}
							</p-button>
							<p-button v-if="state.selectedAdminUser.username !== state.me.username" class="button secondary-button danger-button" type="button" @click="removeAdminUser(state.selectedAdminUser)" :disabled="state.submitting" unstyled>
								Eliminar
							</p-button>
							<p-button class="button secondary-button" type="button" @click="cancelAdminUserEdit" unstyled>
								Cancelar
							</p-button>
						</div>
					</form>
				</article>
			</section>
</template>
