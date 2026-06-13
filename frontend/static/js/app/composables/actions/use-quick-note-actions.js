import { QUICK_NOTE_CHARACTER_LIMIT, QUICK_NOTE_PAGE_SIZE } from "../../core/constants.js";
import {
	createQuickNote,
	deleteQuickNote,
	getQuickNotesPage,
	updateQuickNoteDone
} from "../../services/api.js";

function pageResponse(page) {
	if (page && page.content) {
		return page.content;
	}
	return [];
}

export function useQuickNoteActions(state, { isProfessional }) {
	function resetQuickNotes() {
		state.quickNotes = [];
		state.quickNotePage = 0;
	}

	async function loadQuickNotes() {
		if (!isProfessional()) {
			resetQuickNotes();
			return;
		}

		try {
			state.quickNotes = pageResponse(await getQuickNotesPage({ size: 100 }));
		} catch (error) {
			state.quickNotes = [];
			state.actionError = error.message;
		}

		state.quickNotePage = 0;
	}

	function quickNoteContent() {
		return state.quickNoteForm.content
			.trim()
			.slice(0, QUICK_NOTE_CHARACTER_LIMIT);
	}

	async function submitQuickNote() {
		const content = quickNoteContent();
		if (!content) {
			return;
		}

		try {
			const note = await createQuickNote({ content });
			state.quickNotes.unshift(note);
			state.quickNoteForm.content = "";
			state.quickNotePage = 0;
		} catch (error) {
			state.actionError = error.message;
		}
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

	async function removeQuickNote(noteId) {
		try {
			await deleteQuickNote(noteId);
			state.quickNotes = notesWithoutDeletedItem(noteId);
			fixQuickNotePageAfterRemove();
		} catch (error) {
			state.actionError = error.message;
		}
	}

	async function setQuickNoteAsDone(noteId) {
		let currentNote = null;
		for (const note of state.quickNotes) {
			if (note.id === noteId) {
				currentNote = note;
				break;
			}
		}

		if (!currentNote) {
			return;
		}

		try {
			const updatedNote = await updateQuickNoteDone(noteId, { done: !currentNote.done });
			currentNote.done = updatedNote.done;
		} catch (error) {
			state.actionError = error.message;
		}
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
		setQuickNoteAsDone,
		showOlderQuickNotes,
		showNewerQuickNotes
	};
}
