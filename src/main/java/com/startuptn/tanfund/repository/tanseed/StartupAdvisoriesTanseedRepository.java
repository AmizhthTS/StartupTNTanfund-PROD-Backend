package com.startuptn.tanfund.repository.tanseed;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.tanseed.StartupAdvisoriesTanseedModel;

@Repository
public interface StartupAdvisoriesTanseedRepository extends JpaRepository<StartupAdvisoriesTanseedModel, Long>  {

	@Modifying
	@Query(value = "UPDATE startupadvisoriestanseed SET active = false WHERE id =:id AND active =:active", nativeQuery = true)
	void deactivateStartupAdvisories(Long id, boolean active);

	List<StartupAdvisoriesTanseedModel> findByStartupapplicationidAndActive(long id, boolean b);

}