package com.example.logger.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController
{
	@GetMapping("/")
	public String homePage() { return "redirect:/dashboard"; }

	@GetMapping("/dashboard")
	public String dashboardPage() { return "dashboard"; }
}
