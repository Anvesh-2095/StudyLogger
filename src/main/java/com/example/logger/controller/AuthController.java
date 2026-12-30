package com.example.logger.controller;

import com.example.logger.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class AuthController
{
	private final UserService userService;

	@GetMapping("/login")
	public String loginPage() { return "login";	}

	@GetMapping("/signup")
	public String signupPage() { return "signup"; }

	@PostMapping("/signup")
	public String signup(@RequestParam String username, @RequestParam String password, @RequestParam String displayName, Model model)
	{
		try
		{
			userService.register(username, password, displayName);
			return "redirect:/login?registered";
		}
		catch (IllegalArgumentException e)
		{
			model.addAttribute("error", e.getMessage());
			// Add the entered values back to the model so they can be displayed in the form
			model.addAllAttributes(Map.of("username", username, "displayName", displayName));
			return "signup";
		}
	}
}
