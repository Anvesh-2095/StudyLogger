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

		StudyLog studyLog = new StudyLog();
		studyLog.setUser(user);
		studyLog.setSubject(TextUtils.blankToNull(subject));
		studyLog.setDate(date);
		studyLog.setMinutes(minutes);
		studyLog.setCount(count);
		studyLog.setUnit(TextUtils.blankToNull(unit));
		studyLog.setNotes(TextUtils.blankToNull(notes));

		return studyLogRepository.save(studyLog);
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
}
