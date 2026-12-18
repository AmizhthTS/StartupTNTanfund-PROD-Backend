package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupOrganizationChartModel;

@Repository
public interface StartupOrganizationChartRepository extends JpaRepository<StartupOrganizationChartModel, Long> {

	StartupOrganizationChartModel findByIdAndActive(long id, boolean active);

	List<StartupOrganizationChartModel> findByStartupapplicationidAndActive(long startupApplicationId, boolean active);

}