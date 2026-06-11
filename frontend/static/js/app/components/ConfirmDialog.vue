<script setup>
import { computed } from "vue";
import { usePortal } from "../composables/use-portal.js";

const { state, closeConfirmDialog } = usePortal();

const isDangerDialog = computed(function () {
  return state.confirmDialog.variant === "danger";
});
</script>

<template>
  <Teleport to="body">
    <div
        v-if="state.confirmDialog.open"
        class="confirm-backdrop"
        role="presentation"
    >
      <section
          class="confirm-dialog"
          :class="{ 'confirm-dialog-danger': isDangerDialog }"
          role="dialog"
          aria-modal="true"
          aria-labelledby="confirm-dialog-title"
      >
        <div class="confirm-icon" aria-hidden="true">!</div>
        <div class="confirm-content">
          <h2 id="confirm-dialog-title">
            {{ state.confirmDialog.title }}
          </h2>
          <p>
            {{ state.confirmDialog.message }}
          </p>
        </div>
        <div class="confirm-actions">
          <p-button
              class="button secondary-button"
              type="button"
              @click="closeConfirmDialog(false)"
              unstyled
          >
            {{ state.confirmDialog.cancelLabel }}
          </p-button>
          <p-button
              class="button"
              :class="{ 'danger-confirm-button': isDangerDialog }"
              type="button"
              @click="closeConfirmDialog(true)"
              unstyled
          >
            {{ state.confirmDialog.confirmLabel }}
          </p-button>
        </div>
      </section>
    </div>
  </Teleport>
</template>
