package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupMarketCompetitorsActivityModel;

@Repository
public interface StartupMarketCompetitorsActivityRepository extends JpaRepository<StartupMarketCompetitorsActivityModel, Long>{

}
