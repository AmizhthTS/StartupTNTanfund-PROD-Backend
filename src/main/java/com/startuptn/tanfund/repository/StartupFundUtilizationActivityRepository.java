package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupFundUtilizationActivityModel;

@Repository
public interface StartupFundUtilizationActivityRepository extends JpaRepository<StartupFundUtilizationActivityModel, Long> {

}
