package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupFundingProgramsActivityModel;

@Repository
public interface StartupFundingProgramsActivityRepository
		extends JpaRepository<StartupFundingProgramsActivityModel, Long> {

}
