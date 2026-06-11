<script setup>
import { computed } from "vue";
import { usePortal } from "../composables/use-portal.js";

const props = defineProps({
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

const showPagination = computed(function () {
  return hasListPagination(props.records, props.pageSize);
});

const currentPage = computed(function () {
  return currentListPage(props.listKey, props.records, props.pageSize);
});

const pages = computed(function () {
  return listPaginationPages(props.records, props.pageSize);
});

const isFirstPage = computed(function () {
  return isFirstListPage(props.listKey, props.records, props.pageSize);
});

const isLastPage = computed(function () {
  return isLastListPage(props.listKey, props.records, props.pageSize);
});

function pageIsActive(page) {
  return currentPage.value === page;
}

function selectPage(page) {
  setListPage(props.listKey, page, props.records, props.pageSize);
}

function showPreviousPage() {
  showPreviousListPage(props.listKey, props.records, props.pageSize);
}

function showNextPage() {
  showNextListPage(props.listKey, props.records, props.pageSize);
}
</script>

<template>
  <div class="book-pagination" v-if="showPagination">
    <p-button
        class="button secondary-button small-button book-pagination-nav"
        type="button"
        :disabled="isFirstPage"
        @click="showPreviousPage"
        unstyled
    >
      Anterior
    </p-button>
    <div class="book-pagination-pages" role="tablist" aria-label="Paginación">
      <p-button
          v-for="page in pages"
          :key="page"
          class="book-pagination-page"
          type="button"
          :class="{ active: pageIsActive(page) }"
          :aria-selected="pageIsActive(page)"
          @click="selectPage(page)"
          unstyled
      >
        {{ page + 1 }}
      </p-button>
    </div>
    <p-button
        class="button secondary-button small-button book-pagination-nav"
        type="button"
        :disabled="isLastPage"
        @click="showNextPage"
        unstyled
    >
      Siguiente
    </p-button>
  </div>
</template>
