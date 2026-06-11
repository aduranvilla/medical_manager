import { defineConfig } from "vitest/config";
import vue from "@vitejs/plugin-vue";

export default defineConfig({
	plugins: [vue()],
	test: {
		environment: "jsdom",
		globals: true,
		coverage: {
			provider: "v8",
			reporter: ["text", "html"],
			include: ["static/js/app/**/*.js", "static/js/app/**/*.vue"],
			exclude: ["static/js/app/main.js", "static/js/app/bundle.js"]
		}
	}
});
