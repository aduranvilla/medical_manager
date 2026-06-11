<script setup>
defineProps({
  label: {
    type: String,
    default: "Volver al portal"
  }
});

defineEmits(["back"]);
</script>

<template>
	<div class="page-actions">
		<p-button class="button secondary-button" type="button" @click="$emit('back')" unstyled>
			{{ label }}
		</p-button>
	</div>
</template>
