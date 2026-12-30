package com.example.logger.repository;

import com.example.logger.model.Target;
import com.example.logger.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TargetRepository extends JpaRepository<Target, Long>
{
	List<Target> findAllByUserOrderByCompletedAscDueDateAsc(User user);
}
