export const profileTemplate = `
			<div class="page-actions" v-if="!state.loading && !state.error && state.currentPage === PAGES.profile">
				<button class="button secondary-button" type="button" @click="setPage(PAGES.dashboard, ROUTES.dashboard)">
					Volver al portal
				</button>
			</div>

			<section class="grid profile-page-grid" v-if="!state.loading && !state.error && state.currentPage === PAGES.profile">
				<article class="card">
					<div class="card-heading">
						<h2>Perfil</h2>
						<button class="button secondary-button small-button" type="button" v-if="!state.profileEditing" @click="editProfile">
							Editar
						</button>
					</div>

					<div class="profile-details" v-if="!state.profileEditing">
						<div class="profile-detail">
							<span>Usuario</span>
							<strong>{{ state.profileForm.username }}</strong>
						</div>
						<div class="profile-detail">
							<span>Nombre completo</span>
							<strong>{{ state.profileForm.fullName }}</strong>
						</div>
						<div class="profile-detail">
							<span>Email</span>
							<strong>{{ state.profileForm.email }}</strong>
						</div>
						<div class="profile-detail">
							<span>DNI/NIE</span>
							<strong>{{ formatDocumentNumber(state.profileForm.documentNumber) }}</strong>
						</div>
						<div class="profile-detail" v-if="isPatient()">
							<span>Fecha de nacimiento</span>
							<strong>{{ state.profileForm.dateOfBirth ? formatDate(state.profileForm.dateOfBirth) : 'No registrada' }}</strong>
						</div>
						<div class="profile-detail" v-if="isPatient()">
							<span>Grupo sangu&iacute;neo</span>
							<strong>{{ state.profileForm.bloodType || 'No registrado' }}</strong>
						</div>
						<div class="profile-detail" v-if="isPatient()">
							<span>N&uacute;mero de seguro</span>
							<strong>{{ state.profileForm.insuranceNumber || 'No registrado' }}</strong>
						</div>
						<div class="profile-detail" v-if="isPatient()">
							<span>Alergias</span>
							<strong>{{ state.profileForm.allergies || 'No registradas' }}</strong>
						</div>
						<div class="profile-detail" v-if="isProfessional()">
							<span>Especialidad</span>
							<strong>{{ state.profileForm.specialty }}</strong>
						</div>
						<div class="profile-detail" v-if="isProfessional()">
							<span>N&uacute;mero de licencia</span>
							<strong>{{ state.profileForm.licenseNumber }}</strong>
						</div>
						<div class="form-feedback" v-if="state.actionTarget === 'profile' && state.actionSuccess">{{ state.actionSuccess }}</div>
					</div>

					<form class="form" v-else @submit.prevent="submitProfile">
						<label class="profile-username-field">
							<span>Usuario</span>
							<div class="readonly-field">{{ state.profileForm.username }}</div>
						</label>
						<label class="profile-email-field">
							<span>Email</span>
							<input v-model="state.profileForm.email" type="email" maxlength="120" required>
						</label>
						<label class="profile-full-name-field">
							<span>Nombre completo</span>
							<input v-model="state.profileForm.fullName" type="text" maxlength="120" required>
						</label>
						<label class="profile-document-number-field">
							<span>DNI/NIE</span>
							<input v-model="state.profileForm.documentNumber" type="text" maxlength="20" required>
						</label>
						<label class="profile-date-of-birth-field" v-if="isPatient()">
							<span>Fecha de nacimiento</span>
							<input v-model="state.profileForm.dateOfBirth" type="date">
						</label>
						<label class="profile-blood-type-field" v-if="isPatient()">
							<span>Grupo sangu&iacute;neo</span>
							<input v-model="state.profileForm.bloodType" type="text" maxlength="8">
						</label>
						<label class="profile-full-name-field" v-if="isPatient()">
							<span>N&uacute;mero de seguro</span>
							<input v-model="state.profileForm.insuranceNumber" type="text" maxlength="60">
						</label>
						<label class="profile-allergies-field" v-if="isPatient()">
							<span>Alergias</span>
							<textarea v-model="state.profileForm.allergies" rows="3" maxlength="1200"></textarea>
						</label>
						<label v-if="isProfessional()">
							<span>Especialidad</span>
							<input v-model="state.profileForm.specialty" type="text" maxlength="120" required>
						</label>
						<label v-if="isProfessional()">
							<span>N&uacute;mero de licencia</span>
							<input v-model="state.profileForm.licenseNumber" type="text" maxlength="60" required>
						</label>
						<div class="form-feedback" v-if="state.actionTarget === 'profile' && state.actionSuccess">{{ state.actionSuccess }}</div>
						<div class="form-feedback error" v-if="state.actionTarget === 'profile' && state.actionError">{{ state.actionError }}</div>
						<div class="form-actions">
							<button class="button" type="submit" :disabled="state.submitting">
								{{ state.submitting ? 'Guardando...' : 'Guardar datos' }}
							</button>
							<button class="button secondary-button" type="button" @click="cancelProfileEdit" :disabled="state.submitting">
								Cancelar
							</button>
						</div>
					</form>
				</article>

				<article class="card">
					<h2>Contrase&ntilde;a</h2>
					<form class="form" @submit.prevent="submitPassword">
						<label class="profile-full-name-field">
							<span>Contrase&ntilde;a actual</span>
							<input v-model="state.passwordForm.currentPassword" type="password" autocomplete="current-password" required>
						</label>
						<label class="profile-full-name-field">
							<span>Nueva contrase&ntilde;a</span>
							<input v-model="state.passwordForm.newPassword" type="password" autocomplete="new-password" minlength="6" maxlength="120" required>
						</label>
						<div class="form-feedback" v-if="state.actionTarget === 'password' && state.actionSuccess">{{ state.actionSuccess }}</div>
						<div class="form-feedback error" v-if="state.actionTarget === 'password' && state.actionError">{{ state.actionError }}</div>
						<button class="button" type="submit" :disabled="state.submitting">
							{{ state.submitting ? 'Guardando...' : 'Cambiar contrase&ntilde;a' }}
						</button>
					</form>
				</article>
			</section>
`;
