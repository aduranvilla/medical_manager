<script>
import { usePortal } from "../composables/use-portal.js";

export default {
	setup() {
		return usePortal();
	}
};
</script>

<template>
	<Teleport to="body">
		<div class="confirm-backdrop" v-if="state.confirmDialog.open" role="presentation" @click.self="closeConfirmDialog(false)">
			<section
				class="confirm-dialog"
				:class="{ 'confirm-dialog-danger': state.confirmDialog.variant === 'danger' }"
				role="dialog"
				aria-modal="true"
				:aria-labelledby="'confirm-dialog-title'"
			>
				<div class="confirm-icon" aria-hidden="true">!</div>
				<div class="confirm-content">
					<h2 id="confirm-dialog-title">{{ state.confirmDialog.title }}</h2>
					<p>{{ state.confirmDialog.message }}</p>
				</div>
				<div class="confirm-actions">
					<p-button class="button secondary-button" type="button" @click="closeConfirmDialog(false)" unstyled>
						{{ state.confirmDialog.cancelLabel }}
					</p-button>
					<p-button class="button" :class="{ 'danger-confirm-button': state.confirmDialog.variant === 'danger' }" type="button" @click="closeConfirmDialog(true)" unstyled>
						{{ state.confirmDialog.confirmLabel }}
					</p-button>
				</div>
			</section>
		</div>
	</Teleport>
</template>
