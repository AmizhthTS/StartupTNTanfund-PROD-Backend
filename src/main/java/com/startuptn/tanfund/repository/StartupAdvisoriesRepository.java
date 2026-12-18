package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupAdvisoriesModel;

@Repository
public interface StartupAdvisoriesRepository extends JpaRepository<StartupAdvisoriesModel, Integer> {

	List<StartupAdvisoriesModel> findByStartupapplicationid(long id);

	@Modifying
	@Query(value = "delete from startupadvisories where id =:id and active =:active", nativeQuery = true)
	void deleteStartupAdvisories(@Param("id") long id, @Param("active") boolean active);

	List<StartupAdvisoriesModel> findByStartupapplicationidAndActive(long id, boolean active);
}