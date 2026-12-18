package com.startuptn.tanfund.repository.tanseed;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.tanseed.StartupFundHistoryTanseedModel;

@Repository
public interface StartupFundHistoryTanseedRepository extends JpaRepository<StartupFundHistoryTanseedModel, Long> {

	List<StartupFundHistoryTanseedModel> findByStartupapplicationidAndActive(long id, boolean active);

	@Modifying
	@Query(value = "UPDATE startupfundhistorytanseed SET active = false WHERE id =:id AND active =:active", nativeQuery = true)
	void deactivateStartupFundHistory(Long id, boolean active);

}