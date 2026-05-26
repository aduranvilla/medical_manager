import { defineConfig } from "vitest/config";

export default defineConfig({
	test: {
		environment: "jsdom",
		globals: true,
		coverage: {
			provider: "v8",
			reporter: ["text", "html"],
			include: ["static/js/app/**/*.js"],
			exclude: ["static/js/app/main.js"]
		}
	}
});
