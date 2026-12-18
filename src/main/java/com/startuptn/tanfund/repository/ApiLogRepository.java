package com.startuptn.tanfund.repository;

import java.time.ZonedDateTime;

import org.springframework.data.jpa.repository.JpaRepository;

import com.startuptn.tanfund.entitymodel.ApiLogModel;

import jakarta.transaction.Transactional;

public interface ApiLogRepository extends JpaRepository<ApiLogModel, Long> {
	
	@Transactional
	void deleteByCreatedtimestampBefore(ZonedDateTime cutoff);
}
