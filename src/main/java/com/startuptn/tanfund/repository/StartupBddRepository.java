package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupBddModel;

@Repository
public interface StartupBddRepository extends JpaRepository<StartupBddModel, Long> {

	StartupBddModel findByIdAndActive(long id, boolean active);

	StartupBddModel findByBddconfigidAndStartupidAndActive(long bcid, long startupId, boolean active);

	Page<StartupBddModel> findByStartupidAndActiveAndStatusAndRound(long startupId, boolean active, int status,
			String Round, Pageable paging);

	Page<StartupBddModel> findByStartupidAndActiveAndStatusAndClarificationNotAndClarificationNotNullAndRound(
			long startupId, boolean active, int status, String clarificaiton, String Round, Pageable paging);

	List<StartupBddModel> findByStartupidAndActive(long startupId, boolean active);

	List<StartupBddModel> findByStatusAndStartupidAndActiveAndRound(int status, long startupId, boolean active,
			String round);

	// StartupBddModel findByFddconfigidAndStartupidAndActive(long id, long
	// startupId, boolean b);

	void deleteByStartupid(long id);

	void deleteByStartupidAndActive(long id, boolean b);

	@Query(value = "SELECT startupbdd.* FROM startupbdd " + "JOIN bddconfig ON startupbdd.bddconfigid = bddconfig.id "
			+ "WHERE bddconfig.round = :round " + "AND bddconfig.title NOT LIKE '%Prior%' "
			+ "AND startupbdd.startupid = :startupid " + "AND startupbdd.status = :status "
			+ "AND startupbdd.active = :active " + "AND bddconfig.active = :active", nativeQuery = true)
	List<StartupBddModel> findByStatusAndStartupidAndActiveAndRounds(int status, long startupid, boolean active,
			String round);

	@Query(value = "SELECT startupbdd.* FROM startupbdd " + "JOIN bddconfig ON startupbdd.bddconfigid = bddconfig.id "
			+ "WHERE bddconfig.round = :round " + "AND bddconfig.title NOT LIKE '%Prior%' "
			+ "AND startupbdd.startupid = :startupid " + "AND startupbdd.status = :status "
			+ "AND startupbdd.active = :active " + "AND bddconfig.active = :active"
			+ " AND startupbdd.bddconfigid != :bcid", nativeQuery = true)
	List<StartupBddModel> findByStatusAndStartupidAndActiveAndRoundsAndBddconfigidNot(int status, long startupid,
			boolean active, String round, long bcid);

	List<StartupBddModel> findByStartupidAndActiveAndRoundEquals(long startupid, boolean b, String string);

	List<StartupBddModel> findByStatusAndStartupidAndActiveAndRoundAndBddconfigidNot(int i, long id, boolean b,
			String string, int j);

	StartupBddModel findByIdAndStartupidAndActive(long clarificationId, long id, boolean b);

	Page<StartupBddModel> findByStartupidAndActiveAndStatusAndClarificationNotAndClarificationNotNullAndRoundAndBddconfigidNotIn(
			long id, boolean b, int status, String string, String round, List<Long> bddConfigIdList, Pageable paging);

	Page<StartupBddModel> findByStartupidAndActiveAndStatusAndRoundAndBddconfigidNotIn(long id, boolean b, int status,
			String round, List<Long> bddConfigIdList, Pageable paging);

	Page<StartupBddModel> findByStartupidAndActiveAndStatusAndClarificationNotAndClarificationNotNullAndRoundAndBddconfigidIn(
			long id, boolean b, int status, String string, String round, List<Long> bddConfigIdList, Pageable paging);

	Page<StartupBddModel> findByStartupidAndActiveAndStatusAndRoundAndBddconfigidIn(long id, boolean b, int status,
			String round, List<Long> bddConfigIdList, Pageable paging);

	List<StartupBddModel> findByStatusAndStartupidAndActiveAndBddconfigidIn(int i, long id, boolean b,
			List<Long> bddConfigIdList);

	List<StartupBddModel> findByStatusAndStartupidAndActiveAndBddconfigid(int i, long id, boolean b, int j);

	

}