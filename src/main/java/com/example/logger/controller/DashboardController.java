package com.example.logger.controller;

import com.example.logger.model.User;
import com.example.logger.service.PairingService;
import com.example.logger.service.StatsService;
import com.example.logger.service.UserService;
import com.example.logger.util.AppTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.IntStream;

@Controller
@RequiredArgsConstructor
public class DashboardController
{
	private final UserService userService;
	private final PairingService pairingService;
	private final StatsService statsService;

	@GetMapping("/")
	public String homePage() { return "redirect:/dashboard"; }

	@GetMapping("/dashboard")
	public String dashboardPage(Principal principal, Model model)
	{
		User user = userService.getByUsername(principal.getName());
		Optional<User> partner = pairingService.getPartner(user);

		LocalDate today = AppTime.today();

		model.addAttribute("me", statsService.statsFor(user));
		model.addAttribute("partner", partner.map(statsService::statsFor).orElse(null));
		model.addAttribute("weekLabels", IntStream.rangeClosed(0, 6)
												 .mapToObj(i -> i == 6 ? "Today"
																  : today.minusDays(6 - i).getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
												 ).toList());
		return "dashboard";
	}
}
