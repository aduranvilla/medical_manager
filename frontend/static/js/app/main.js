import { createApp } from "vue";
import AppointmentCalendar from "./components/AppointmentCalendar.vue";
import EmptyState from "./components/EmptyState.vue";
import FeedbackMessage from "./components/FeedbackMessage.vue";
import MoreResultsButton from "./components/MoreResultsButton.vue";
import PageBackButton from "./components/PageBackButton.vue";
import PortalButton from "./components/PortalButton.vue";
import PortalInputText from "./components/PortalInputText.vue";
import PortalApp from "./PortalApp.vue";

export function createPortalApp({ primeVue = window.primevue } = {}) {
	const app = createApp(PortalApp);

	if (primeVue?.config?.default) {
		app.use(primeVue.config.default, { unstyled: true });
	}

	app.component("AppointmentCalendar", AppointmentCalendar);
	app.component("EmptyState", EmptyState);
	app.component("FeedbackMessage", FeedbackMessage);
	app.component("MoreResultsButton", MoreResultsButton);
	app.component("PageBackButton", PageBackButton);
	app.component("p-button", PortalButton);
	app.component("p-input-text", PortalInputText);

	return app;
}

if (document.querySelector("#app")) {
	createPortalApp().mount("#app");
}
