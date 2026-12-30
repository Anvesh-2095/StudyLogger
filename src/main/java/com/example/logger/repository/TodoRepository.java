package com.example.logger.repository;

import com.example.logger.model.Todo;
import com.example.logger.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TodoRepository extends JpaRepository<Todo, Long>
{
	// Open first, then by due date (NULLs last in Postgres ASC), then oldest first
	List<Todo> findAllByUserOrderByDoneAscDueDateAscCreatedAtAsc(User user);
}
