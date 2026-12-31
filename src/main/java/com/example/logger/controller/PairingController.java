package com.example.logger.controller;

import com.example.logger.model.User;
import com.example.logger.service.*;
import com.example.logger.util.AppTime;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Map;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class PairingController
{
	private final PairingService pairingService;
	private final UserService userService;
	private final StudyLogService studyLogService;
	private final TargetService targetService;
	private final TodoService todoService;

	@GetMapping("/partner")
	public String partnerPage(Principal principal, Model model)
	{
		User user = userService.getByUsername(principal.getName());
		Optional<User> partner = pairingService.getPartner(user);
		model.addAttribute("today", AppTime.today()); // for overdue badges (IST, not server time)

		if (partner.isPresent())
		{
			model.addAllAttributes(Map.of("partner", partner.get(),
					"logs", studyLogService.getRecentLogs(partner.get(), 30),
					"targets", targetService.getTargets(partner.get()),
					"todos", todoService.getTodos(partner.get())
					)
			);
		}
		else
		{
			model.addAttribute("pendingInvite", pairingService.getPendingInvite(user).orElse(null));
		}
		return "partner";
	}

	@PostMapping("/partner/invite")
	public String createInvite(Principal principal, RedirectAttributes redirectAttributes)
	{
		User user = userService.getByUsername(principal.getName());
		try
		{
			pairingService.createInvite(user);
		}
		catch (IllegalArgumentException | IllegalStateException e)
		{
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		catch (DataIntegrityViolationException e)
		{
			// Two inserts raced (e.g. double-click); the GET will show whichever invite was saved
			redirectAttributes.addFlashAttribute("error", "Couldn't create an invite, please try again.");
		}
		return "redirect:/partner";
	}

	@PostMapping("/partner/accept")
	public String acceptInvite(@RequestParam String code, Principal principal, RedirectAttributes redirectAttributes)
	{
		User user = userService.getByUsername(principal.getName());
		try
		{
			pairingService.acceptInvite(user, code);
			redirectAttributes.addFlashAttribute("success", "You're now paired!");
		}
		catch (IllegalArgumentException | IllegalStateException e)
		{
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		catch (ObjectOptimisticLockingFailureException e)
		{
			// Technical Hibernate message; show a human one instead
			redirectAttributes.addFlashAttribute("error", "That code was just used. Ask for a new one.");
		}
		return "redirect:/partner";
	}

	@PostMapping("/partner/unpair")
	public String unpair(Principal principal, RedirectAttributes redirectAttributes)
	{
		User user = userService.getByUsername(principal.getName());
		try
		{
			pairingService.unpair(user);
		}
		catch (IllegalArgumentException | IllegalStateException e)
		{
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/partner";
	}
}
