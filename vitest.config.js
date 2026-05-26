import { defineConfig } from "vitest/config";

export default defineConfig({
	test: {
		environment: "jsdom",
		globals: true,
		coverage: {
			provider: "v8",
			reporter: ["text", "html"],
			include: ["src/main/resources/static/js/app/**/*.js"],
			exclude: ["src/main/resources/static/js/app/main.js"]
		}
	}
});
