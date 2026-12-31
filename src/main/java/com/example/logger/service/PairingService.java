package com.example.logger.service;

import com.example.logger.model.Pairing;
import com.example.logger.model.PairingStatus;
import com.example.logger.model.User;
import com.example.logger.repository.PairingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PairingService
{
	private final PairingRepository pairingRepository;

	private static final SecureRandom sr = new SecureRandom();

	public Pairing createInvite(User user)
	{
		Optional<Pairing> existingPairing = pairingRepository.findByUser(user);
		if (existingPairing.isPresent())
		{
			if (existingPairing.get().getStatus() == PairingStatus.PENDING)
				return existingPairing.get();
			throw new IllegalStateException("You are already paired");
		}

		Pairing pairing = new Pairing();
		pairing.setRequester(user);
		pairing.setStatus(PairingStatus.PENDING);
		pairing.setInviteCode(generateCode());

		return pairingRepository.save(pairing);
	}

	@Transactional
	public Pairing acceptInvite(User user, String inviteCode)
	{
		inviteCode = inviteCode.trim().toUpperCase();
		Optional<Pairing> pairing = pairingRepository.findByInviteCode(inviteCode);

		if (pairing.isEmpty() || pairing.get().getStatus() != PairingStatus.PENDING)
			throw new IllegalArgumentException("Invalid Code");

		if (pairing.get().getRequester().getId().equals(user.getId()))
			throw new IllegalArgumentException("Cannot pair with yourself");

		Optional<Pairing> temp = pairingRepository.findByUser(user);
		if (temp.isPresent() && temp.get().getStatus() == PairingStatus.ACCEPTED)
			throw new IllegalStateException("Already paired");

		temp = pairingRepository.findByUser(pairing.get().getRequester());
		if (temp.isPresent() && temp.get().getStatus() == PairingStatus.ACCEPTED)
			throw new IllegalStateException("Already paired");

		pairing.get().setPartner(user);
		pairing.get().setInviteCode(null);
		pairing.get().setStatus(PairingStatus.ACCEPTED);
		pairingRepository.save(pairing.get());

		Optional<Pairing> userPairing = pairingRepository.findByRequester(user);
		userPairing.ifPresent(pairingRepository::delete);

		return pairing.get();
	}

	public Optional<User> getPartner(User user)
	{
		Optional<Pairing> pairing = pairingRepository.findByUser(user);
		if (pairing.isEmpty() || pairing.get().getStatus() == PairingStatus.PENDING)
			return Optional.empty();

		if (pairing.get().getRequester().getId().equals(user.getId()))
			return Optional.ofNullable(pairing.get().getPartner());
		return Optional.of(pairing.get().getRequester());
	}

	public void unpair(User user)
	{
		Optional<Pairing> pairing = pairingRepository.findByUser(user);
		if (pairing.isEmpty())
			throw new IllegalStateException("You do not have a pairing");
//			or we can fail silently so you will not know if you have a pairing or not, but this is of no use as user cannot enter a new username, so telling them there is no pair is better
		// but for idempotency, we could have left throwing exception

		pairingRepository.delete(pairing.get());
	}

	private String generateCode()
	{
		StringBuilder sb;
		String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
		while (true)
		{
			sb = new StringBuilder();
			for (int i = 0; i < 6; i++)
			{
				sb.append(chars.charAt(sr.nextInt(0, chars.length())));
			}

			if (!pairingRepository.existsByInviteCode(sb.toString()))
				return sb.toString();
		}
	}

	public Optional<Pairing> getPendingInvite(User user)
	{
		return pairingRepository.findByRequesterAndStatus(user, PairingStatus.PENDING);
	}

}
