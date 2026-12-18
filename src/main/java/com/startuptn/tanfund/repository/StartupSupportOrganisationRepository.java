package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupOrganizationalSupportModel;

@Repository
public interface StartupSupportOrganisationRepository extends JpaRepository<StartupOrganizationalSupportModel, Long> {

	List<StartupOrganizationalSupportModel> findByStartupapplicationidAndActive(long id, boolean active);
	
	@Modifying
	@Query(value = "delete from startuporganizationalsupport where id =:id and active =:active", nativeQuery = true)
	void deleteStartupOrganizationalSupport(@Param("id") long id, @Param("active") boolean active);

}
