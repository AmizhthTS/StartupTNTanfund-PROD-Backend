package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupInsurancePoliciesModel;

@Repository
public interface StartupInsurancePoliciesRepository extends JpaRepository<StartupInsurancePoliciesModel, Long> {

	StartupInsurancePoliciesModel findByIdAndActive(long id, boolean active);

	List<StartupInsurancePoliciesModel> findByStartupapplicationidAndActive(long id, boolean active);

}
