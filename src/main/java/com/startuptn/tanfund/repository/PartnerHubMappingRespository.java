package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.startuptn.tanfund.entitymodel.PartnerHubMappingModel;

public interface PartnerHubMappingRespository extends JpaRepository<PartnerHubMappingModel, Long> {

	PartnerHubMappingModel findByDistrictAndActive(String district, boolean active);

	@Query(value = "select district from partnerhubmapping where userid =:userid and active =:active order by district ", nativeQuery = true)
	List<String> getByUseridAndActive(long userid, boolean active);

	@Query(value = "select userid from partnerhubmapping where district = (select parentdistrict from partnerhubmapping where userid =:userid and active =:active and parentdistrict is not null)", nativeQuery = true)
	Long getParentUserid(long userid, boolean active);

	PartnerHubMappingModel findByUseridAndActive(long userid, boolean active);

	@Query(value = "select district from partnerhubmapping where active =:active order by district ", nativeQuery = true)
	List<String> getByActive(boolean active);

	PartnerHubMappingModel findByDistrictIgnoreCaseAndActive(String district, boolean active);

	@Query(value = "select u.name from partnerhubmapping p, users u where p.userid = u.id "
			+ "and p.active =:active and p.district =:district", nativeQuery = true)
	String getHubNameUsingDistrict(boolean active, String district);

}
