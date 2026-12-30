package com.example.logger.service;

import com.example.logger.model.Target;
import com.example.logger.model.User;
import com.example.logger.repository.TargetRepository;
import com.example.logger.util.AppTime;
import com.example.logger.util.TextUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TargetService
{
	private final TargetRepository targetRepository;

	public Target addTarget(User user, String title, String description , LocalDate dueDate)
	{
		if (title == null || title.isBlank())
			throw new IllegalArgumentException("Title cannot be empty");

		Target target = new Target();
		target.setTitle(TextUtils.blankToNull(title));
		target.setUser(user);
		target.setDueDate(dueDate);
		target.setDescription(TextUtils.blankToNull(description));

		return targetRepository.save(target);
	}

	public List<Target> getTargets(User user)
	{
		return targetRepository.findAllByUserOrderByCompletedAscDueDateAsc(user);
	}

	public void toggleComplete(User user, Long targetId)
	{
		Target target = targetRepository.findById(targetId)
								.orElseThrow(() -> new IllegalArgumentException("no such target id"));

		if (!target.getUser().getId().equals(user.getId()))
			throw new IllegalArgumentException("Task must be yours");

		if (target.isCompleted())
		{
			target.setCompleted(false);
			target.setCompletedAt(null);
		}
		else
		{
			target.setCompleted(true);
			target.setCompletedAt(AppTime.now());
		}

		targetRepository.save(target);
	}
}
