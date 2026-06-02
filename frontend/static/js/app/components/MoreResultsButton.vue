<template>
	<div class="book-pagination" v-if="hasListPagination(records, pageSize)">
		<p-button
			class="button secondary-button small-button book-pagination-nav"
			type="button"
			:disabled="isFirstListPage(listKey, records, pageSize)"
			@click="showPreviousListPage(listKey, records, pageSize)"
			unstyled
		>
			Anterior
		</p-button>
		<div class="book-pagination-pages" role="tablist" aria-label="Paginación">
			<p-button
				v-for="page in listPaginationPages(records, pageSize)"
				:key="page"
				class="book-pagination-page"
				type="button"
				:class="{ active: currentListPage(listKey, records, pageSize) === page }"
				:aria-selected="currentListPage(listKey, records, pageSize) === page"
				@click="setListPage(listKey, page, records, pageSize)"
				unstyled
			>
				{{ page + 1 }}
			</p-button>
		</div>
		<p-button
			class="button secondary-button small-button book-pagination-nav"
			type="button"
			:disabled="isLastListPage(listKey, records, pageSize)"
			@click="showNextListPage(listKey, records, pageSize)"
			unstyled
		>
			Siguiente
		</p-button>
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
	pageSize: {
		type: Number,
		default: 10
	}
});

const {
	currentListPage,
	hasListPagination,
	isFirstListPage,
	isLastListPage,
	listPaginationPages,
	setListPage,
	showPreviousListPage,
	showNextListPage
} = usePortal();
</script>
