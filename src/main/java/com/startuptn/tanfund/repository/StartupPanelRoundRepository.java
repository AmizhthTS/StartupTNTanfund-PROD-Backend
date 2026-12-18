package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupPanelRoundModel;

@Repository
public interface StartupPanelRoundRepository
		extends JpaRepository<StartupPanelRoundModel, Long>, JpaSpecificationExecutor<StartupPanelRoundModel> {

	StartupPanelRoundModel findByIdAndActive(long id, boolean active);

	StartupPanelRoundModel findByStartupidAndPanelroundsidAndActive(long startupid, long panelroundid, boolean active);

	StartupPanelRoundModel findByStartupidAndPanelroundsidAndActiveAndStatus(long startupid, long panelroundid,
			boolean active, int status);

	List<StartupPanelRoundModel> findByPanelroundsidAndActive(long panelroundid, boolean active);

	List<StartupPanelRoundModel> findByPanelroundsidAndActiveOrderByWeightedmeanDesc(long panelroundid, boolean active);

	List<StartupPanelRoundModel> findByPanelroundsidAndActiveOrderByAvgscoreDesc(long panelroundid, boolean active);

	List<StartupPanelRoundModel> findByPanelroundsidAndActiveOrderByWeightedmean2Desc(long panelroundid,
			boolean active);

	@Query(value = "SELECT startupid FROM startuppanelround where panelroundsid in (:idlist1 ) and startupid in (:idlist2) and active = :active", nativeQuery = true)
	List<Long> getBystartupidlist(boolean active, List<Long> idlist1, List<Long> idlist2);

	@Query(value = "SELECT startupid FROM startuppanelround where panelroundsid in (:idlist1) and startupid = :startupid and active = :active", nativeQuery = true)
	List<Long> getBystartupidlistv2(boolean active, List<Long> idlist1, Long startupid);

	@Query(value = "SELECT * FROM startuppanelround where completed = :status and panelroundsid = :id and startupid in (:idlist1) and active = :active", nativeQuery = true)
	Page<StartupPanelRoundModel> getBystartupidlistbystatus(boolean active, boolean status, long id, List<Long> idlist1,
			Pageable paging);

	StartupPanelRoundModel findByPanelroundsidAndStartupidAndCompletedAndActive(long panelroundid, long startupid,
			boolean completed, boolean active);

	StartupPanelRoundModel findByPanelroundsidAndStartupidAndActive(long panelroundid, long startupid, boolean active);

	StartupPanelRoundModel findByStartupidAndCompletedAndActive(long startupid, boolean completed, boolean active);

	@Query(value = """
			    SELECT spr.*
			    FROM startuppanelround spr
			    JOIN startuppartner sp ON spr.startupid = sp.startupid
			    WHERE spr.startupid = :startupid
			      AND spr.completed = :completed
			      AND spr.active = :active
			      AND sp.active = :active
			      AND LOWER(sp.fund) LIKE %:fund%
			    LIMIT 1
			""", nativeQuery = true)
	StartupPanelRoundModel getPanelRoundByStartupAndFundContains(Long startupid, boolean active, boolean completed,
			String fund);

	List<StartupPanelRoundModel> findByCompletedAndStartupidAndActive(boolean completed, long startupid,
			boolean active);

	@Query(value = "select panelroundsid from startuppanelround where startupid =:startupid and active =:active", nativeQuery = true)
	List<Long> getByActiveAndStartupid(boolean active, long startupid);

	@Query(value = "select count(id) from startuppanelround where startupid =:startupid and active =:active and completed = true", nativeQuery = true)
	int getCompletedRoundCount(boolean active, long startupid);

	@Query(value = """
			    SELECT COUNT(spr.id)
			    FROM startuppanelround spr
			    JOIN startuppartner sp ON sp.startupid = spr.startupid
			    WHERE spr.startupid = :startupid
			      AND spr.active = :active
			      AND spr.completed = true
			      AND SP.active =:active
			      AND LOWER(sp.fund) LIKE '%tanseed%'
			""", nativeQuery = true)
	int getCompletedRoundCountV2(boolean active, long startupid);

	@Query(value = """
			    SELECT COUNT(spr.id)
			    FROM startuppanelround spr
			    JOIN startuppartner sp ON sp.startupid = spr.startupid
			    AND spr.id = :startuppanelroundid
			    WHERE spr.startupid = :startupid
			      AND spr.active = :active
			      AND spr.completed = true
			      AND SP.active =:active
			      AND LOWER(sp.fund) LIKE '%tanseed%'
			""", nativeQuery = true)
	int getCompletedRoundCountV3(boolean active, long startupid, long startuppanelroundid);

	@Query(value = """
			SELECT COUNT(spr.id)
			FROM startuppanelround spr
			JOIN startuppartner sp ON sp.startupid = spr.startupid
			WHERE spr.panelroundsid  IN (:startuppanelroundids)
			  AND spr.startupid = :startupid
			  AND spr.active = :active
			  AND spr.completed = true
			  AND sp.active = :active
			  AND LOWER(sp.fund) LIKE '%tanseed%'
					""", nativeQuery = true)
	int getCompletedRoundCountV4(boolean active, long startupid, List<Long> startuppanelroundids);

	@Query(value = "select count(id) from startuppanelround where startupid =:startupid and active =:active and completed = true and panelroundsid =:panelroundsid ", nativeQuery = true)
	int getCompletedRoundCount1(boolean active, long startupid, long panelroundsid);

	@Query(value = "SELECT startupid FROM startuppanelround where panelroundsid = :id and active = :active", nativeQuery = true)
	List<Long> getBystartupidlistByPanelroundid(boolean active, Long id);

	@Query(value = "SELECT startupid FROM startuppanelround where panelroundsid = :id and active = :active and completed =:completed", nativeQuery = true)
	List<Long> getBystartupidlistByCompletedPanelroundid(boolean active, Long id, boolean completed);

	@Modifying
	@Query(value = "DELETE FROM startuppanelround spr USING panelrounds pr WHERE spr.panelroundsid = pr.id "
			+ "AND spr.startupid =:startupid AND spr.active =:active AND pr.active =:active AND pr.partnerid =:partnerid", nativeQuery = true)
	void deleteByPanelroundsidAndStartupidAndActive(long startupid, boolean active, long partnerid);

	List<StartupPanelRoundModel> findByPanelroundsidAndActiveAndCompleted(long panelroundid, boolean active,
			boolean Completed);

	List<StartupPanelRoundModel> findByStartupidAndActive(long startupId, boolean b);

//	@Query(value = "UPDATE startuppanelround stp " + "SET active = false " + "FROM panelrounds p "
//			+ "JOIN startuppartner spr " + "ON spr.partnerorinvestorid = p.partnerid "
//			+ "WHERE p.id = stp.panelroundsid " + "AND p.active = active " + "AND spr.active = active "
//			+ "AND spr.startupid = :id " + "AND stp.startupid = :id "
//			+ "AND spr.partnerorinvestorid = :partnerorinvestorid", nativeQuery = true)
//	void findByPanelroundsidsInAndStartupidAndActive(long partnerorinvestorid, long id, boolean active);
	List<StartupPanelRoundModel> findByPanelroundsidInAndStartupidAndActive(List<Long> panelRoundsIdsList, long id,
			boolean b);

	@Query(value = """
			SELECT spr.*
			FROM startuppanelround spr
			JOIN startuppartner sp ON sp.startupid = spr.startupid
			WHERE spr.panelroundsid  IN (:panelroundids)
			  AND spr.startupid = :startupid
			  AND spr.active = :active
			  AND spr.completed = :completed
			  AND sp.active = :active
			  AND LOWER(sp.fund) LIKE '%tanseed%'
					""", nativeQuery = true)
	List<StartupPanelRoundModel> getStartupPanelRoundByCompletedRound(boolean active, boolean completed, long startupid,
			List<Long> panelroundids);

}