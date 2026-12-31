package com.example.logger.service;

import com.example.logger.model.StudyLog;
import com.example.logger.model.User;
import com.example.logger.repository.StudyLogRepository;
import com.example.logger.util.AppTime;
import com.example.logger.util.TextUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudyLogService
{
	private final StudyLogRepository studyLogRepository;

	public StudyLog addLog(User user, LocalDate date, String subject, Integer minutes, Integer count, String unit, String notes)
	{
		StudyLog studyLog = new StudyLog();
		studyLog.setUser(user);
		applyFields(studyLog, date, subject, minutes, count, unit, notes);

		return studyLogRepository.save(studyLog);
	}

	public StudyLog updateLog(User user, Long logId, LocalDate date, String subject, Integer minutes, Integer count, String unit, String notes)
	{
		StudyLog studyLog = findOwned(user, logId);
		applyFields(studyLog, date, subject, minutes, count, unit, notes);

		return studyLogRepository.save(studyLog);
	}

	// For pre-filling the edit form
	public StudyLog getOwnedLog(User user, Long logId)
	{
		return findOwned(user, logId);
	}

	public List<StudyLog> getRecentLogs(User user, int days)
	{
		LocalDate today = AppTime.today();
		return studyLogRepository.findByUserAndDateBetweenOrderByDateDesc(
				user,
				today.minusDays(days - 1),
				today
		);
	}

	public void deleteLog(User user, Long logId)
	{
		studyLogRepository.delete(findOwned(user, logId));
	}

	// Same message for "doesn't exist" and "not yours", so ids can't be probed
	private StudyLog findOwned(User user, Long logId)
	{
		StudyLog studyLog = studyLogRepository.findById(logId)
										.orElseThrow(() -> new IllegalArgumentException("Log not found"));

		if (!studyLog.getUser().getId().equals(user.getId()))
			throw new IllegalArgumentException("Log not found");

		return studyLog;
	}

	// Shared by add and update, so both follow exactly the same rules
	private void applyFields(StudyLog studyLog, LocalDate date, String subject, Integer minutes, Integer count, String unit, String notes)
	{
		if (subject == null || subject.isBlank())
			throw new IllegalArgumentException("Subject cannot be empty");

		if (date != null && date.isAfter(AppTime.today()))
			throw new IllegalArgumentException("Date cannot be in the future");
		if (date == null)
			date = AppTime.today();

		if (minutes != null && minutes < 0)
			throw new IllegalArgumentException("Minutes cannot be negative");

		if (count != null && count < 0)
			throw new IllegalArgumentException("Count cannot be negative");

		studyLog.setSubject(TextUtils.blankToNull(subject));
		studyLog.setDate(date);
		studyLog.setMinutes(minutes);
		studyLog.setCount(count);
		studyLog.setUnit(TextUtils.blankToNull(unit));
		studyLog.setNotes(TextUtils.blankToNull(notes));
	}
}
