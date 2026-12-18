package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupLddModel;

@Repository
public interface StartupLddRepository extends JpaRepository<StartupLddModel, Long> {

	StartupLddModel findByIdAndActive(long id, boolean active);

	StartupLddModel findByLddconfigidAndStartupidAndActive(long bcid, long startupId, boolean active);

	Page<StartupLddModel> findByStartupidAndActiveAndStatusAndRound(long startupId, boolean active, int status,
			String Round, Pageable paging);

	Page<StartupLddModel> findByStartupidAndActiveAndStatusAndClarificationNotAndClarificationNotNullAndRound(
			long startupId, boolean active, int status, String clarificaiton, String Round, Pageable paging);

	List<StartupLddModel> findByStartupidAndActive(long startupId, boolean active);

	List<StartupLddModel> findByStatusAndStartupidAndActiveAndRound(int status, long startupId, boolean active,
			String round);

	void deleteByStartupid(long id);

	void deleteByStartupidAndActive(long id, boolean b);
	// StartupBddModel findByFddconfigidAndStartupidAndActive(long id, long
	// startupId, boolean b);

	@Query(value = "SELECT startupldd.* FROM startupldd " + "JOIN lddconfig ON startupldd.lddconfigid = lddconfig.id "
			+ "WHERE lddconfig.round = :round " + "AND lddconfig.title NOT LIKE '%prior%' "
			+ "AND startupldd.startupid = :startupid " + "AND startupldd.status = :status "
			+ "AND startupldd.active = :active " + "AND lddconfig.active = :active", nativeQuery = true)
	List<StartupLddModel> findByStatusAndStartupidAndActiveAndRounds(int status, long startupid, boolean active,
			String round);

}