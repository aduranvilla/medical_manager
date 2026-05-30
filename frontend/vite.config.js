import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";

export default defineConfig({
	plugins: [vue()],
	define: {
		"process.env.NODE_ENV": JSON.stringify("production")
	},
	build: {
		lib: {
			entry: "static/js/app/main.js",
			name: "MedicalManagerPortal",
			formats: ["es"],
			fileName: () => "portal.js"
		},
		outDir: "static/js/app",
		emptyOutDir: false
	}
});
