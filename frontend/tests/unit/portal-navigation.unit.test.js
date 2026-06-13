import { describe, expect, test } from "vitest";
import { PAGES } from "../../static/js/app/core/constants.js";
import {
	getPageFromPath,
	getPatientHistoryId,
	patientHistoryPath
} from "../../static/js/app/core/navigation.js";

describe("portal navigation unit tests", () => {
	test("shouldBuildAndDetectPatientHistoryRoutes", () => {
		expect(patientHistoryPath(42)).toBe("/pacientes/42/historial");
		expect(getPageFromPath("/pacientes/42/historial")).toBe(PAGES.patientHistory);
		expect(getPatientHistoryId("/pacientes/42/historial")).toBe(42);
	});

	test("shouldIgnoreInvalidPatientHistoryRoutes", () => {
		expect(getPageFromPath("/pacientes/abc/historial")).toBe(PAGES.dashboard);
		expect(getPatientHistoryId("/pacientes/abc/historial")).toBeNull();
		expect(getPatientHistoryId("/pacientes/42")).toBeNull();
	});
});
