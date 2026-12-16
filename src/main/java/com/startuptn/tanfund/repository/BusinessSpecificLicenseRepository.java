package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.BusinessSpecificLicenseModel;

@Repository
public interface BusinessSpecificLicenseRepository extends JpaRepository<BusinessSpecificLicenseModel, Long> {

	BusinessSpecificLicenseModel findByIdAndActive(long id, boolean active);

	List<BusinessSpecificLicenseModel> findByStartupapplicationidAndActiveOrderByCreatedtimestamp(long id, boolean active);

	List<BusinessSpecificLicenseModel> findByStartupapplicationidAndActive(long startupAppId, boolean active);

}
