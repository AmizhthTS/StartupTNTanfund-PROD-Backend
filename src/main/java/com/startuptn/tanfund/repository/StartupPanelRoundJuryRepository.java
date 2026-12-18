package com.startuptn.tanfund.repository;

import java.time.ZonedDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupJuryModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundJuryModel;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;

import jakarta.transaction.Transactional;

@Repository
public interface StartupPanelRoundJuryRepository
		extends JpaRepository<StartupPanelRoundJuryModel, Long>, JpaSpecificationExecutor<StartupPanelRoundJuryModel>{

	StartupPanelRoundJuryModel findByPanelroundjuryidAndStartupidAndActive(long panelroundjuryid, long startupid,
			boolean active);

	StartupPanelRoundJuryModel findByPanelroundjuryidAndStartupidAndActiveAndStatus(long panelroundjuryid,
			long startupid, boolean active, int status);

	StartupPanelRoundJuryModel findByPanelroundjuryidAndStartupidAndActiveAndStatusGreaterThan(long panelroundjuryid,
			long startupid, boolean active, int status);

	@Query(value = "select questionsavgscore from startuppanelroundjury where panelroundjuryid in (:idlist) and active =:active and startupid = :id order by panelroundjuryid asc", nativeQuery = true)
	List<Integer> getAvgscoreList(boolean active, List<Long> idlist, Long id);

	@Query(value = "select status from startuppanelroundjury where panelroundjuryid in (:idlist) and active =:active and startupid = :id order by panelroundjuryid asc", nativeQuery = true)
	List<Integer> getStatusList(boolean active, List<Long> idlist, Long id);

	List<StartupPanelRoundJuryModel> findByPanelroundjuryidAndActive(long panelroundjuryid, boolean active);

	@Query(value = """
			SELECT s.*
			FROM startuppanelroundjury s
			JOIN startuppanelround s2 ON s.startupid = s2.startupid
			WHERE s.panelroundjuryid = :panelroundjuryid
			  AND s.active = :active
			  AND s2.panelroundsid = :panelroundsid
			  AND s2.active = :active
			  AND s2.completed = :completed
			""", nativeQuery = true)
	List<StartupPanelRoundJuryModel> findByPanelroundjuryidAndActiveAndCompleted(long panelroundjuryid,
			long panelroundsid, boolean active, boolean completed);

	@Query(value = "SELECT sprj.id " + "FROM startuppanelroundjury sprj "
			+ "JOIN panelroundjury prj ON prj.id = sprj.panelroundjuryid "
			+ "WHERE prj.panelroundsid = :secondPanelRoundSid " + "AND prj.active = :active "
			+ "AND sprj.startupid = :startupid " + "AND sprj.active = :active", nativeQuery = true)
	List<Long> getStartupIdListBySecondPanelRoundId(long secondPanelRoundSid, long startupid, boolean active);

	@Query(value = "SELECT sprj.id " + "FROM startuppanelroundjury sprj "
			+ "JOIN panelroundjury prj ON prj.id = sprj.panelroundjuryid "
			+ "WHERE prj.panelroundsid = :secondPanelRoundSid " + "AND prj.active = :active "
			+ "AND sprj.startupid = :startupid " + "AND sprj.active = :active "
			+ " AND sprj.absent = :absent", nativeQuery = true)
	List<Long> getStartupIdListBySecondPanelRoundIdAndAbsent(long secondPanelRoundSid, boolean absent, long startupid,
			boolean active);

	List<StartupPanelRoundJuryModel> findByStartupidAndActive(long startupid, boolean active);

	StartupPanelRoundJuryModel findByIdAndActive(long id, boolean active);

	@Query(value = "SELECT * FROM startuppanelroundjury where status > :status and startupid in (:idlist1) and active = :active and panelroundjuryid = :panelroundjuryid", nativeQuery = true)
	Page<StartupPanelRoundJuryModel> getBystartupidlistbystatus(boolean active, int status, List<Long> idlist1,
			long panelroundjuryid, Pageable paging);

	@Query(value = "SELECT * FROM startuppanelroundjury where status = :status and startupid in (:idlist1) and active = :active and panelroundjuryid = :panelroundjuryid", nativeQuery = true)
	Page<StartupPanelRoundJuryModel> getBystartupidlistbystatus2(boolean active, int status, List<Long> idlist1,
			long panelroundjuryid, Pageable paging);

	@Modifying
	@Query(value = "DELETE FROM startuppanelroundjury sprj USING panelrounds pr, panelroundjury prj WHERE sprj.panelroundjuryid = prj.id AND prj.panelroundsid = pr.id "
			+ "AND sprj.startupid =:startupid AND sprj.active =:active AND pr.active =:active AND prj.active =:active AND pr.partnerid =:partnerid", nativeQuery = true)
	void deleteByPanelroundjuryidAndStartupidAndActive(long startupid, boolean active, long partnerid);

	List<StartupPanelRoundJuryModel> findByPanelroundjuryidInAndStartupidAndActive(List<Long> panelRoundsJuryIdList,
			long id, boolean b);

	@Modifying
	@Transactional
	@Query(value = """
			UPDATE startuppanelroundjury
			SET
			    active = false,
			    modifiedby = :username,
			    modifiedtimestamp = :zonedDateTime
			FROM panelroundjury
			JOIN panelrounds
			    ON panelroundjury.panelroundsid = panelrounds.id
			WHERE
			    startuppanelroundjury.panelroundjuryid = panelroundjury.id
			    AND panelrounds.partnerid = :partnerid
			    AND panelrounds.active = true
			    AND panelrounds.id = :panelroundsid
			    AND panelroundjury.active = true
			    AND startuppanelroundjury.startupid = :startupid
			    AND startuppanelroundjury.active = true;
			""", nativeQuery = true)
	int deactivateStartupPanelRoundJury(Long startupid, long panelroundsid, long partnerid, String username,
			ZonedDateTime zonedDateTime);

	@Modifying
	@Transactional
	@Query(value = """
			UPDATE startuppanelroundjury
			SET
			    status = 0,
			    remarks = null,
			    modifiedby = :username,
			    modifiedtimestamp = :zonedDateTime
			FROM panelroundjury
			JOIN panelrounds
			    ON panelroundjury.panelroundsid = panelrounds.id
			WHERE
			    startuppanelroundjury.panelroundjuryid = panelroundjury.id
			    AND panelrounds.partnerid = :partnerid
			    AND panelrounds.active = true
			    AND panelrounds.id = :panelroundsid
			    AND panelroundjury.active = true
			    AND startuppanelroundjury.startupid = :startupid
			    AND startuppanelroundjury.active = true;
			""", nativeQuery = true)
	int updateStartupPanelRoundJury(Long startupid, long panelroundsid, long partnerid, String username,
			ZonedDateTime zonedDateTime);

	@Query(value = "SELECT sprj.id " + "FROM startuppanelroundjury sprj "
			+ "JOIN panelroundjury prj ON prj.id = sprj.panelroundjuryid "
			+ "WHERE prj.panelroundsid = :secondPanelRoundSid " + "AND prj.active = :active "
			+ "AND sprj.startupid = :startupid " + "AND sprj.active = :active AND "
			+ " sprj.status = :status", nativeQuery = true)
	List<Long> getStartupIdListBySecondPanelRoundIdByStatus(Long secondPanelRoundSid, long startupid, boolean active,
			int status);

	@Query(value = "SELECT sprj.id " + "FROM startuppanelroundjury sprj "
			+ "JOIN panelroundjury prj ON prj.id = sprj.panelroundjuryid "
			+ "WHERE prj.panelroundsid = :secondPanelRoundSid " + "AND prj.active = :active "
			+ "AND sprj.startupid = :startupid " + "AND sprj.active = :active " + "AND sprj.status = :status "
			+ "AND sprj.absent = :absent", nativeQuery = true)
	List<Long> getStartupIdListBySecondPanelRoundIdByStatusAndAbsent(Long secondPanelRoundSid, boolean absent,
			long startupid, boolean active, int status);

	StartupPanelRoundJuryModel findByPanelroundjuryidAndStartupidAndAbsentAndActive(long id, long startupid, boolean b,
			boolean c);

	@Query(value = "SELECT sprj.id " + "FROM startuppanelroundjury sprj "
			+ "JOIN panelroundjury prj ON prj.id = sprj.panelroundjuryid "
			+ "WHERE prj.panelroundsid = :secondPanelRoundSid " + "AND prj.active = :active "
			+ "AND sprj.startupid = :startupid " + "AND sprj.active = :active " + " AND sprj.absent = :absent"
			+ " AND sprj.status = :status", nativeQuery = true)
	List<Long> getStartupIdListBySecondPanelRoundIdAndAbsentAndStatus(Long secondPanelRoundSid, boolean absent,
			long startupid, long status, boolean active);

	StartupPanelRoundJuryModel findByPanelroundjuryidAndStartupidAndActiveAndStatusNot(long id, long startupid,
			boolean b, int c);

	@Query(value = """
			SELECT
			    spj.*
			FROM
			    startuppanelroundjury spj
			JOIN
			    panelroundjury pj
			    ON pj.id = spj.panelroundjuryid
			WHERE
			    spj.startupid = :startupid
			    AND spj.active = :active
			    AND pj.juryid = :juryid
			    AND pj.panelroundsid = :panelRoundId
			    AND pj.active = true
			""", nativeQuery = true)
	StartupPanelRoundJuryModel getByPanelRoundIdAndJuryIdAndStartupidAndActive(long panelRoundId, long startupid,
			long juryid, boolean active);

	@Query(value = "SELECT COUNT(DISTINCT spj.startupid) AS distinct_startup_count " + "FROM startuppanelroundjury spj "
			+ "JOIN panelroundjury pj ON pj.id = spj.panelroundjuryid "
			+ "JOIN startuppanelround spr ON spr.panelroundsid = pj.panelroundsid " + "WHERE spj.active = :active "
			+ "AND pj.active = :active " + "AND spj.startupid = spr.startupid " + "AND spr.active = :active "
			+ "AND spr.completed = :completed " + "AND spj.panelroundjuryid = :panelRoundJuryId", nativeQuery = true)
	Long getDistinctStartupCount(long panelRoundJuryId, boolean active, boolean completed);

}