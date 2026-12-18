package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.startuptn.tanfund.entitymodel.StartupFoundersModel;

@Repository
public interface StartupFoundersRepository extends JpaRepository<StartupFoundersModel, Integer> {

	List<StartupFoundersModel> findByStartupapplicationidAndActive(long id, boolean active);

	@Modifying
	@Query(value = "delete from startupfounders where id =:id and active =:active", nativeQuery = true)
	void deleteStartupFounders(long id, boolean active);

	@Modifying
	@Query(value = "delete from startupfounders where startupapplicationid =:id and active =:active", nativeQuery = true)
	void deleteByStartupapplicationidAndActive(long id, boolean active);

	@Transactional
	@Query(value = "SELECT COALESCE(SUM(CAST(NULLIF(cumulativepercent, '') AS DECIMAL)), 0) AS total_cumulative_percent FROM startupfounders "
			+ "WHERE active = :active AND cumulativepercent IS NOT NULL AND cumulativepercent <> '' "
			+ "AND startupapplicationid = :startupapplicationid", nativeQuery = true)
	Integer getFoundersTotalPercentage(boolean active, long startupapplicationid);

	StartupFoundersModel findByIdAndActive(long id, boolean active);

	StartupFoundersModel findByStartupapplicationidAndNameAndActive(long id, String name, boolean active);

	StartupFoundersModel findByStartupapplicationidAndEmailAndActive(long id, String email, boolean active);

	List<StartupFoundersModel> findByPannumberAndActive(String pan, boolean active);

	List<StartupFoundersModel> findByEmailAndActive(String email, boolean active);

}