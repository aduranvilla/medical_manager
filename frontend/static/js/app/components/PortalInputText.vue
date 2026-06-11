<script setup>
defineProps({
	modelValue: {
		type: String,
		default: ""
	},
	unstyled: {
		type: Boolean,
		default: false
	}
});

defineEmits(["update:modelValue"]);
</script>

<template>
  <input :value="modelValue" @input="$emit('update:modelValue', $event.target.value)">
</template>
