package com.startuptn.tanfund.repository;

import java.time.ZonedDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.startuptn.tanfund.entitymodel.EmailLogModel;

public interface EmailLogRepository extends JpaRepository<EmailLogModel, Integer> {
	
	@Query(value = "select * from emaillog where type = :type order by id desc limit 1", nativeQuery = true)
	EmailLogModel getLatestProgressNotifiedMail(@Param("type") String type);
	
	 EmailLogModel findFirstByStatusOrderBySenttimeDesc(boolean status);

	EmailLogModel findFirstByStatusAndSenttimeAfterOrderBySenttimeDesc(boolean b, ZonedDateTime oneMonthAgo);



}