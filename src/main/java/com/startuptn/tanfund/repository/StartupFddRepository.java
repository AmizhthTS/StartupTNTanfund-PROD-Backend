package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupFddModel;

@Repository
public interface StartupFddRepository extends JpaRepository<StartupFddModel, Long> {

	StartupFddModel findByIdAndActive(long id, boolean active);

	StartupFddModel findByFddconfigidAndStartupidAndActive(long bcid, long startupId, boolean active);

	Page<StartupFddModel> findByStartupidAndActiveAndStatusAndRound(long startupId, boolean active, int status,
			String Round, Pageable paging);

	Page<StartupFddModel> findByStartupidAndActiveAndStatusAndClarificationNotAndClarificationNotNullAndRound(
			long startupId, boolean active, int status, String clarificaiton, String Round, Pageable paging);

	List<StartupFddModel> findByStartupidAndActive(long startupId, boolean active);

	List<StartupFddModel> findByStatusAndStartupidAndActiveAndRound(int status, long startupId, boolean active,
			String round);

	void deleteByStartupid(long id);

	void deleteByStartupidAndActive(long id, boolean b);

	@Query(value = "SELECT startupfdd.* FROM startupfdd " + "JOIN fddconfig ON startupfdd.fddconfigid = fddconfig.id "
			+ "WHERE fddconfig.round = :round " + "AND (fddconfig.title LIKE '%prioritydocuments%' "
			+ "OR fddconfig.title LIKE '%fddsection1%' " + "OR fddconfig.title LIKE '%fddsection2%' "
			+ "OR fddconfig.title LIKE '%fddsection3%') " + "AND startupfdd.startupid = :startupid "
			+ "AND startupfdd.status = :status " + "AND startupfdd.active = :active "
			+ "AND fddconfig.active = :active", nativeQuery = true)
	List<StartupFddModel> findByStatusAndStartupidAndActiveAndRounds(int status, long startupid, boolean active,
			String round);
}