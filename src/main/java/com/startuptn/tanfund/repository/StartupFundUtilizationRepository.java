package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupFundUtilizationModel;

@Repository
public interface StartupFundUtilizationRepository extends JpaRepository<StartupFundUtilizationModel, Long> {

	StartupFundUtilizationModel findByIdAndActive(Long id, boolean b);

	List<StartupFundUtilizationModel> findByStartupapplicationidAndActive(long id, boolean active);

}