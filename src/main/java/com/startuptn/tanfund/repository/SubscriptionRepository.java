package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.startuptn.tanfund.entitymodel.SubscriptionModel;

public interface SubscriptionRepository extends JpaRepository<SubscriptionModel, Long> {

	@Query(value = "select userid from subscriptionmodel where active =:active", nativeQuery = true)
	List<Long> getIdsByActive();
	
	
}