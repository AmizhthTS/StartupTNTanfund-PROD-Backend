package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.startuptn.tanfund.entitymodel.PartnerHubParentMappingModel;

public interface PartnerHubParentMappingRespository extends JpaRepository<PartnerHubParentMappingModel, Long> {

	PartnerHubParentMappingModel findByPartnerhubmappingidAndDistrictAndActive(long partnerhubmappingid,
			String district, boolean active);

}
