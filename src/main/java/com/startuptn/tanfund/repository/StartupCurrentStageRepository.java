package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupCurrentStageModel;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;

@Repository
public interface StartupCurrentStageRepository extends JpaRepository<StartupCurrentStageModel, Long> , JpaSpecificationExecutor<StartupCurrentStageModel> {

}
