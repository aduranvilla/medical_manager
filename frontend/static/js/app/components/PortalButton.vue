<script setup>
defineProps({
  label: {
    type: String,
    default: ""
  },
  type: {
    type: String,
    default: "button"
  },
  disabled: {
    type: Boolean,
    default: false
  },
  unstyled: {
    type: Boolean,
    default: false
  }
});

defineEmits(["click"]);
</script>

<template>
	<button :type="type" :disabled="disabled" @click="$emit('click', $event)">
		<slot>{{ label }}</slot>
	</button>
</template>
