package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.CompanyRocFiledModel;

@Repository
public interface CompanyRocFiledRepository extends JpaRepository<CompanyRocFiledModel, Long> {

	CompanyRocFiledModel findByIdAndActive(long id, boolean active);
	
	List<CompanyRocFiledModel> findByStartupapplicationidAndActive(long startupAppId, boolean active);

}