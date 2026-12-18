package com.startuptn.tanfund.repository.tanseed;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.tanseed.StartupFoundersTanseedModel;

@Repository
public interface StartupFoundersTanseedRepository extends JpaRepository<StartupFoundersTanseedModel, Long>  {

	@Modifying
	@Query(value = "UPDATE startupfounderstanseed SET active = false WHERE id =:id AND active =:active", nativeQuery = true)
	void deactivateStartupFounders(Long id, boolean active);

	StartupFoundersTanseedModel findByIdAndActive(long id, boolean b);

	List<StartupFoundersTanseedModel> findByStartupapplicationidAndActive(long id, boolean b);


}