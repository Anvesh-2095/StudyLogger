package com.example.logger.service;

import com.example.logger.dto.UserStats;
import com.example.logger.model.StudyLog;
import com.example.logger.model.User;
import com.example.logger.repository.StudyLogRepository;
import com.example.logger.repository.TargetRepository;
import com.example.logger.repository.TodoRepository;
import com.example.logger.util.AppTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StatsService
{
	private final StudyLogRepository studyLogRepository;
	private final TodoRepository todoRepository;
	private final TargetRepository targetRepository;

	public Map<LocalDate, Integer> minutesPerDay(User user, int days)
	{
		LocalDate today = AppTime.today();
		LocalDate from = today.minusDays(days - 1);
		List<StudyLog> logs = studyLogRepository.findByUserAndDateBetweenOrderByDateDesc(user, from, today);

		// Pre-fill every day with 0 so days without logs still show up in the chart
		Map<LocalDate, Integer> result = new LinkedHashMap<>();
		for (LocalDate d = from; !d.isAfter(today); d = d.plusDays(1))
			result.put(d, 0);

		// merge: if the date has a value, combine with Integer::sum; else insert
		for (StudyLog log : logs)
		{
			int minutes = log.getMinutes() == null ? 0 : log.getMinutes();
			result.merge(log.getDate(), minutes, Integer::sum);
		}

		return result;
	}

	public Map<String, Integer> minutesPerSubject(User user, int days)
	{
		LocalDate today = AppTime.today();
		LocalDate from = today.minusDays(days - 1);
		List<StudyLog> logs = studyLogRepository.findByUserAndDateBetweenOrderByDateDesc(user, from, today);

		Map<String, Integer> result = new LinkedHashMap<>();

		for (StudyLog log : logs)
		{
			String subject = log.getSubject();
			if (!result.containsKey(subject))
				result.put(subject, 0);
			int minutes = log.getMinutes() == null ? 0 : log.getMinutes();
			result.merge(subject, minutes, Integer::sum);
		}

		return result;
	}

	public int currentStreak(User user)
	{
		LocalDate today = AppTime.today();
		List<LocalDate> taskDays = studyLogRepository.findDistinctDatesUpTo(user, today);
		List<LocalDateTime> todoDays = todoRepository.findDoneTimes(user);
		List<LocalDateTime> targetDays = targetRepository.findCompletedTimes(user);

		TreeSet<LocalDate> active = new TreeSet<>(Comparator.reverseOrder());

		active.addAll(taskDays);
		for (LocalDateTime date: todoDays)
			active.add(date.toLocalDate());
		for (LocalDateTime date: targetDays)
			active.add(date.toLocalDate());

		// A backdated/odd timestamp in the future must not count
		active.removeIf(d -> d.isAfter(today));

		// Streak may end today, or yesterday if nothing is done yet today (day isn't over)
		LocalDate expected = today;
		if (!active.isEmpty() && !active.first().equals(today))
			expected = today.minusDays(1);

		// active is newest → oldest; count until the first missing day
		int streak = 0;
		for (LocalDate day : active)
		{
			if (!day.equals(expected))
				break;
			streak++;
			expected = expected.minusDays(1);
		}

		return streak;
	}

	// [0] = last 7 days (incl. today), [1] = the 7 days before that
	public int[] weekTotals(User user)
	{
		int previous = 0, current = 0;
		int i = 0;
		// minutesPerDay is oldest → newest, so the first 7 entries are the previous week
		for (int minutes : minutesPerDay(user, 14).values())
		{
			if (i < 7)
				previous += minutes;
			else
				current += minutes;
			i++;
		}
		return new int[] { current, previous };
	}

	public UserStats statsFor(User user)
	{
		int[] weeks = weekTotals(user);
		List<Integer> last7 = new ArrayList<>(minutesPerDay(user, 7).values());
		return new UserStats(user.getDisplayName(), weeks[0], weeks[1], currentStreak(user), last7, minutesPerSubject(user, 7));
	}
}
