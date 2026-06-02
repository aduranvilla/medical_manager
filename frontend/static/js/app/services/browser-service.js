export function redirectTo(url) {
	window.location.href = url;
}

export function scrollToBottom(selector) {
	const element = document.querySelector(selector);
	if (element) {
		element.scrollTop = element.scrollHeight;
	}
}
