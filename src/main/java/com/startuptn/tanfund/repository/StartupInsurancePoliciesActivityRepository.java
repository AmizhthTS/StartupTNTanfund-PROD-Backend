package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupInsurancePoliciesActivityModel;


@Repository
public interface StartupInsurancePoliciesActivityRepository  extends JpaRepository< StartupInsurancePoliciesActivityModel, Long>{

}
