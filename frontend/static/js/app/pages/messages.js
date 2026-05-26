export const messagesTemplate = `
			<div class="page-actions" v-if="!state.loading && !state.error && state.currentPage === PAGES.messages">
				<p-button class="button secondary-button" type="button" @click="setPage(PAGES.dashboard, ROUTES.dashboard)" unstyled>
					Volver al portal
				</p-button>
			</div>

			<section class="grid messages-page-grid" v-if="!state.loading && !state.error && state.currentPage === PAGES.messages">
				<article class="card messages-sidebar-card">
					<h2>Mensajería</h2>
					<form class="form compact-form message-start-form" @submit.prevent="openSelectedMessageThread">
						<label>
							<span>{{ isPatient() ? 'Profesional' : 'Paciente' }}</span>
							<select v-if="isPatient()" v-model="state.messageForm.professionalId" @change="openSelectedMessageThread" required>
								<option value="">Seleccione a un profesional</option>
								<option v-for="item in messageContactOptions()" :key="item.id" :value="String(item.id)">
									{{ formatMessageContact(item) }}
								</option>
							</select>
							<select v-if="isProfessional()" v-model="state.messageForm.patientId" @change="openSelectedMessageThread" required>
								<option value="">Seleccione a un paciente</option>
								<option v-for="item in messageContactOptions()" :key="item.id" :value="String(item.id)">
									{{ formatMessageContact(item) }}
								</option>
							</select>
						</label>
					</form>

					<div class="message-thread-section">
						<h3>Conversaciones</h3>
						<div class="form-feedback error" v-if="state.messageThreadError">{{ state.messageThreadError }}</div>
						<div class="message-thread-list" v-else-if="state.messageThreads.length">
							<p-button
								class="message-thread-button"
								type="button"
								v-for="item in visibleItems('messageThreads', state.messageThreads)"
								:key="messageThreadKey(item.patientId, item.professionalId)"
								:class="{ selected: selectedMessageThreadKey() === messageThreadKey(item.patientId, item.professionalId) }"
								@click="openMessageThread(item.patientId, item.professionalId)"
							 unstyled>
								<span class="message-thread-title">{{ isPatient() ? item.professionalName : item.patientName }}</span>
								<span class="status info" v-if="item.unreadCount">{{ item.unreadCount }}</span>
								<span class="message-thread-preview">{{ item.lastMessage }}</span>
								<span class="message-thread-meta">{{ formatDate(item.lastMessageAt) }} <span v-if="formatTime(item.lastMessageAt)">| {{ formatTime(item.lastMessageAt) }}</span></span>
							</p-button>
						</div>
						<div class="more-results-action" v-if="hasMoreItems('messageThreads', state.messageThreads)">
							<p-button class="button secondary-button small-button" label="Más resultados" unstyled type="button" @click="showMoreItems('messageThreads')"></p-button>
						</div>
						<p class="empty" v-if="!state.messageThreads.length">No hay conversaciones iniciadas.</p>
					</div>
				</article>

				<article class="card messages-chat-card">
					<div class="card-heading">
						<h2>{{ selectedMessageThreadTitle() }}</h2>
						<span class="status" v-if="state.selectedMessageThread">CHAT</span>
					</div>

					<div class="form-feedback error" v-if="state.messageError">{{ state.messageError }}</div>
					<div class="message-loading" v-if="state.loadingMessages">Cargando mensajes...</div>

					<div class="message-list" v-else-if="state.selectedMessageThread">
						<div
							class="message-bubble"
							v-for="item in visibleItems('messages', state.messages)"
							:key="item.id"
							:class="{ own: item.sentByCurrentUser }"
						>
							<div class="message-bubble-heading">
								<strong>{{ item.senderName }}</strong>
								<span>{{ formatDate(item.sentAt) }} <span v-if="formatTime(item.sentAt)">| {{ formatTime(item.sentAt) }}</span></span>
							</div>
							<p>{{ item.content }}</p>
						</div>
						<div class="more-results-action" v-if="hasMoreItems('messages', state.messages)">
							<p-button class="button secondary-button small-button" label="Más resultados" unstyled type="button" @click="showMoreItems('messages')"></p-button>
						</div>
						<p class="empty" v-if="!state.messages.length">Todavía no hay mensajes en esta conversación.</p>
					</div>

					<p class="empty" v-else>Seleccione una conversación existente o elija {{ isPatient() ? 'un profesional' : 'un paciente' }} para iniciar una nueva.</p>

					<form class="form message-compose-form" v-if="state.selectedMessageThread" @submit.prevent="submitMessage">
						<label>
							<span>Mensaje</span>
							<textarea v-model="state.messageForm.content" rows="4" maxlength="2000" required></textarea>
						</label>
						<div class="form-feedback error" v-if="state.actionTarget === 'message' && state.actionError">{{ state.actionError }}</div>
						<p-button class="button" type="submit" :disabled="state.submitting || !state.messageForm.content.trim()" unstyled>
							{{ state.submitting ? 'Enviando...' : 'Enviar mensaje' }}
						</p-button>
					</form>
				</article>
			</section>
`;
