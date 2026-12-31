package com.example.logger.controller;

import com.example.logger.model.StudyLog;
import com.example.logger.model.User;
import com.example.logger.service.StudyLogService;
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
public class StudyLogController
{
	private final StudyLogService studyLogService;
	private final UserService userService;

	@GetMapping("/logs")
	public String logsPage(Principal principal, Model model)
	{
		User user = userService.getByUsername(principal.getName()); // handled by user service
		List<StudyLog> logs = studyLogService.getRecentLogs(user, 30);

		// Everything the template needs goes into the model; the return value is only the template name
		model.addAttribute("logs", logs);
		model.addAttribute("today", AppTime.today()); // default value for the date input
		return "logs";
	}

	@PostMapping("/logs")
	public String addLog(
			Principal principal,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
			@RequestParam String subject,
			@RequestParam(required = false) Integer minutes,
			@RequestParam(required = false) Integer count,
			@RequestParam(required = false) String unit,
			@RequestParam(required = false) String notes,
			RedirectAttributes redirectAttributes
			)
	{
		User user = userService.getByUsername(principal.getName());
		try
		{
			studyLogService.addLog(user, date, subject, minutes, count, unit, notes);
			redirectAttributes.addFlashAttribute("success", "Logged!");
		}
		catch (IllegalArgumentException e)
		{
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		// Post/Redirect/Get: refreshing the page repeats this GET, not the POST
		return "redirect:/logs";
	}

	@PostMapping("/logs/{id}/delete")
	public String deleteLog(Principal principal, @PathVariable Long id, RedirectAttributes redirectAttributes)
	{
		User user = userService.getByUsername(principal.getName());
		try
		{
			studyLogService.deleteLog(user, id);
			redirectAttributes.addFlashAttribute("success", "Log deleted");
		}
		catch (IllegalArgumentException e)
		{
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/logs";
	}

	@GetMapping("/logs/{id}/edit")
	public String editPage(Principal principal, @PathVariable Long id, Model model, RedirectAttributes redirectAttributes)
	{
		User user = userService.getByUsername(principal.getName());
		try
		{
			model.addAttribute("log", studyLogService.getOwnedLog(user, id));
			model.addAttribute("today", AppTime.today());
			return "log-edit";
		}
		catch (IllegalArgumentException e)
		{
			// Not yours / doesn't exist: back to the list with a message instead of a 500 page
			redirectAttributes.addFlashAttribute("error", e.getMessage());
			return "redirect:/logs";
		}
	}

	@PostMapping("/logs/{id}/edit")
	public String editLog(
			Principal principal,
			@PathVariable Long id,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
			@RequestParam String subject,
			@RequestParam(required = false) Integer minutes,
			@RequestParam(required = false) Integer count,
			@RequestParam(required = false) String unit,
			@RequestParam(required = false) String notes,
			RedirectAttributes redirectAttributes
			)
	{
		User user = userService.getByUsername(principal.getName());
		try
		{
			studyLogService.updateLog(user, id, date, subject, minutes, count, unit, notes);
			redirectAttributes.addFlashAttribute("success", "Log updated");
			return "redirect:/logs";
		}
		catch (IllegalArgumentException e)
		{
			// Stay on the edit page so the user can fix the problem
			redirectAttributes.addFlashAttribute("error", e.getMessage());
			return "redirect:/logs/" + id + "/edit";
		}
	}
}
