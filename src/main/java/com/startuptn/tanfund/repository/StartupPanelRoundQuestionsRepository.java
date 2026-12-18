package com.startuptn.tanfund.repository;

import java.time.ZonedDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsModel;

import jakarta.transaction.Transactional;

@Repository
public interface StartupPanelRoundQuestionsRepository extends JpaRepository<StartupPanelRoundQuestionsModel, Long> {

	StartupPanelRoundQuestionsModel findByIdAndActive(long id, boolean active);

	StartupPanelRoundQuestionsModel findByStartupidAndPanelroundquestionsidAndActive(long startupid,
			long panelroundquesid, boolean active);

	List<StartupPanelRoundQuestionsModel> findByPanelroundquestionsidAndActive(long panelroundquesid, boolean active);

	@Modifying
	@Query(value = "DELETE FROM startuppanelroundquestions sprq USING panelrounds pr, panelroundquestions prq WHERE sprq.panelroundquestionsid = prq.id AND prq.panelroundsid = pr.id "
			+ "AND sprq.startupid =:startupid AND sprq.active =:active AND pr.active =:active AND prq.active =:active AND pr.partnerid =:partnerid", nativeQuery = true)
	void deleteByPanelroundquestionidAndStartupidAndActive(long startupid, boolean active, long partnerid);

	List<StartupPanelRoundQuestionsModel> findByStartupidAndActive(long id, boolean b);

	List<StartupPanelRoundQuestionsModel> findByStartupidAndPanelroundquestionsidInAndActive(long id,
			List<Long> panelRoundsQuestionsIdList, boolean b);
	@Modifying
	@Transactional
	@Query(value = """
			UPDATE startuppanelroundquestions
			SET
			    answer = NULL,
			    modifiedby = :username,
			    modifiedtimestamp = :zonedDateTime
			FROM panelroundquestions
			JOIN panelrounds
			    ON panelroundquestions.panelroundsid = panelrounds.id
			WHERE
			    startuppanelroundquestions.startupid = :startupid
			    AND panelrounds.partnerid = :partnerid
			    AND panelrounds.active = true
			    AND panelroundquestions.panelroundsid = :panelroundsid
			    AND panelroundquestions.active = true
			    AND startuppanelroundquestions.panelroundquestionsid = panelroundquestions.id
			    AND startuppanelroundquestions.active = true
			""", nativeQuery = true)
	int updateStartupPanelRoundQuestionsRepository(long startupid, long panelroundsid, long partnerid, String username,
			ZonedDateTime zonedDateTime);
}