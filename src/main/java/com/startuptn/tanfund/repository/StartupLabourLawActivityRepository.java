package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupLabourLawActivityModel;


@Repository
public interface StartupLabourLawActivityRepository extends JpaRepository<StartupLabourLawActivityModel, Long>{

}
