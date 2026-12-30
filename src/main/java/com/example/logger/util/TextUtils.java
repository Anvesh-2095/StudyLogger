package com.example.logger.util;

public final class TextUtils
{
	private TextUtils() {}

	public static String blankToNull(String str)
	{
		if (str == null || str.trim().isEmpty())
			return null;
		return str.trim();
	}
}
