import { beforeEach, describe, expect, test, vi } from "vitest";

async function loadService() {
	vi.resetModules();
	return import("../../static/js/app/services/portal-api-service.js");
}

describe("portal API service unit tests", () => {
	beforeEach(() => {
		vi.restoreAllMocks();
	});

	test("shouldUseDefaultApiBaseWhenNoCustomBaseIsConfigured", async () => {
		const service = await loadService();
		const fetchMock = vi.spyOn(globalThis, "fetch").mockResolvedValue(jsonResponse({
			username: "patient",
			role: "PATIENT"
		}));

		await service.getMe();

		expect(fetchMock).toHaveBeenCalledWith("/api/v1/users/me", expect.objectContaining({
			method: "GET",
			credentials: "same-origin"
		}));
	});

	test("shouldUseConfiguredApiBaseAndKeepPaginationMetadata", async () => {
		const service = await loadService();
		const appointmentsPage = {
			content: [{ id: 1, reason: "Revision" }],
			page: 0,
			size: 20,
			totalElements: 1,
			totalPages: 1,
			first: true,
			last: true
		};
		const fetchMock = vi.spyOn(globalThis, "fetch").mockResolvedValue(jsonResponse({
			...appointmentsPage
		}));

		service.setApiBase("http://localhost:8080/api/v1");
		const result = await service.getAppointmentsPage({ patientId: 10 });

		expect(result).toEqual(appointmentsPage);
		expect(fetchMock).toHaveBeenCalledWith("http://localhost:8080/api/v1/appointments?patientId=10", expect.any(Object));
	});

	test("shouldRequestAllAppointmentSlotsForTheSelectedDay", async () => {
		const service = await loadService();
		const fetchMock = vi.spyOn(globalThis, "fetch").mockResolvedValue(jsonResponse({
			content: ["08:00", "19:45"]
		}));

		await service.getAppointmentAvailableSlotsPage({
			professionalId: 20,
			date: "2026-06-01"
		});

		expect(fetchMock).toHaveBeenCalledWith("/api/v1/appointment-slots?size=100&professionalId=20&date=2026-06-01", expect.any(Object));
	});

	test("shouldUploadMedicalReportAttachmentAsMultipartFormData", async () => {
		const service = await loadService();
		const fetchMock = vi.spyOn(globalThis, "fetch").mockResolvedValue(jsonResponse({
			id: 7,
			filename: "informe.pdf"
		}));
		const file = new File(["%PDF-1.4"], "informe.pdf", { type: "application/pdf" });

		await service.uploadMedicalReportAttachment(12, file);

		const [, options] = fetchMock.mock.calls[0];
		expect(fetchMock).toHaveBeenCalledWith("/api/v1/medical-reports/12/attachments", expect.objectContaining({
			method: "POST",
			headers: {},
			credentials: "same-origin"
		}));
		expect(options.body).toBeInstanceOf(FormData);
		expect(options.body.get("file")).toBe(file);
	});

	test("shouldThrowApiErrorMessageWhenResponseIsNotOk", async () => {
		const service = await loadService();
		vi.spyOn(globalThis, "fetch").mockResolvedValue(jsonResponse({
			message: "No autorizado"
		}, { status: 403 }));

		await expect(service.getAdminUsersPage()).rejects.toThrow("No autorizado");
	});
});

function jsonResponse(body, { status = 200 } = {}) {
	return new Response(JSON.stringify(body), {
		status,
		headers: {
			"Content-Type": "application/json"
		}
	});
}
