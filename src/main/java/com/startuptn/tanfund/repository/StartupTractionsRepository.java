package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupTractionsModel;

@Repository
public interface StartupTractionsRepository extends JpaRepository<StartupTractionsModel, Integer> {

	List<StartupTractionsModel> findByStartupapplicationid(long id);
	
	@Modifying
	@Query(value = "delete from startuptractions where id =:id and active =:active", nativeQuery = true)
	void deleteStartupTractions(@Param("id") long id, @Param("active") boolean active);

	List<StartupTractionsModel> findByStartupapplicationidAndActive(long id, boolean active);

}