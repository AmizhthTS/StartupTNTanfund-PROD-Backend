package com.startuptn.tanfund.repository;

import java.time.ZonedDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.ErrorLogModel;

@Repository
public interface ErrorLogRepository extends JpaRepository<ErrorLogModel, Integer> {
	Page<ErrorLogModel> findByOccurredtimeAfterAndMessageContainingIgnoreCaseOrderByOccurredtimeDesc(
	        ZonedDateTime occurredtime, String message, Pageable pageable);
}
