package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupCompetitorsActivityModel;

@Repository
public interface StartupCompetitorsActivityRepository extends JpaRepository<StartupCompetitorsActivityModel, Long> {

}
