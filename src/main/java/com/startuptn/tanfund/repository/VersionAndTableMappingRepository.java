package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.startuptn.tanfund.entitymodel.VersionAndTablesMappingModel;

public interface VersionAndTableMappingRepository extends JpaRepository<VersionAndTablesMappingModel, Long> {

	List<VersionAndTablesMappingModel> findByFundingprogramversionconfigidAndActive(long configId, boolean b);

	VersionAndTablesMappingModel findByTypeEqualsAndFundingprogramversionconfigidAndActive(String string, long configId,
			boolean b);


}