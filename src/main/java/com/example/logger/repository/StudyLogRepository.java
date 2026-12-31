package com.example.logger.repository;

import com.example.logger.model.StudyLog;
import com.example.logger.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudyLogRepository extends JpaRepository<StudyLog, Long>
{
	List<StudyLog> findByUserAndDateBetweenOrderByDateDesc(User user, LocalDate startDate, LocalDate endDate);

	// Every distinct day this user logged something, newest first (used for the streak)
	@Query("select distinct l.date from StudyLog l where l.user = :user and l.date <= :today order by l.date desc")
	List<LocalDate> findDistinctDatesUpTo(@Param("user") User user, @Param("today") LocalDate today);

	Optional<StudyLog> findById(Long id);
}
