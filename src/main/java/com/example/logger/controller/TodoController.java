package com.example.logger.controller;

import com.example.logger.model.User;
import com.example.logger.service.TodoService;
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

@Controller
@RequiredArgsConstructor
public class TodoController
{
	private final TodoService todoService;
	private final UserService userService;

	@GetMapping("/todos")
	public String todosPage(Principal principal, Model model)
	{
		User user = userService.getByUsername(principal.getName());

		model.addAttribute("todos", todoService.getTodos(user));
		model.addAttribute("today", AppTime.today());
		return "todos";
	}

	@PostMapping("/todos")
	public String addTodo(
			Principal principal,
			@RequestParam String title,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
			RedirectAttributes redirectAttributes
			)
	{
		User user = userService.getByUsername(principal.getName());

		try
		{
			todoService.addTodo(user, title, dueDate);
		}
		catch (IllegalArgumentException e)
		{
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/todos";
	}

	@PostMapping("/todos/{id}/toggle")
	public String toggle(Principal principal, @PathVariable Long id, RedirectAttributes redirectAttributes)
	{
		User user = userService.getByUsername(principal.getName());

		try
		{
			todoService.toggleDone(user, id);
		}
		catch (IllegalArgumentException e)
		{
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/todos";
	}

	@PostMapping("/todos/{id}/delete") // @DeleteMapping
	public String delete(Principal principal, @PathVariable Long id, RedirectAttributes redirectAttributes)
	{
		User user = userService.getByUsername(principal.getName());

		try
		{
			todoService.deleteTodo(user, id);
		}
		catch (IllegalArgumentException e)
		{
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/todos";
	}
}
