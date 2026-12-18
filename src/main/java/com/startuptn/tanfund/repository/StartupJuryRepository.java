package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupJuryModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundJuryModel;

@Repository
public interface StartupJuryRepository extends JpaRepository<StartupJuryModel, Integer> {

	StartupJuryModel findByIdAndActive(long id, boolean active);

	StartupJuryModel findByStartupidAndPartneridAndJuryidAndActive(long startupid, long partnerid, long juryid,
			boolean active);

	List<StartupJuryModel> findByStartupidAndPartneridAndActive(long startupid, long partnerid, boolean active);

	List<StartupJuryModel> findByPartneridAndJuryidAndActive(long partnerid, long juryid, boolean active);

	Page<StartupJuryModel> findByStartupidInAndJuryidAndActive(List<Long> startupid, long juryid, boolean active,
			Pageable paging);

	List<StartupJuryModel> findByStartupidInAndPartneridInAndJuryidAndActive(List<Long> startupid, List<Long> pid,
			long juryid, boolean active);

	@Query(value = "select startupid from startupjury where active = :active and juryid = :id order by startupname", nativeQuery = true)
	List<Long> getStartupidList(boolean active, long id);

	@Query(value = "SELECT DISTINCT sj.startupid " + "FROM startupjury sj "
			+ "JOIN startuppartner sp ON sp.startupid = sj.startupid " + "WHERE sp.active = :active "
			+ "AND sj.active = :active " + "AND sj.juryid = :id " + "AND sj.partnerid = sp.partnerorinvestorid "
			+ "AND sp.fund LIKE '%tanseed%'", nativeQuery = true)
	List<Long> getStartupidListV2(boolean active, long id);

	List<StartupJuryModel> findByActiveAndJuryid(boolean active, long id);

	@Query(value = "select count(*) from startupjury where active = :active and juryid = :id and startupid in (:ids)", nativeQuery = true)
	Integer getCountByStartupidInAndJuryIdAndActive(List<Long> ids, long id, boolean active);

}