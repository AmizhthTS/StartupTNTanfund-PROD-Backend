package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupOrganizationChartActivityModel;

@Repository
public interface StartupOrganizationChartActivityRepository
		extends JpaRepository<StartupOrganizationChartActivityModel, Long> {

}
