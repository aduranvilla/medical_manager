<script setup>
import { computed } from "vue";
import AdminMetricsChart from "../components/AdminMetricsChart.vue";
import { usePortal } from "../composables/use-portal.js";

const {
  PAGES,
  state,
  formatRole,
  loadAdminPanel,
  filteredUsers,
  visibleItems,
  actionSuccess,
  actionError,
  isSubmittingAction,
  editAdminUser,
  cancelAdminUserEdit,
  submitAdminUserUpdate,
  removeAdminUser,
  submitAdminUserCreate
} = usePortal();

const pageIsVisible = computed(function () {
  return !state.loading && !state.error && state.currentPage === PAGES.adminUsers;
});

const adminUsers = computed(function () {
  return filteredUsers();
});

const hasRegisteredAdminUsers = computed(function () {
  return state.adminUsers.length > 0;
});

const visibleAdminUsers = computed(function () {
  return visibleItems("adminUsers", adminUsers.value, 5);
});

const creatingUser = computed(function () {
  return isSubmittingAction("adminUserCreate");
});

const savingUser = computed(function () {
  return isSubmittingAction("adminUserUpdate");
});

const createFormIsProfessional = computed(function () {
  return state.adminUserCreateForm.role === "PROFESSIONAL";
});

const createFormIsPatient = computed(function () {
  return state.adminUserCreateForm.role === "PATIENT";
});

const editFormIsProfessional = computed(function () {
  return state.adminUserForm.role === "PROFESSIONAL";
});

const editFormIsPatient = computed(function () {
  return state.adminUserForm.role === "PATIENT";
});

function canManageUser(user) {
  if (!state.me) {
    return false;
  }
  return user.username !== state.me.username;
}
</script>

<template>
  <section
      v-if="pageIsVisible"
      class="grid admin-users-grid"
      :class="{ 'admin-user-selected': state.selectedAdminUser }"
  >
    <article class="card admin-metrics-card" v-if="state.adminMetrics">
      <div class="card-heading">
        <h2>Resumen administrativo</h2>
        <p-button
            class="button secondary-button small-button"
            type="button"
            @click="loadAdminPanel"
            unstyled
        >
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
    <div class="form-feedback error admin-metrics-error" v-if="state.adminMetricsError">
      {{ state.adminMetricsError }}
    </div>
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
          <input v-model="state.adminUserCreateForm.username" type="text" maxlength="30" required>
        </label>
        <label>
          <span>Contraseña</span>
          <input v-model="state.adminUserCreateForm.password" type="password" minlength="6" maxlength="30" required>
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
          <input v-model="state.adminUserCreateForm.fullName" type="text" maxlength="50" required>
        </label>
        <label>
          <span>Email</span>
          <input v-model="state.adminUserCreateForm.email" type="email" maxlength="50" required>
        </label>
        <label>
          <span>DNI/NIE</span>
          <input v-model="state.adminUserCreateForm.documentNumber" type="text" maxlength="9" required>
        </label>
        <label>
          <span>Número de teléfono</span>
          <input v-model="state.adminUserCreateForm.phoneNumber" type="text" maxlength="12" required>
        </label>
        <label v-if="createFormIsPatient">
          <span>Fecha de nacimiento</span>
          <input v-model="state.adminUserCreateForm.dateOfBirth" type="date" required>
        </label>
        <label v-if="createFormIsPatient">
          <span>Número de seguro médico</span>
          <input v-model="state.adminUserCreateForm.insuranceNumber" type="text" maxlength="20" required>
        </label>
        <label v-if="createFormIsProfessional">
          <span>Especialidad</span>
          <input v-model="state.adminUserCreateForm.speciality" type="text" maxlength="50" required>
        </label>
        <label v-if="createFormIsProfessional">
          <span>Número de licencia</span>
          <input v-model="state.adminUserCreateForm.licenseNumber" type="text" maxlength="20" required>
        </label>
        <label class="admin-enabled-field">
          <span>Acceso habilitado</span>
          <input v-model="state.adminUserCreateForm.enabled" type="checkbox">
        </label>
        <div class="form-feedback" v-if="actionSuccess('adminUserCreate')">
          {{ state.actionSuccess }}
        </div>
        <div class="form-feedback error" v-if="actionError('adminUserCreate')">
          {{ state.actionError }}
        </div>
        <div class="form-actions">
          <p-button class="button" type="submit" :disabled="state.submitting" unstyled>
            {{ creatingUser ? "Creando..." : "Crear usuario" }}
          </p-button>
        </div>
      </form>
    </article>
    <article class="card admin-users-list-card">
      <h2>Administración de usuarios</h2>
      <div class="form-feedback error" v-if="state.adminUserError">
        {{ state.adminUserError }}
      </div>
      <form class="form admin-user-filter-form" @submit.prevent v-if="!state.adminUserError && hasRegisteredAdminUsers">
        <label class="admin-user-search-field">
          <span>Buscar</span>
          <input
              v-model="state.adminUserSearchQuery"
              type="search"
              placeholder="Usuario, DNI/NIE, nombre o email"
              autocomplete="off"
          >
        </label>
        <label>
          <span>Rol</span>
          <select v-model="state.adminUserRoleFilter">
            <option value="">Todos</option>
            <option value="PATIENT">Paciente</option>
            <option value="PROFESSIONAL">Profesional</option>
            <option value="ADMIN">Administrador</option>
          </select>
        </label>
      </form>
      <ul class="list admin-user-list" v-if="!state.adminUserError && adminUsers.length">
        <li
            v-for="item in visibleAdminUsers"
            :key="item.id"
            :class="{ selected: state.selectedAdminUser && state.selectedAdminUser.id === item.id }"
        >
          <div class="line">
            <strong>{{ item.fullName }}</strong>
            <span class="status" :class="{ canceled: !item.enabled }">
              {{ item.enabled ? "ACTIVO" : "INACTIVO" }}
            </span>
          </div>
          <div class="meta">
            Usuario: {{ item.username }}
          </div>
          <div class="meta">
            Rol: {{ formatRole(item.role) }}
          </div>
          <div class="meta">
            Email: {{ item.email }}
          </div>
          <div class="list-actions">
            <p-button
                v-if="canManageUser(item)"
                class="button secondary-button small-button"
                type="button"
                @click="editAdminUser(item)"
                unstyled
            >
              Editar usuario
            </p-button>
            <p-button
                v-if="canManageUser(item)"
                class="button secondary-button danger-button small-button"
                type="button"
                @click="removeAdminUser(item)"
                :disabled="state.submitting"
                unstyled
            >
              Eliminar usuario
            </p-button>
          </div>
        </li>
      </ul>
      <MoreResultsButton v-if="!state.adminUserError && adminUsers.length" list-key="adminUsers" :records="adminUsers" :page-size="5" />
      <p class="empty" v-if="!state.adminUserError && hasRegisteredAdminUsers && !adminUsers.length">
        No hay usuarios que coincidan con los filtros.
      </p>
      <p class="empty" v-if="!state.adminUserError && !hasRegisteredAdminUsers">
        No hay usuarios registrados.
      </p>
    </article>
    <article class="card admin-user-edit-card">
      <div class="card-heading">
        <h2>{{ state.selectedAdminUser ? "Editar usuario" : "Seleccione un usuario" }}</h2>
      </div>
      <p class="empty" v-if="!state.selectedAdminUser">
        Elija un usuario de la lista para modificar sus datos o habilitar/deshabilitar su acceso.
      </p>
      <form class="form admin-user-edit-form" v-if="state.selectedAdminUser" @submit.prevent="submitAdminUserUpdate">
        <label>
          <span>Usuario</span>
          <input v-model="state.adminUserForm.username" type="text" maxlength="30" required>
        </label>
        <label class="profile-full-name-field">
          <span>Nombre completo</span>
          <input v-model="state.adminUserForm.fullName" type="text" maxlength="50" required>
        </label>
        <label class="profile-email-field">
          <span>Email</span>
          <input v-model="state.adminUserForm.email" type="email" maxlength="50" required>
        </label>
        <label class="profile-document-number-field">
          <span>DNI/NIE</span>
          <input v-model="state.adminUserForm.documentNumber" type="text" maxlength="9" required>
        </label>
        <label>
          <span>Número de teléfono</span>
          <input v-model="state.adminUserForm.phoneNumber" type="text" maxlength="12">
        </label>
        <label v-if="editFormIsPatient">
          <span>Fecha de nacimiento</span>
          <input v-model="state.adminUserForm.dateOfBirth" type="date" required>
        </label>
        <label v-if="editFormIsPatient">
          <span>Número de seguro médico</span>
          <input v-model="state.adminUserForm.insuranceNumber" type="text" maxlength="20" required>
        </label>
        <label v-if="editFormIsProfessional">
          <span>Especialidad</span>
          <input v-model="state.adminUserForm.speciality" type="text" maxlength="50" required>
        </label>
        <label v-if="editFormIsProfessional">
          <span>Número de licencia</span>
          <input v-model="state.adminUserForm.licenseNumber" type="text" maxlength="20" required>
        </label>
        <label>
          <span>Nueva contraseña</span>
          <input v-model="state.adminUserForm.password" type="password" minlength="6" maxlength="30" autocomplete="new-password">
        </label>
        <label class="admin-enabled-field">
          <span>Acceso habilitado</span>
          <input v-model="state.adminUserForm.enabled" type="checkbox">
        </label>
        <div class="form-feedback" v-if="actionSuccess('adminUserUpdate') || actionSuccess('adminUserDelete')">
          {{ state.actionSuccess }}
        </div>
        <div class="form-feedback error" v-if="actionError('adminUserUpdate') || actionError('adminUserDelete')">
          {{ state.actionError }}
        </div>
        <div class="form-actions">
          <p-button class="button" type="submit" :disabled="state.submitting" unstyled>
            {{ savingUser ? "Guardando..." : "Guardar cambios" }}
          </p-button>
          <p-button
              v-if="canManageUser(state.selectedAdminUser)"
              class="button secondary-button danger-button"
              type="button"
              @click="removeAdminUser(state.selectedAdminUser)"
              :disabled="state.submitting"
              unstyled
          >
            Eliminar
          </p-button>
          <p-button
              class="button secondary-button"
              type="button"
              @click="cancelAdminUserEdit"
              unstyled
          >
            Cancelar
          </p-button>
        </div>
      </form>
    </article>
  </section>
</template>
