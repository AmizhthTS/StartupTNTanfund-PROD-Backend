package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupShareHoldingPatternModel;

@Repository
public interface StartupShareHoldingPatternRepository extends JpaRepository<StartupShareHoldingPatternModel, Integer> {

	StartupShareHoldingPatternModel findByIdAndActive(long id, boolean active);

	List<StartupShareHoldingPatternModel> findByStartupapplicationidAndActive(long id, boolean active);
}