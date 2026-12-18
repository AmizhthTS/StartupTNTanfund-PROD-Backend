package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.CompanyInsurancePolicyModel;

@Repository
public interface CompanyInsurancePolicyRepository extends JpaRepository<CompanyInsurancePolicyModel, Long> {

	CompanyInsurancePolicyModel findByIdAndActive(long id, boolean active);

	List<CompanyInsurancePolicyModel> findByStartupapplicationidAndActiveOrderByCreatedtimestamp(long startupId, boolean active);

	List<CompanyInsurancePolicyModel> findByStartupapplicationidAndActive(long startupAppId, boolean active);

}