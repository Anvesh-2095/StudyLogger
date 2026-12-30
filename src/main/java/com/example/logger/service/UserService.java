package com.example.logger.service;

import com.example.logger.model.User;
import com.example.logger.repository.UserRepository;
import com.example.logger.util.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService
{
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public User register(String username, String password, String displayName)
	{
		List<String> usernameErrors = Validator.validUsername(username);
		if (!usernameErrors.isEmpty())
		{
			throw new IllegalArgumentException(String.join(", ", usernameErrors));
		}

		List<String> displayNameErrors = Validator.validateDisplayName(displayName);
		if (!displayNameErrors.isEmpty())
		{
			throw new IllegalArgumentException(String.join(", ", displayNameErrors));
		}

		List<String> passwordErrors = Validator.validatePassword(password);
		if (!passwordErrors.isEmpty())
		{
			throw new IllegalArgumentException(String.join(", ", passwordErrors));
		}

		username = username.trim().toLowerCase();
		if (userRepository.existsByUsername(username))
		{
			throw new IllegalArgumentException("Username already taken");
		}

		displayName = displayName.trim();

		User user = new User();
		user.setUsername(username);
		user.setPassword(passwordEncoder.encode(password));
		user.setDisplayName(displayName);
		return userRepository.save(user);
	}

	public User getByUsername(String username)
	{
		return userRepository.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("No such user: " + username));
	}
}