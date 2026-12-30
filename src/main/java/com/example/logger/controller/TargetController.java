package com.example.logger.controller;

import com.example.logger.model.Target;
import com.example.logger.model.User;
import com.example.logger.service.TargetService;
import com.example.logger.service.UserService;
import com.example.logger.util.AppTime;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class TargetController
{
	private final TargetService targetService;
	private final UserService userService;

	@GetMapping("/targets")
	public String targetsPage(Principal principal, Model model)
	{
		User user = userService.getByUsername(principal.getName());
		List<Target> targets = targetService.getTargets(user);

		model.addAttribute("targets", targets);
		model.addAttribute("today", AppTime.today());
		return "targets";
	}

	@PostMapping("/targets")
	public String addTarget(
			Principal principal,
			@RequestParam String title,
			@RequestParam(required = false) String description,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)LocalDate dueDate,
			RedirectAttributes redirectAttributes
			)
	{
		User user = userService.getByUsername(principal.getName());

		try
		{
			targetService.addTarget(user, title, description, dueDate);
			redirectAttributes.addFlashAttribute("success", "target created");
		}
		catch (IllegalArgumentException e)
		{
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/targets";
	}

	@PostMapping("/targets/{id}/toggle")
	public String toggle(
			Principal principal,
			@PathVariable Long id,
			RedirectAttributes redirectAttributes
	)
	{
		User user = userService.getByUsername(principal.getName());

		try
		{
			targetService.toggleComplete(user, id);
		}
		catch (IllegalArgumentException e)
		{
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/targets";
	}
}
