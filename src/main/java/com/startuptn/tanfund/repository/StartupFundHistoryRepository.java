package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupFundHistoryModel;

@Repository
public interface StartupFundHistoryRepository extends JpaRepository<StartupFundHistoryModel, Long> {

	List<StartupFundHistoryModel> findByStartupapplicationidAndActive(long id, boolean active);

	@Modifying
	@Query(value = "delete from startupfundhistory where id =:id and active =:active", nativeQuery = true)
	void deleteStartupFundHistory(@Param("id") long id, @Param("active") boolean active);

	StartupFundHistoryModel findByActiveAndStartupapplicationid(boolean active, long id);

}
