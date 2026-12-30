package com.example.logger.repository;

import com.example.logger.model.Target;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TargetRepository extends JpaRepository<Target, Long>
{
}
