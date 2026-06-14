<script setup>
import { computed } from "vue";
import { usePortal } from "../composables/use-portal.js";

const {
  PAGES,
  ROUTES,
  state,
  formatPatientSummary,
  formatProfessionalSummary,
  formatDate,
  setPage,
  isPatient,
  isProfessional,
  loadMedicalResults,
  orderedMedicalReportResults,
  orderedMedicalTests,
  selectedPatientName,
  visibleItems,
  submitMedicalReport,
  submitMedicalTest,
  downloadMedicalReportDocument,
  downloadMedicalTestDocument,
  selectMedicalReportDocument,
  selectMedicalTestDocument,
  clearMedicalReportDocument,
  clearMedicalTestDocument
} = usePortal();

const pageIsVisible = computed(function () {
  return !state.loading && !state.error && state.currentPage === PAGES.medicalResults;
});

const userIsPatient = computed(function () {
  return isPatient();
});

const userIsProfessional = computed(function () {
  return isProfessional();
});

const selectedPatientId = computed(function () {
  return state.medicalResultFilters.patientId;
});

const canManagePatientResults = computed(function () {
  return userIsProfessional.value && selectedPatientId.value;
});

const showingTestsTab = computed(function () {
  return canManagePatientResults.value && state.medicalResultActiveTab === "tests";
});

const showingReportsTab = computed(function () {
  return canManagePatientResults.value && state.medicalResultActiveTab === "reports";
});

const medicalTests = computed(function () {
  return orderedMedicalTests();
});

const visibleMedicalTests = computed(function () {
  return visibleItems("medicalTests", medicalTests.value);
});

const medicalReports = computed(function () {
  return orderedMedicalReportResults();
});

const visibleMedicalReports = computed(function () {
  return visibleItems("medicalReportResults", medicalReports.value);
});

const savingMedicalTest = computed(function () {
  return state.submitting && state.actionTarget === "medicalTest";
});

const savingMedicalReport = computed(function () {
  return state.submitting && state.actionTarget === "medicalReport";
});

const medicalTestSubmitLabel = computed(function () {
  if (savingMedicalTest.value) {
    return "Guardando...";
  }
  return "Crear prueba médica";
});

const medicalReportSubmitLabel = computed(function () {
  if (savingMedicalReport.value) {
    return "Guardando...";
  }
  return "Crear informe médico";
});

const currentDateTime = computed(function () {
  const now = new Date();
  const timezoneOffset = now.getTimezoneOffset() * 60000;
  return new Date(now.getTime() - timezoneOffset).toISOString().slice(0, 16);
});

function actionSuccess(target) {
  return state.actionTarget === target && state.actionSuccess;
}

function actionError(target) {
  return state.actionTarget === target && state.actionError;
}

function resetFileInput(event) {
  event.target.value = "";
}
</script>

<template>
  <PageBackButton v-if="pageIsVisible" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />
  <section class="grid medical-results-grid" v-if="pageIsVisible">
    <article class="card card-wide medical-results-filter-card">
      <h2>Resultados médicos</h2>
      <p class="empty" v-if="userIsPatient">Seleccione un profesional para filtrar sus resultados.</p>
      <form class="form medical-results-filter">
        <label v-if="userIsProfessional">
          <span>Paciente</span>
          <select v-model="state.medicalResultFilters.patientId" @change="loadMedicalResults" required>
            <option value="">Seleccione a un paciente</option>
            <option v-for="item in state.patients" :key="item.id" :value="String(item.id)">
              {{ formatPatientSummary(item) }}
            </option>
          </select>
        </label>
        <label v-if="userIsPatient">
          <span>Profesional</span>
          <select v-model="state.medicalResultFilters.professionalId" @change="loadMedicalResults" required>
            <option value="">Seleccione a un profesional</option>
            <option v-for="item in state.professionals" :key="item.id" :value="String(item.id)">
              {{ formatProfessionalSummary(item) }}
            </option>
          </select>
        </label>
      </form>
    </article>
    <p class="empty medical-results-selection-message" v-if="userIsProfessional && !selectedPatientId">
      Selecciona un paciente para gestionar sus pruebas e informes médicos.
    </p>
    <div class="medical-results-tabs" v-if="canManagePatientResults" role="tablist" aria-label="Resultados médicos">
      <p-button
          class="medical-results-tab"
          type="button"
          :class="{ active: state.medicalResultActiveTab === 'tests' }"
          :aria-selected="state.medicalResultActiveTab === 'tests'"
          @click="state.medicalResultActiveTab = 'tests'"
          unstyled
      >
        Pruebas médicas
      </p-button>
      <p-button
          class="medical-results-tab"
          type="button"
          :class="{ active: state.medicalResultActiveTab === 'reports' }"
          :aria-selected="state.medicalResultActiveTab === 'reports'"
          @click="state.medicalResultActiveTab = 'reports'"
          unstyled
      >
        Informes médicos
      </p-button>
    </div>
    <div class="medical-results-tab-panel" v-if="showingTestsTab">
      <article class="card medical-test-entry-card">
        <h2>Nueva prueba médica</h2>
        <p class="empty">Registra una prueba realizada a un paciente.</p>
        <form class="form" @submit.prevent="submitMedicalTest">
          <label>
            <span>Paciente</span>
            <div class="readonly-field">{{ selectedPatientName(selectedPatientId) }}</div>
          </label>
          <label>
            <span>Fecha y hora</span>
            <input v-model="state.medicalTestForm.performedAt" type="datetime-local" :max="currentDateTime" required>
          </label>
          <label class="medical-test-name-field">
            <span>Nombre de la prueba</span>
            <input v-model="state.medicalTestForm.testName" type="text" maxlength="160" required>
          </label>
          <label class="medical-test-result-field">
            <span>Resultado</span>
            <textarea v-model="state.medicalTestForm.result" rows="3" maxlength="1200" required></textarea>
          </label>
          <label class="medical-test-notes-field">
            <span>Notas</span>
            <textarea v-model="state.medicalTestForm.notes" rows="3" maxlength="1200"></textarea>
          </label>
          <label class="clinical-file-field">
            <span>Documento PDF</span>
            <span class="file-picker-button">
									Adjuntar PDF
									<input id="medical-test-document" type="file" accept="application/pdf" @click="resetFileInput" @change="selectMedicalTestDocument">
								</span>
            <div class="file-selection-row">
              <small class="file-picker-name">
                {{ state.medicalTestForm.documentFile?.name || 'Ningún archivo seleccionado' }}
              </small>
              <p-button
                  v-if="state.medicalTestForm.documentFile"
                  class="button secondary-button small-button file-clear-button"
                  type="button"
                  @click="clearMedicalTestDocument"
                  unstyled
              >
                Quitar archivo
              </p-button>
            </div>
          </label>
          <div class="form-feedback" v-if="actionSuccess('medicalTest')">{{ state.actionSuccess }}</div>
          <div class="form-feedback error" v-if="actionError('medicalTest')">{{ state.actionError }}</div>
          <p-button class="button" type="submit" :disabled="state.submitting || !selectedPatientId" unstyled>
            {{ medicalTestSubmitLabel }}
          </p-button>
        </form>
      </article>
      <article class="card medical-results-list-card">
        <h2>Pruebas médicas</h2>
        <div class="form-feedback error" v-if="state.medicalTestError">{{ state.medicalTestError }}</div>
        <ul class="list" v-else-if="state.medicalTests.length">
          <li v-for="item in visibleMedicalTests" :key="item.id">
            <div class="line">
              <strong>{{ item.testName }}</strong>
              <span class="status">PRUEBA</span>
            </div>
            <div class="meta">Fecha: {{ formatDate(item.performedAt) }}</div>
            <div class="meta">Resultado: {{ item.result }}</div>
            <div class="meta" v-if="item.notes">Notas: {{ item.notes }}</div>
            <div class="meta" v-if="item.document">
              <p-button
                  class="button secondary-button small-button document-download-button"
                  type="button"
                  @click="downloadMedicalTestDocument(item)"
                  unstyled
              >
                Descargar fichero
              </p-button>
            </div>
            <div class="meta">Paciente: {{ item.patientName }}</div>
          </li>
        </ul>
        <MoreResultsButton list-key="medicalTests" :records="medicalTests" />
        <p class="empty" v-if="!state.medicalTests.length">No hay pruebas médicas registradas.</p>
      </article>
    </div>
    <div class="medical-results-tab-panel" v-if="showingReportsTab">
      <article class="card medical-report-entry-card">
        <h2>Nuevo informe médico</h2>
        <p class="empty">Añade diagnóstico, resumen y plan de tratamiento para un paciente.</p>
        <form class="form" @submit.prevent="submitMedicalReport">
          <label>
            <span>Paciente</span>
            <div class="readonly-field">{{ selectedPatientName(selectedPatientId) }}</div>
          </label>
          <label>
            <span>Diagnóstico</span>
            <input v-model="state.medicalReportForm.diagnosis" type="text" maxlength="500" required>
          </label>
          <label class="medical-report-summary-field">
            <span>Resumen</span>
            <textarea v-model="state.medicalReportForm.summary" rows="3" maxlength="1000" required></textarea>
          </label>
          <label class="medical-report-treatment-field">
            <span>Plan de tratamiento</span>
            <textarea v-model="state.medicalReportForm.treatmentPlan" rows="3" maxlength="1200"></textarea>
          </label>
          <label class="clinical-file-field">
            <span>Documento PDF</span>
            <span class="file-picker-button">
									Adjuntar PDF
									<input id="medical-report-document" type="file" accept="application/pdf" @click="resetFileInput" @change="selectMedicalReportDocument">
								</span>
            <div class="file-selection-row">
              <small class="file-picker-name">
                {{ state.medicalReportForm.documentFile?.name || 'Ningún archivo seleccionado' }}
              </small>
              <p-button
                  v-if="state.medicalReportForm.documentFile"
                  class="button secondary-button small-button file-clear-button"
                  type="button"
                  @click="clearMedicalReportDocument"
                  unstyled
              >
                Quitar archivo
              </p-button>
            </div>
          </label>
          <div class="form-feedback" v-if="actionSuccess('medicalReport')">{{ state.actionSuccess }}</div>
          <div class="form-feedback error" v-if="actionError('medicalReport')">{{ state.actionError }}</div>
          <p-button class="button" type="submit" :disabled="state.submitting || !selectedPatientId" unstyled>
            {{ medicalReportSubmitLabel }}
          </p-button>
        </form>
      </article>
      <article class="card medical-results-list-card">
        <h2>Informes médicos</h2>
        <div class="form-feedback error" v-if="state.medicalReportResultError">{{ state.medicalReportResultError }}</div>
        <ul class="list" v-else-if="state.medicalReportResults.length">
          <li v-for="item in visibleMedicalReports" :key="item.id">
            <div class="line">
              <strong>{{ item.diagnosis }}</strong>
              <span class="status">INFORME</span>
            </div>
            <div class="meta">Fecha: {{ formatDate(item.createdAt) }}</div>
            <div class="meta">Resumen: {{ item.summary }}</div>
            <div class="meta" v-if="item.treatmentPlan">Plan de tratamiento: {{ item.treatmentPlan }}</div>
            <div class="meta" v-if="item.document">
              <p-button
                  class="button secondary-button small-button document-download-button"
                  type="button"
                  @click="downloadMedicalReportDocument(item)"
                  unstyled
              >
                Descargar fichero
              </p-button>
            </div>
            <div class="meta">Paciente: {{ item.patientName }}</div>
          </li>
        </ul>
        <MoreResultsButton list-key="medicalReportResults" :records="medicalReports" />
        <p class="empty" v-if="!state.medicalReportResults.length">No hay informes médicos registrados.</p>
      </article>
    </div>
    <article class="card medical-results-list-card" v-if="userIsPatient">
      <h2>Pruebas médicas</h2>
      <div class="form-feedback error" v-if="state.medicalTestError">{{ state.medicalTestError }}</div>
      <ul class="list" v-else-if="state.medicalTests.length">
        <li v-for="item in visibleMedicalTests" :key="item.id">
          <div class="line">
            <strong>{{ item.testName }}</strong>
            <span class="status">PRUEBA</span>
          </div>
          <div class="meta">Fecha: {{ formatDate(item.performedAt) }}</div>
          <div class="meta">Resultado: {{ item.result }}</div>
          <div class="meta" v-if="item.notes">Notas: {{ item.notes }}</div>
          <div class="meta" v-if="item.document">
            <p-button
                class="button secondary-button small-button document-download-button"
                type="button"
                @click="downloadMedicalTestDocument(item)"
                unstyled
            >
              Descargar fichero
            </p-button>
          </div>
          <div class="meta">Profesional: {{ item.professionalName }}</div>
        </li>
      </ul>
      <MoreResultsButton list-key="medicalTests" :records="medicalTests" />
      <p class="empty" v-if="!state.medicalTests.length">No hay pruebas médicas registradas.</p>
    </article>
    <article class="card medical-results-list-card" v-if="userIsPatient">
      <h2>Informes médicos</h2>
      <div class="form-feedback error" v-if="state.medicalReportResultError">{{ state.medicalReportResultError }}</div>
      <ul class="list" v-else-if="state.medicalReportResults.length">
        <li v-for="item in visibleMedicalReports" :key="item.id">
          <div class="line">
            <strong>{{ item.diagnosis }}</strong>
            <span class="status">INFORME</span>
          </div>
          <div class="meta">Fecha: {{ formatDate(item.createdAt) }}</div>
          <div class="meta">Resumen: {{ item.summary }}</div>
          <div class="meta" v-if="item.treatmentPlan">Plan de tratamiento: {{ item.treatmentPlan }}</div>
          <div class="meta" v-if="item.document">
            <p-button
                class="button secondary-button small-button document-download-button"
                type="button"
                @click="downloadMedicalReportDocument(item)"
                unstyled
            >
              Descargar fichero
            </p-button>
          </div>
          <div class="meta">Profesional: {{ item.professionalName }}</div>
        </li>
      </ul>
      <MoreResultsButton list-key="medicalReportResults" :records="medicalReports" />
      <p class="empty" v-if="!state.medicalReportResults.length">No hay informes médicos registrados.</p>
    </article>
  </section>
</template>
