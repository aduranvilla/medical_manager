<script setup>
import { computed } from "vue";
import { usePortal } from "../composables/use-portal.js";

const {
  PAGES,
  ROUTES,
  state,
  formatDate,
  formatTime,
  setPage,
  isPatient,
  isProfessional,
  visibleItems,
  messageConversationKey,
  selectedMessageConversationKey,
  messageContactOptions,
  formatMessageContact,
  selectedMessageConversationTitle,
  submitMessage,
  openConversation,
  openSelectedConversation
} = usePortal();

const pageIsVisible = computed(function () {
  return !state.loading && !state.error && state.currentPage === PAGES.messages;
});

const userIsPatient = computed(function () {
  return isPatient();
});

const userIsProfessional = computed(function () {
  return isProfessional();
});

const contactLabel = computed(function () {
  if (userIsPatient.value) {
    return "Profesional";
  }
  return "Paciente";
});

const contactOptions = computed(function () {
  return messageContactOptions();
});

const visibleConversations = computed(function () {
  return visibleItems("messageConversations", state.messageConversations);
});

const visibleMessages = computed(function () {
  return visibleItems("messages", state.messages);
});

const currentConversationKey = computed(function () {
  return selectedMessageConversationKey();
});

const sendingMessage = computed(function () {
  return state.submitting && state.actionTarget === "message";
});

const canSendMessage = computed(function () {
  return !state.submitting && state.messageForm.content.trim().length > 0;
});

const emptyConversationText = computed(function () {
  if (userIsPatient.value) {
    return "Seleccione una conversación existente o elija un profesional para iniciar una nueva.";
  }
  return "Seleccione una conversación existente o elija un paciente para iniciar una nueva.";
});

function conversationKey(item) {
  return messageConversationKey(item.patientId, item.professionalId);
}

function conversationName(item) {
  if (userIsPatient.value) {
    return item.professionalName;
  }
  return item.patientName;
}
</script>
<template>
  <PageBackButton v-if="pageIsVisible" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />
  <section class="grid messages-page-grid" v-if="pageIsVisible">
    <article class="card messages-sidebar-card">
      <h2>Mensajería</h2>
      <form class="form compact-form message-start-form" @submit.prevent="openSelectedConversation">
        <label>
          <span>{{ contactLabel }}</span>
          <select v-if="userIsPatient" v-model="state.messageForm.professionalId" @change="openSelectedConversation" required>
            <option value="">Seleccione a un profesional</option>
            <option v-for="item in contactOptions" :key="item.id" :value="String(item.id)">
              {{ formatMessageContact(item) }}
            </option>
          </select>
          <select v-if="userIsProfessional" v-model="state.messageForm.patientId" @change="openSelectedConversation" required>
            <option value="">Seleccione a un paciente</option>
            <option v-for="item in contactOptions" :key="item.id" :value="String(item.id)">
              {{ formatMessageContact(item) }}
            </option>
          </select>
        </label>
      </form>
      <div class="message-conversation-section">
        <h3>Conversaciones</h3>
        <div class="form-feedback error" v-if="state.messageConversationError">{{ state.messageConversationError }}</div>
        <div class="message-conversation-list" v-else-if="state.messageConversations.length">
          <p-button
              class="message-conversation-button"
              type="button"
              v-for="item in visibleConversations"
              :key="conversationKey(item)"
              :class="{ selected: currentConversationKey === conversationKey(item) }"
              @click="openConversation(item.patientId, item.professionalId)"
              unstyled
          >
            <span class="message-conversation-title">{{ conversationName(item) }}</span>
            <span class="status info" v-if="item.unreadCount">{{ item.unreadCount }}</span>
            <span class="message-conversation-preview">{{ item.lastMessage }}</span>
            <span class="message-conversation-meta">{{ formatDate(item.lastMessageAt) }} <span v-if="formatTime(item.lastMessageAt)">| {{ formatTime(item.lastMessageAt) }}</span></span>
          </p-button>
        </div>
        <MoreResultsButton list-key="messageConversations" :records="state.messageConversations" />
        <p class="empty" v-if="!state.messageConversations.length">No hay conversaciones iniciadas.</p>
      </div>
    </article>
    <article class="card messages-chat-card">
      <div class="card-heading">
        <h2>{{ selectedMessageConversationTitle() }}</h2>
        <span class="status" v-if="state.selectedMessageConversation">CHAT</span>
      </div>
      <div class="form-feedback error" v-if="state.messageError">{{ state.messageError }}</div>
      <div class="message-loading" v-if="state.loadingMessages">Cargando mensajes...</div>
      <div class="message-list" v-else-if="state.selectedMessageConversation">
        <div
            class="message-bubble"
            v-for="item in visibleMessages"
            :key="item.id"
            :class="{ own: item.sentByCurrentUser }"
        >
          <div class="message-bubble-heading">
            <strong>{{ item.senderName }}</strong>
            <span>{{ formatDate(item.sentAt) }} <span v-if="formatTime(item.sentAt)">| {{ formatTime(item.sentAt) }}</span></span>
          </div>
          <p>{{ item.content }}</p>
        </div>
        <MoreResultsButton list-key="messages" :records="state.messages" />
        <p class="empty" v-if="!state.messages.length">Todavía no hay mensajes en esta conversación.</p>
      </div>
      <p class="empty" v-else>{{ emptyConversationText }}</p>
      <form class="form message-compose-form" v-if="state.selectedMessageConversation" @submit.prevent="submitMessage">
        <label>
          <span>Mensaje</span>
          <textarea
              v-model="state.messageForm.content"
              rows="4"
              maxlength="2000"
              required
          ></textarea>
        </label>
        <div class="message-compose-meta">
          <span>{{ state.messageForm.content.length }}/2000</span>
        </div>
        <div class="form-feedback error" v-if="state.actionTarget === 'message' && state.actionError">{{ state.actionError }}</div>
        <p-button class="button" type="submit" :disabled="!canSendMessage" unstyled>
          {{ sendingMessage ? 'Enviando...' : 'Enviar mensaje' }}
        </p-button>
      </form>
    </article>
  </section>
</template>
