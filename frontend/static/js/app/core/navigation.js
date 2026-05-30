import { PAGES, ROUTES } from "./constants.js";

export function getPageFromPath(pathname = window.location.pathname) {
	const route = Object.entries(ROUTES).find(([_page, path]) => path === pathname);
	return route ? PAGES[route[0]] : PAGES.dashboard;
}
