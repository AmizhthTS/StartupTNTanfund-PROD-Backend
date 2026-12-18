package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.startuptn.tanfund.entitymodel.StartupFundingProgramsModel;

public interface StartupFundingProgramsRepository extends JpaRepository<StartupFundingProgramsModel, Integer> {

	StartupFundingProgramsModel findById(long id);

	@Modifying
	@Query(value = "delete from startupfundingprogram where id =:id and active =:active", nativeQuery = true)
	void deleteStartupFundingPrograms(@Param("id") long id, @Param("active") boolean active);

	List<StartupFundingProgramsModel> findByStartupapplicationidAndActive(long id, boolean active);

}
