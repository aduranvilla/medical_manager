import { beforeAll, describe, expect, test } from "vitest";

const apiBase = process.env.FRONTEND_API_BASE;
const username = process.env.FRONTEND_TEST_USERNAME || "admin";
const password = process.env.FRONTEND_TEST_PASSWORD || "admin";

function describeWithRealApi(name, suite) {
	if (!apiBase) {
		describe.skip(name, suite);
		return;
	}
	describe(name, suite);
}

function setCookieHeader(response) {
	if (typeof response.headers.getSetCookie === "function") {
		return response.headers.getSetCookie().join(", ");
	}
	return response.headers.get("set-cookie") || "";
}

function cookieFromSetCookieHeader(setCookie, name) {
	const match = setCookie.match(new RegExp(`(?:^|,\\s*)(${name}=[^;,]+)`));
	if (match) {
		return match[1];
	}
	return null;
}

function cookieHeader(...cookies) {
	return cookies.filter(Boolean).join("; ");
}

async function loginAndCaptureSessionCookie() {
	const loginUrl = new URL("/login", apiBase);
	const loginPageResponse = await fetch(loginUrl);
	const loginPage = await loginPageResponse.text();
	const csrfToken = loginPage.match(/name="_csrf"\s+value="([^"]+)"/)?.[1];
	const loginPageCookies = setCookieHeader(loginPageResponse);
	const xsrfCookie = cookieFromSetCookieHeader(loginPageCookies, "XSRF-TOKEN");
	const loginSessionCookie = cookieFromSetCookieHeader(loginPageCookies, "JSESSIONID");
	if (!csrfToken || !xsrfCookie) {
		throw new Error("No se ha recibido el token CSRF al abrir el login");
	}

	const response = await fetch(loginUrl, {
		method: "POST",
		redirect: "manual",
		headers: {
			"Content-Type": "application/x-www-form-urlencoded",
			Cookie: cookieHeader(loginSessionCookie, xsrfCookie)
		},
		body: new URLSearchParams({ username, password, _csrf: csrfToken })
	});
	const setCookie = setCookieHeader(response);
	const sessionCookie = cookieFromSetCookieHeader(setCookie, "JSESSIONID") || loginSessionCookie;
	const authenticatedXsrfCookie = cookieFromSetCookieHeader(setCookie, "XSRF-TOKEN") || xsrfCookie;
	if (!sessionCookie) {
		throw new Error("No se ha recibido la cookie de sesión al iniciar sesión en la API real");
	}
	return cookieHeader(sessionCookie, authenticatedXsrfCookie);
}

describeWithRealApi("portal API service integration tests", () => {
	let service;

	beforeAll(async () => {
		const sessionCookie = await loginAndCaptureSessionCookie();
		const nativeFetch = globalThis.fetch;
		globalThis.fetch = (input, options = {}) => nativeFetch(input, {
			...options,
			headers: {
				...(options.headers || {}),
				Cookie: sessionCookie,
				"X-XSRF-TOKEN": sessionCookie.match(/XSRF-TOKEN=([^;]+)/)?.[1] || ""
			}
		});
		service = await import("../../static/js/app/services/api.js");
		service.setApiBase(new URL("/api/v1", apiBase).toString().replace(/\/$/, ""));
	});

	test("shouldFetchAuthenticatedUserFromRealRestApi", async () => {
		const me = await service.getMe();

		expect(me.username).toBe(username);
		expect(me.role).toBeTruthy();
	});

	test("shouldFetchAdminUsersFromRealRestApi", async () => {
		const usersPage = await service.getAdminUsersPage();

		expect(usersPage.content).toEqual(expect.arrayContaining([
			expect.objectContaining({ username })
		]));
	});
});
