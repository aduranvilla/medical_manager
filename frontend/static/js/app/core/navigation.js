import { PAGES, ROUTES } from "./constants.js";

export function getPageFromPath(pathname = window.location.pathname) {
	for (const pageKey in ROUTES) {
		if (ROUTES[pageKey] === pathname) {
			return PAGES[pageKey];
		}
	}

	return PAGES.dashboard;
}
