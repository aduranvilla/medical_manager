import { PAGES, ROUTES } from "./constants.js";

const PATIENT_HISTORY_PATTERN = /^\/pacientes\/(\d+)\/historial$/;

export function patientHistoryPath(patientId) {
	return `/pacientes/${patientId}/historial`;
}

export function getPatientHistoryId(pathname = window.location.pathname) {
	const match = pathname.match(PATIENT_HISTORY_PATTERN);
	if (match) {
		return Number(match[1]);
	}
	return null;
}

export function getPageFromPath(pathname = window.location.pathname) {
	if (PATIENT_HISTORY_PATTERN.test(pathname)) {
		return PAGES.patientHistory;
	}

	for (const pageKey in ROUTES) {
		if (ROUTES[pageKey] === pathname) {
			return PAGES[pageKey];
		}
	}

	return PAGES.dashboard;
}
