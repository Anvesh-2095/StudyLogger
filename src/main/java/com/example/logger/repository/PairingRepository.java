package com.example.logger.repository;

import com.example.logger.model.Pairing;
import com.example.logger.model.PairingStatus;
import com.example.logger.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PairingRepository extends JpaRepository<Pairing, Long>
{
	boolean existsByInviteCode(String inviteCode);

	@Query("select p from Pairing p where p.requester = :user or p.partner = :user")
	Optional<Pairing> findByUser(@Param("user") User user);

	Optional<Pairing> findByInviteCode(String inviteCode);

	Optional<Pairing> findByRequester(User requester);

	Optional<Pairing> findByRequesterAndStatus(User user, PairingStatus pairingStatus);
}
