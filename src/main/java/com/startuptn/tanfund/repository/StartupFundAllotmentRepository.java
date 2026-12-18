package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupFundAllotmentModel;

@Repository
public interface StartupFundAllotmentRepository extends JpaRepository<StartupFundAllotmentModel, Integer> {

	List<StartupFundAllotmentModel> findByStartupidAndActive(long startupId, boolean active);

	@Query(value = "select fundallocated, sum(funddeployed) from startupfundallotment where active =:active and startupid =:startupId group by fundallocated ", nativeQuery = true)
	List<Object[]> getTotalFundDeployedAmount(boolean active, long startupId);

}
