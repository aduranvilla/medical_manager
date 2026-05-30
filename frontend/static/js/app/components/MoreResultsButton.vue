<template>
	<div class="more-results-action" v-if="hasMoreItems(listKey, records)">
		<p-button class="button secondary-button small-button" :label="label" unstyled type="button" @click="showMoreItems(listKey)"></p-button>
	</div>
</template>

<script setup>
import { usePortal } from "../composables/use-portal.js";

defineProps({
	listKey: {
		type: String,
		required: true
	},
	records: {
		type: Array,
		required: true
	},
	label: {
		type: String,
		default: "Más resultados"
	}
});

const { hasMoreItems, showMoreItems } = usePortal();
</script>
