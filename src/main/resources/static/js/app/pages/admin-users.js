export const adminUsersTemplate = `
			<section class="grid admin-users-grid" :class="{ 'admin-user-selected': state.selectedAdminUser }" v-if="!state.loading && !state.error && state.currentPage === PAGES.adminUsers">
				<article class="card admin-users-list-card">
					<h2>Administración de usuarios</h2>
					<div class="form-feedback error" v-if="state.adminUserError">{{ state.adminUserError }}</div>
					<ul class="list admin-user-list" v-else-if="state.adminUsers.length">
						<li v-for="item in visibleItems('adminUsers', orderedAdminUsers())" :key="item.id" :class="{ selected: state.selectedAdminUser && state.selectedAdminUser.id === item.id }">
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
							</div>
						</li>
					</ul>
					<div class="more-results-action" v-if="hasMoreItems('adminUsers', orderedAdminUsers())">
						<p-button class="button secondary-button small-button" label="Más resultados" unstyled type="button" @click="showMoreItems('adminUsers')"></p-button>
					</div>
					<p class="empty" v-if="!orderedAdminUsers().length">No hay usuarios registrados.</p>
				</article>

				<article class="card admin-user-edit-card">
					<h2>{{ state.selectedAdminUser ? 'Editar usuario' : 'Seleccione un usuario' }}</h2>
					<p class="empty" v-if="!state.selectedAdminUser">Elija un usuario de la lista para modificar sus datos o habilitar/deshabilitar su acceso.</p>
					<form class="form" v-if="state.selectedAdminUser" @submit.prevent="submitAdminUser">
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
							<input v-model="state.adminUserForm.enabled" type="checkbox">
						</label>
						<div class="form-feedback" v-if="state.actionTarget === 'adminUser' && state.actionSuccess">{{ state.actionSuccess }}</div>
						<div class="form-feedback error" v-if="state.actionTarget === 'adminUser' && state.actionError">{{ state.actionError }}</div>
						<div class="form-actions">
							<p-button class="button" type="submit" :disabled="state.submitting" unstyled>
								{{ state.submitting ? 'Guardando...' : 'Guardar cambios' }}
							</p-button>
							<p-button class="button secondary-button" type="button" @click="cancelAdminUserEdit" unstyled>
								Cancelar
							</p-button>
						</div>
					</form>
				</article>
			</section>
`;
