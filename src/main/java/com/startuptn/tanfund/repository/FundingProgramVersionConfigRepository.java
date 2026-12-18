package com.startuptn.tanfund.repository;

import java.time.ZonedDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.FundingProgramVersionConfigModel;

@Repository
public interface FundingProgramVersionConfigRepository
		extends JpaRepository<FundingProgramVersionConfigModel, Integer> {

	@Query(value = "select * from fundingprogramversionconfig where fundingprogramconfigid = :id and effectivetimestamp <= :date and expirationtimestamp >= :date order by priority desc limit 1", nativeQuery = true)
	FundingProgramVersionConfigModel getByIdAndDate(@Param("id") long id, @Param("date") ZonedDateTime date);

	@Query(value = "select id from fundingprogramversionconfig where fundingprogramconfigid = :fundid and active = :active", nativeQuery = true)
	List<Long> getByPartner(boolean active, long fundid);

	@Query(value = "select partner from fundingprogramconfig where id = (select fundingprogramconfigid from fundingprogramversionconfig where id = :id and active = :active)", nativeQuery = true)
	String getFundName(boolean active, long id);

	@Query(value = "select version from fundingprogramversionconfig where id = :id and active = :active", nativeQuery = true)
	String getVersion(boolean active, long id);

	List<FundingProgramVersionConfigModel> findByFundingprogramconfigidAndActiveOrderByVersionDesc(long id, boolean active);

	FundingProgramVersionConfigModel findByIdAndActive(long configId, boolean b);
	
	@Query(value = "SELECT MAX(priority) FROM fundingprogramversionconfig WHERE fundingprogramconfigid = :fundingProgramConfigId", nativeQuery = true)
	int getMaxOfPriority(long fundingProgramConfigId);

	FundingProgramVersionConfigModel findByIdAndVersionEqualsAndActive(long configId, String valueOf, boolean b);

	FundingProgramVersionConfigModel findByFundingprogramconfigidAndActiveAndPriority(long id, boolean b,
			int maxPriority);


}