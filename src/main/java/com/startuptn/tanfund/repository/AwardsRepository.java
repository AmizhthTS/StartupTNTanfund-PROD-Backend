package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.startuptn.tanfund.entitymodel.AwardsModel;

public interface AwardsRepository extends JpaRepository<AwardsModel, Long> {
	
	AwardsModel findByIdAndActive(long id, boolean b);
	
	List<AwardsModel> findByStartupapplicationidAndActive(long id, boolean b);
	
}