package com.example.logger.repository;

import com.example.logger.model.Target;
import com.example.logger.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TargetRepository extends JpaRepository<Target, Long>
{
	List<Target> findAllByUserOrderByCompletedAscDueDateAsc(User user);

	@Query("select t.completedAt from Target t where t.user = :user and t.completed = true")
	List<LocalDateTime> findCompletedTimes(@Param("user") User user);
}
