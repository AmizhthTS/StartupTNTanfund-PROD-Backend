package com.startuptn.tanfund.repository.tanseed;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.tanseed.StartupOrganizationalSupportTanseedModel;

@Repository
public interface StartupOrganizationalSupportTanseedRepository extends JpaRepository<StartupOrganizationalSupportTanseedModel, Long>  {

	List<StartupOrganizationalSupportTanseedModel> findByStartupapplicationidAndActive(long id, boolean active);

	@Modifying
	@Query(value = "UPDATE startuporganizationalsupporttanseed SET active = false WHERE id =:id AND active =:active", nativeQuery = true)
	void deactivateStartupOrganizationalSupport(Long id, boolean active);


}