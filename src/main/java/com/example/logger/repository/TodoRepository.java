package com.example.logger.repository;

import com.example.logger.model.Todo;
import com.example.logger.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TodoRepository extends JpaRepository<Todo, Long>
{
	// Open first, then by due date (NULLs last in Postgres ASC), then oldest first
	List<Todo> findAllByUserOrderByDoneAscDueDateAscCreatedAtAsc(User user);

	@Query("select t.doneAt from Todo t where t.user = :user and t.done = true")
	List<LocalDateTime> findDoneTimes(@Param("user") User user);
}
