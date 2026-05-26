import { defineConfig } from "vite";

export default defineConfig({
	build: {
		lib: {
			entry: "static/js/app/main.js",
			name: "MedicalManagerPortal",
			formats: ["es"],
			fileName: () => "portal.js"
		},
		outDir: "dist",
		emptyOutDir: true
	}
});
