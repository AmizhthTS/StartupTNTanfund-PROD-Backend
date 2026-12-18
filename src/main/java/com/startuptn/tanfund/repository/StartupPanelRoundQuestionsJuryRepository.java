package com.startuptn.tanfund.repository;

import java.time.ZonedDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsJuryModel;

import jakarta.transaction.Transactional;

@Repository
public interface StartupPanelRoundQuestionsJuryRepository
		extends JpaRepository<StartupPanelRoundQuestionsJuryModel, Long> {

	StartupPanelRoundQuestionsJuryModel findByPanelroundquestionsjuryidAndStartupidAndActive(long panelroundquesjuryid,
			long startupid, boolean active);

	StartupPanelRoundQuestionsJuryModel findByIdAndActive(long id, boolean active);

	List<StartupPanelRoundQuestionsJuryModel> findByPanelroundquestionsjuryidAndActive(long panelroundquesjuryid,
			boolean active);

	@Modifying
	@Query(value = "delete from startuppanelroundquestionsjury sprqj using panelroundquestionsjury prqj , panelroundjury prj, panelroundquestions prq, panelrounds prs "
			+ "where sprqj.panelroundquestionsjuryid = prqj.id and prqj.panelroundjuryid = prj.id and prqj.panelroundquestionsid = prq.id and "
			+ "prs.id = prj.panelroundsid and prs.id = prq.panelroundsid and sprqj.startupid =:startupid and sprqj.active =:active "
			+ "and prq.active =:active and prj.active =:active and prqj.active =:active and prs.active =:active and prs.partnerid =:partnerid", nativeQuery = true)
	void deleteByPanelroundquestionsjuryAndPanelroundjuryStartupidAndActive(long startupid, boolean active,
			long partnerid);

	List<StartupPanelRoundQuestionsJuryModel> findByStartupidAndActive(long id, boolean b);

	List<StartupPanelRoundQuestionsJuryModel> findByPanelroundquestionsjuryidInAndStartupidAndActive(
			List<Long> panelRoundsJuryQuestionsIdList, long id, boolean b);

	@Modifying
	@Transactional
	@Query(value = """
			    UPDATE startuppanelroundquestionsjury
			    SET active = false,
			        modifiedby = :username,
			        modifiedtimestamp = :currenttime
			    WHERE startuppanelroundquestionsjury.startupid = :startupid
			      AND startuppanelroundquestionsjury.active = true
			      AND startuppanelroundquestionsjury.panelroundquestionsjuryid IN (
			          SELECT panelroundquestionsjury.id
			          FROM panelroundquestionsjury
			          JOIN panelroundjury
			              ON panelroundquestionsjury.id = startuppanelroundquestionsjury.panelroundquestionsjuryid
			          JOIN panelrounds
			              ON panelroundjury.panelroundsid = panelrounds.id
			          WHERE panelroundquestionsjury.active = true
			            AND panelrounds.active = true
			            AND panelrounds.id = :panelroundid
			      )
			""", nativeQuery = true)
	int deactivateStartupPanelRoundQuestionsJury(Long startupid, long panelroundid, String username,
			ZonedDateTime currenttime);

	@Modifying
	@Transactional
	@Query(value = """
			    UPDATE startuppanelroundquestionsjury
			    SET remarks = null,
			        score = 0,
			        modifiedby = :username,
			        modifiedtimestamp = :currenttime
			    WHERE startuppanelroundquestionsjury.startupid = :startupid
			      AND startuppanelroundquestionsjury.active = true
			      AND startuppanelroundquestionsjury.panelroundquestionsjuryid IN (
			          SELECT panelroundquestionsjury.id
			          FROM panelroundquestionsjury
			          JOIN panelroundjury
			              ON panelroundquestionsjury.id = startuppanelroundquestionsjury.panelroundquestionsjuryid
			          JOIN panelrounds
			              ON panelroundjury.panelroundsid = panelrounds.id
			          WHERE panelroundquestionsjury.active = true
			            AND panelrounds.active = true
			            AND panelrounds.id = :panelroundid
			      )
			""", nativeQuery = true)
	int updateStartupPanelRoundQuestionsJury(Long startupid, long panelroundid, String username,
			ZonedDateTime currenttime);

	@Query(value = "select spqj.* " + "from startuppanelroundquestionsjury spqj "
			+ "join panelroundquestionsjury pqj on pqj.id = spqj.panelroundquestionsjuryid "
			+ "join panelroundquestions pq on pq.id = pqj.panelroundquestionsid " + "where spqj.startupid = :startupid "
			+ "and spqj.active = :active " + "and pqj.active = :active "
			+ "and pqj.panelroundjuryid = :panelRoundJuryId "
			+ "and pq.panelroundsid = :panelroundsid", nativeQuery = true)
	List<StartupPanelRoundQuestionsJuryModel> getByPanelRoundQuestionJuryAndStartupidAndActive(long panelroundsid,
			long panelRoundJuryId, long startupid, boolean active);

}