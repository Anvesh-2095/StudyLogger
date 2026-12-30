package com.example.logger.util;

import java.util.ArrayList;
import java.util.List;

public final class Validator
{
	private Validator() {}

	public static List<String> validatePassword(String password)
	{
		List<String> errors = new ArrayList<>();

		if (password == null || password.isEmpty())
		{
			errors.add("Password cannot be empty");
			return errors;
		}

		if (password.length() < 8)
		{
			errors.add("Password must be at least 8 characters long");
		}

		if (password.length() > 64)
		{
			errors.add("Password must not exceed 64 characters");
		}

		if (!password.matches(".*[A-Z].*"))
		{
			errors.add("Password must contain at least one uppercase letter");
		}

		if (!password.matches(".*[a-z].*"))
		{
			errors.add("Password must contain at least one lowercase letter");
		}

		if (!password.matches(".*\\d.*"))
		{
			errors.add("Password must contain at least one digit");
		}

		if (!password.matches(".*[^A-Za-z0-9].*"))
		{
			errors.add("Password must contain at least one special character");
		}

		return errors;
	}

	public static List<String> validUsername(String username)
	{
		List<String> errors = new ArrayList<>();

		if (username == null || username.trim().isEmpty())
		{
			errors.add("Username cannot be empty");
			return errors;
		}
		username = username.trim().toLowerCase();
		if (username.length() < 3 || username.length() > 32)
		{
			errors.add("Username must be between 3 and 32 characters long");
			return errors;
		}

		if (!username.matches("^[a-zA-Z0-9._-]+$"))
		{
			errors.add("Username contains invalid characters");
			return errors;
		}

		return errors;
	}

	public static List<String> validateDisplayName(String displayName)
	{
		List<String> errors = new ArrayList<>();

		if (displayName == null || displayName.trim().isEmpty())
		{
			errors.add("Display name cannot be empty");
			return errors;
		}
		displayName = displayName.trim();
		if (displayName.isEmpty() || displayName.length() > 50)
		{
			errors.add("Display name must be between 1 and 50 characters long");
			return errors;
		}

		return errors;
	}
}
