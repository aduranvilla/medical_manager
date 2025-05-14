package com.medical.medical_manager;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MedicalManagerWebController {

	@GetMapping("/")
	public String main(Model model) {
		return "main";
	}

}