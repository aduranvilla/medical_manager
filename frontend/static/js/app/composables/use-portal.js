import { inject } from "vue";

export function usePortal() {
	return inject("portal");
}
