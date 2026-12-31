package com.example.logger.dto;

import java.util.List;
import java.util.Map;

public record UserStats(
		String displayName,
		int weekMinutes,
		int lastWeekMinutes,
		int streak,
		List<Integer> last7Minutes, // for bar chart oldest-> newest
		Map<String, Integer> subjects // last 7 days
)
{
}
