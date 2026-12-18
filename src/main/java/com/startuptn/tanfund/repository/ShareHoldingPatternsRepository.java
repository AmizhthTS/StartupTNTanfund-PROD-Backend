package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupShareHoldingPatternModel;

@Repository
public interface ShareHoldingPatternsRepository extends JpaRepository<StartupShareHoldingPatternModel, Integer>{
	
	List<StartupShareHoldingPatternModel> findByStartupapplicationidAndActive(long id, boolean b);

}
