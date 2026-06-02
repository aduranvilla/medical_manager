import { QUICK_NOTE_CHARACTER_LIMIT, QUICK_NOTE_PAGE_SIZE } from "../../core/constants.js";

const QUICK_NOTES_STORAGE_PREFIX = "medical-manager:quick-notes";

export function useQuickNoteActions(state, { isProfessional }) {
	const storageKey = () => `${QUICK_NOTES_STORAGE_PREFIX}:${state.me?.username || "anonymous"}`;

	const persistQuickNotes = () => {
		if (!isProfessional()) {
			return;
		}
		localStorage.setItem(storageKey(), JSON.stringify(state.quickNotes));
	};

	const loadQuickNotes = () => {
		if (!isProfessional()) {
			state.quickNotes = [];
			state.quickNotePage = 0;
			return;
		}

		try {
			const storedNotes = JSON.parse(localStorage.getItem(storageKey()) || "[]");
			state.quickNotes = Array.isArray(storedNotes) ? storedNotes : [];
		} catch {
			state.quickNotes = [];
		}
		state.quickNotePage = 0;
	};

	const submitQuickNote = () => {
		const content = state.quickNoteForm.content.trim().slice(0, QUICK_NOTE_CHARACTER_LIMIT);
		if (!content) {
			return;
		}

		state.quickNotes.unshift({
			id: `${Date.now()}-${Math.random().toString(36).slice(2)}`,
			content,
			createdAt: new Date().toISOString(),
			done: false
		});
		state.quickNoteForm.content = "";
		state.quickNotePage = 0;
		persistQuickNotes();
	};

	const removeQuickNote = (noteId) => {
		state.quickNotes = state.quickNotes.filter((note) => note.id !== noteId);
		if (state.quickNotePage > 0 && state.quickNotePage * QUICK_NOTE_PAGE_SIZE >= state.quickNotes.length) {
			state.quickNotePage -= 1;
		}
		persistQuickNotes();
	};

	const toggleQuickNoteDone = (noteId) => {
		state.quickNotes = state.quickNotes.map((note) =>
			note.id === noteId ? { ...note, done: !note.done } : note
		);
		persistQuickNotes();
	};

	const showOlderQuickNotes = () => {
		state.quickNotePage += 1;
	};

	const showNewerQuickNotes = () => {
		state.quickNotePage = Math.max(0, state.quickNotePage - 1);
	};

	return {
		loadQuickNotes,
		submitQuickNote,
		removeQuickNote,
		toggleQuickNoteDone,
		showOlderQuickNotes,
		showNewerQuickNotes
	};
}
