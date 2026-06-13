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

async function loginAndCaptureSessionCookie() {
	const loginUrl = new URL("/login", apiBase);
	const response = await fetch(loginUrl, {
		method: "POST",
		redirect: "manual",
		headers: {
			"Content-Type": "application/x-www-form-urlencoded"
		},
		body: new URLSearchParams({ username, password })
	});
	const setCookie = response.headers.get("set-cookie");
	const sessionCookie = setCookie?.split(";")[0];
	if (!sessionCookie) {
		throw new Error("No se ha recibido la cookie de sesión al iniciar sesión en la API real");
	}
	return sessionCookie;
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
				Cookie: sessionCookie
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
