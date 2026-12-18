package com.startuptn.tanfund.util;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.startuptn.tanfund.repository.ApiLogRepository;

@Component
public class ApiLogCleanupTask {

	private final ApiLogRepository logRepository;

	public ApiLogCleanupTask(ApiLogRepository logRepository) {
		this.logRepository = logRepository;
	}

	// Runs every Sunday at 2 AM
	@Scheduled(cron = "0 0 2 ? * SUN")
	public void cleanupOldApiLogs() {

		ZonedDateTime cutoff = ZonedDateTime.now(ZoneId.of("Asia/Kolkata")).minus(3, ChronoUnit.MONTHS);
		logRepository.deleteByCreatedtimestampBefore(cutoff);
		System.out.println("Old API logs (older than 3 months) cleaned up successfully.");
	}
}
