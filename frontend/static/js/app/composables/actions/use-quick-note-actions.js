import { QUICK_NOTE_CHARACTER_LIMIT, QUICK_NOTE_PAGE_SIZE } from "../../core/constants.js";

const QUICK_NOTES_STORAGE_PREFIX = "medical-manager:quick-notes";

export function useQuickNoteActions(state, { isProfessional }) {
	function quickNoteUsername() {
		if (state.me && state.me.username) {
			return state.me.username;
		}
		return "anonymous";
	}

	function storageKey() {
		return `${QUICK_NOTES_STORAGE_PREFIX}:${quickNoteUsername()}`;
	}

	function resetQuickNotes() {
		state.quickNotes = [];
		state.quickNotePage = 0;
	}

	function persistQuickNotes() {
		if (!isProfessional()) {
			return;
		}
		localStorage.setItem(storageKey(), JSON.stringify(state.quickNotes));
	}

	function storedQuickNotes() {
		const storedValue = localStorage.getItem(storageKey()) || "[]";
		const storedNotes = JSON.parse(storedValue);
		if (Array.isArray(storedNotes)) {
			return storedNotes;
		}
		return [];
	}

	function loadQuickNotes() {
		if (!isProfessional()) {
			resetQuickNotes();
			return;
		}

		try {
			state.quickNotes = storedQuickNotes();
		} catch {
			state.quickNotes = [];
		}

		state.quickNotePage = 0;
	}

	function createQuickNoteId() {
		const randomNumber = Math.floor(Math.random() * 1000000);
		return `${Date.now()}-${randomNumber}`;
	}

	function quickNoteContent() {
		return state.quickNoteForm.content
			.trim()
			.slice(0, QUICK_NOTE_CHARACTER_LIMIT);
	}

	function createQuickNote(content) {
		return {
			id: createQuickNoteId(),
			content,
			createdAt: new Date().toISOString(),
			done: false
		};
	}

	function submitQuickNote() {
		const content = quickNoteContent();
		if (!content) {
			return;
		}

		state.quickNotes.unshift(createQuickNote(content));
		state.quickNoteForm.content = "";
		state.quickNotePage = 0;
		persistQuickNotes();
	}

	function notesWithoutDeletedItem(noteId) {
		const remainingNotes = [];
		for (const note of state.quickNotes) {
			if (note.id !== noteId) {
				remainingNotes.push(note);
			}
		}
		return remainingNotes;
	}

	function fixQuickNotePageAfterRemove() {
		const firstItemOfPage = state.quickNotePage * QUICK_NOTE_PAGE_SIZE;
		if (state.quickNotePage > 0 && firstItemOfPage >= state.quickNotes.length) {
			state.quickNotePage -= 1;
		}
	}

	function removeQuickNote(noteId) {
		state.quickNotes = notesWithoutDeletedItem(noteId);
		fixQuickNotePageAfterRemove();
		persistQuickNotes();
	}

	function toggleQuickNoteAsDone(noteId) {
		for (const note of state.quickNotes) {
			if (note.id === noteId) {
				note.done = !note.done;
				break;
			}
		}
		persistQuickNotes();
	}

	function showOlderQuickNotes() {
		state.quickNotePage += 1;
	}

	function showNewerQuickNotes() {
		if (state.quickNotePage > 0) {
			state.quickNotePage -= 1;
		}
	}

	return {
		loadQuickNotes,
		submitQuickNote,
		removeQuickNote,
		toggleQuickNoteAsDone,
		showOlderQuickNotes,
		showNewerQuickNotes
	};
}
