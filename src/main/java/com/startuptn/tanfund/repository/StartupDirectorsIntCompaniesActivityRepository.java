package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupDirectorsIntCompaniesActivityModel;


@Repository
public interface StartupDirectorsIntCompaniesActivityRepository extends JpaRepository<StartupDirectorsIntCompaniesActivityModel, Long>{

}
