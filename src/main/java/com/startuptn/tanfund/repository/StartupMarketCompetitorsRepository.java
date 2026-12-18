package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupMarketCompetitorsModel;

@Repository
public interface StartupMarketCompetitorsRepository extends JpaRepository<StartupMarketCompetitorsModel, Long> {

	StartupMarketCompetitorsModel findByStartupapplicationidAndActive(long id, boolean active);
	
	@Modifying
	@Query(value = "delete from startupmarketcompetitors where startupapplicationid =:id and active =:active", nativeQuery = true)
	void deleteByStartupapplicationidAndActive(long id, boolean active);

}
