package com.startuptn.tanfund.repository.tanseed;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.tanseed.StartupProductsTanseedModel;

@Repository
public interface StartupProductsTanseedRepository extends JpaRepository<StartupProductsTanseedModel, Integer> {

	StartupProductsTanseedModel findByIdAndActive(int id, boolean active);

	List<StartupProductsTanseedModel> findByStartupapplicationidAndActive(long id, boolean active);

	@Modifying
	@Query(value = "UPDATE startupproductstanseed SET active = false WHERE id =:id AND active =:active", nativeQuery = true)
	void deactivateStartupProducts(long id, boolean active);

}