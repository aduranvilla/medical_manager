<script setup>
defineProps({
  error: {
    type: Boolean,
    default: false
  }
});
</script>

<template>
	<div class="form-feedback" :class="{ error }">
		<slot />
	</div>
</template>
