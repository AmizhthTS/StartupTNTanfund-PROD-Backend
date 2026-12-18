package com.startuptn.tanfund.repository.tanseed;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.tanseed.StartupFundingProgramsTanseedModel;

@Repository
public interface StartupFundingProgramsTanseedRepository
		extends JpaRepository<StartupFundingProgramsTanseedModel, Long> {

	List<StartupFundingProgramsTanseedModel> findByStartupapplicationidAndActive(long id, boolean active);

	@Modifying
	@Query(value = "UPDATE startupfundingprogramtanseed SET active = false WHERE id =:id AND active =:active", nativeQuery = true)
	void deactivateStartupFundingPrograms(Long id, boolean active);

}