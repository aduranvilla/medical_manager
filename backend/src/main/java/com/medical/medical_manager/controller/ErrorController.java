package com.medical.medical_manager.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class ErrorController implements org.springframework.boot.web.servlet.error.ErrorController {

	@RequestMapping("/error")
	public String error(HttpServletRequest request, Model model) {
		int statusCode = getStatusCode(request);

		model.addAttribute("statusCode", statusCode);
		model.addAttribute("errorTitle", getErrorTitle(statusCode));
		model.addAttribute("errorMessage", getErrorMessage(statusCode));
		boolean showLoginLink = false;
		if (statusCode == HttpStatus.UNAUTHORIZED.value()) {
			showLoginLink = true;
		}
		if (statusCode == HttpStatus.FORBIDDEN.value()) {
			showLoginLink = true;
		}
		model.addAttribute("showLoginLink", showLoginLink);

		return "error";
	}

	private int getStatusCode(HttpServletRequest request) {
		Object statusCode = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
		if (statusCode instanceof Integer) {
			return (Integer) statusCode;
		}
		return HttpStatus.INTERNAL_SERVER_ERROR.value();
	}

	private String getErrorTitle(int statusCode) {
		if (statusCode == HttpStatus.NOT_FOUND.value()) {
			return "Página no encontrada";
		}
		if (statusCode == HttpStatus.FORBIDDEN.value()) {
			return "Acceso no permitido";
		}
		if (statusCode == HttpStatus.UNAUTHORIZED.value()) {
			return "Sesión requerida";
		}
		return "No se pudo completar la solicitud";
	}

	private String getErrorMessage(int statusCode) {
		if (statusCode == HttpStatus.NOT_FOUND.value()) {
			return "La dirección que has solicitado no existe o ya no está disponible.";
		}
		if (statusCode == HttpStatus.FORBIDDEN.value()) {
			return "No tienes permisos para acceder a esta sección.";
		}
		if (statusCode == HttpStatus.UNAUTHORIZED.value()) {
			return "Inicia sesión para continuar usando el portal.";
		}
		return "Se ha producido un error inesperado. Inténtalo de nuevo en unos minutos.";
	}
}
