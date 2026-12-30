package com.example.logger.repository;

import com.example.logger.model.Pairing;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PairingRepository extends JpaRepository<Pairing, Long>
{
}
