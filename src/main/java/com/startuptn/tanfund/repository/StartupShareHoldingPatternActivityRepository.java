package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupShareHoldingPatternActivityModel;

@Repository
public interface StartupShareHoldingPatternActivityRepository extends JpaRepository<StartupShareHoldingPatternActivityModel, Integer>{

}
