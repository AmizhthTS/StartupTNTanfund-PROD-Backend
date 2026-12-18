package com.startuptn.tanfund.repository.tanseed;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.tanseed.StartupApplicationTanseedModel;

import jakarta.transaction.Transactional;

@Repository
public interface StartupApplicationTanseedRepository extends JpaRepository<StartupApplicationTanseedModel, Long>,
		JpaSpecificationExecutor<StartupApplicationTanseedModel> {

	StartupApplicationTanseedModel findByUseridAndActive(long userid, boolean active);

	StartupApplicationTanseedModel findByIdAndActive(long id, boolean active);

	@Query(value = "select id from startupapplicationtanseed where active = :active and accepttermsandconditions =:accepttermsandconditions and accepttanseedterms=:acceptTanseedTerms", nativeQuery = true)
	List<Long> getIdsByActiveAndAccepttermsandconditionsAndAccepttanseedterms(boolean active,
			boolean accepttermsandconditions, Boolean acceptTanseedTerms);

	@Query(value = "select userid from startupapplicationtanseed where active = :active and accepttermsandconditions =:accepttermsandconditions and accepttanseedterms=:acceptTanseedTerms", nativeQuery = true)
	List<Long> getUserIdsByActiveAndAccepttermsandconditionsAndAccepttanseedterms(boolean active,
			boolean accepttermsandconditions, Boolean acceptTanseedTerms);

	StartupApplicationTanseedModel findByUserid(long startupid);

	Page<StartupApplicationTanseedModel> findByAccepttanseedtermsAndTanseedassAndStartupcategoryAndSectorIn(boolean b,
			boolean associatedList, String startupCategory, List<String> sectors, Pageable paging);

	Page<StartupApplicationTanseedModel> findByAccepttanseedtermsAndTanseedassAndStartupcategory(boolean b,
			boolean associatedList, String startupCategory, Pageable paging);

	Page<StartupApplicationTanseedModel> findByAccepttanseedtermsAndTanseedassAndSectorIn(boolean b,
			boolean associatedList, List<String> sectors, Pageable paging);

	Page<StartupApplicationTanseedModel> findByAccepttanseedtermsAndTanseedass(boolean b, boolean associatedList,
			Pageable paging);

	@Modifying
	@Transactional
	@Query(value = "UPDATE startuppartner " + "SET active = false " + "FROM startupapplicationtanseed "
			+ "WHERE startupapplicationtanseed.userid = startuppartner.startupid", nativeQuery = true)
	void deactivatestartuppartner();

	@Modifying
	@Transactional
	@Query(value = "UPDATE partnerjury " + "SET active = false " + "FROM startuppartner "
			+ "JOIN startupapplicationtanseed " + "ON startupapplicationtanseed.userid = startuppartner.startupid "
			+ "WHERE partnerjury.partnerorinvestorid = startuppartner.partnerorinvestorid "
			+ "AND startuppartner.fund LIKE '%tanseed%'", nativeQuery = true)
	void deactivatePartnerJury();

	@Modifying
	@Transactional
	@Query(value = "UPDATE partneradminjury " + "SET active = false " + "FROM partnerjury " + "JOIN startuppartner "
			+ "ON partnerjury.partnerorinvestorid = startuppartner.partnerorinvestorid "
			+ "JOIN startupapplicationtanseed " + "ON startupapplicationtanseed.userid = startuppartner.startupid "
			+ "WHERE partneradminjury.juryid = partnerjury.juryid "
			+ "AND startuppartner.fund LIKE '%tanseed%'", nativeQuery = true)
	void deactivatePartnerAdminJury();

	@Modifying
	@Transactional
	@Query(value = "UPDATE panelrounds " + "SET active = false " + "FROM startuppartner "
			+ "JOIN startupapplicationtanseed " + "ON startupapplicationtanseed.userid = startuppartner.startupid "
			+ "WHERE panelrounds.partnerid = startuppartner.partnerorinvestorid "
			+ "AND startuppartner.fund LIKE '%tanseed%'", nativeQuery = true)
	void deactivatePanelRound();

	@Modifying
	@Transactional
	@Query(value = "UPDATE panelroundquestions " + "SET active = false " + "FROM panelrounds " + "JOIN startuppartner "
			+ "ON panelrounds.partnerid = startuppartner.partnerorinvestorid " + "JOIN startupapplicationtanseed "
			+ "ON startupapplicationtanseed.userid = startuppartner.startupid "
			+ "WHERE panelroundquestions.panelroundsid = panelrounds.id "
			+ "AND startuppartner.fund LIKE '%tanseed%'", nativeQuery = true)
	void deactivatePanelRoundQuestions();

	@Modifying
	@Transactional
	@Query(value = "UPDATE panelroundjury " + "SET active = false " + "FROM panelrounds " + "JOIN startuppartner "
			+ "ON panelrounds.partnerid = startuppartner.partnerorinvestorid " + "JOIN startupapplicationtanseed "
			+ "ON startupapplicationtanseed.userid = startuppartner.startupid "
			+ "WHERE panelroundjury.panelroundsid = panelrounds.id "
			+ "AND startuppartner.fund LIKE '%tanseed%'", nativeQuery = true)
	void deactivatePanelRoundJury();

	@Modifying
	@Transactional
	@Query(value = "UPDATE panelroundquestionsjury " + "SET active = false " + "FROM panelroundjury "
			+ "JOIN panelrounds " + "    ON panelroundjury.panelroundsid = panelrounds.id " + "JOIN startuppartner "
			+ "    ON panelrounds.partnerid = startuppartner.partnerorinvestorid " + "JOIN startupapplicationtanseed "
			+ "    ON startuppartner.startupid = startupapplicationtanseed.userid " + "JOIN panelroundquestions "
			+ "    ON panelroundquestions.panelroundsid = panelrounds.id "
			+ "WHERE panelroundquestionsjury.panelroundjuryid = panelroundjury.id "
			+ "  AND startuppartner.fund LIKE '%tanseed%'", nativeQuery = true)
	void deactivatePanelRoundQuestionsJury();

	@Modifying
	@Transactional
	@Query(value = "UPDATE startuppanelroundquestionsjury " + "SET active = false " + "FROM panelroundquestionsjury "
			+ "JOIN panelroundjury " + "ON panelroundquestionsjury.panelroundjuryid = panelroundjury.id "
			+ "JOIN panelrounds " + "ON panelroundjury.panelroundsid = panelrounds.id " + "JOIN startuppartner "
			+ "ON panelrounds.partnerid = startuppartner.partnerorinvestorid " + "JOIN startupapplicationtanseed "
			+ "ON startupapplicationtanseed.userid = startuppartner.startupid "
			+ "WHERE startuppartner.fund LIKE '%tanseed%' "
			+ "AND panelrounds.partnerid = startuppartner.partnerorinvestorid "
			+ "AND panelroundjury.panelroundsid = panelrounds.id"
			+" AND panelroundquestionsjury.panelroundjuryid = panelroundjury.id "
			+" AND startuppanelroundquestionsjury.panelroundquestionsjuryid = panelroundquestionsjury.id ", nativeQuery = true)
	void deactivateStartupPanelRoundQuestionsJury();

	@Modifying
	@Transactional
	@Query(value = "UPDATE startuppanelround " + "SET active = false " + "FROM panelrounds "
			+ "JOIN startuppartner ON panelrounds.partnerid = startuppartner.partnerorinvestorid "
			+ "JOIN startupapplicationtanseed ON startupapplicationtanseed.userid = startuppartner.startupid "
			+ "WHERE startuppartner.fund LIKE '%tanseed%' "
			+ "AND panelrounds.partnerid = startuppartner.partnerorinvestorid "
			+ "AND startuppanelround.panelroundsid = panelrounds.id "
			+ "AND startuppanelround.startupid=startupapplicationtanseed.userid", nativeQuery = true)
	void deactivateStartupPanelRound();

	@Modifying
	@Transactional
	@Query(value = "UPDATE startupjury " + "SET active = false " + "FROM partnerjury " + "JOIN startuppartner "
			+ "    ON partnerjury.partnerorinvestorid = startuppartner.partnerorinvestorid "
			+ "JOIN startupapplicationtanseed " + "    ON startupapplicationtanseed.userid = startuppartner.startupid "
			+ "WHERE startupjury.juryid = partnerjury.juryid " + "AND startuppartner.fund LIKE '%tanseed%' "
			+ "AND startupjury.startupid = startupapplicationtanseed.userid;", nativeQuery = true)
	void deactivateStartupJury();

	@Modifying
	@Transactional
	@Query(value = "UPDATE startuppanelroundjury " + "SET active = false " + "FROM panelroundjury "
			+ "JOIN panelrounds ON panelroundjury.panelroundsid = panelrounds.id "
			+ "JOIN startuppartner ON panelrounds.partnerid = startuppartner.partnerorinvestorid "
			+ "JOIN startupapplicationtanseed ON startupapplicationtanseed.userid = startuppartner.startupid "
			+ "WHERE startuppartner.fund LIKE '%tanseed%' "
			+ "AND panelrounds.partnerid = startuppartner.partnerorinvestorid "
			+ "AND panelroundjury.panelroundsid = panelrounds.id "
			+ "AND startuppanelroundjury.startupid = startupapplicationtanseed.userid", nativeQuery = true)
	void deactivateStartupPanelJury();

	@Modifying
	@Transactional
	@Query(value = "UPDATE startuppanelroundquestions " + "SET active = false " + "FROM panelroundquestions "
			+ "JOIN panelrounds " + "    ON panelroundquestions.panelroundsid = panelrounds.id "
			+ "JOIN startuppartner " + "    ON panelrounds.partnerid = startuppartner.partnerorinvestorid "
			+ "JOIN startupapplicationtanseed " + "    ON startupapplicationtanseed.userid = startuppartner.startupid "
			+ "WHERE startuppartner.fund LIKE '%tanseed%' "
			+ "  AND panelrounds.partnerid = startuppartner.partnerorinvestorid "
			+ "  AND startuppanelroundquestions.startupid = startupapplicationtanseed.userid", nativeQuery = true)
	void deactivateStartupPanelRoundQuestions();

	@Query(value = "select userid from startupapplicationtanseed where accepttanseedterms =:active and active =:active and startupcategory =:category and sector in (:sectors) and userid in (:ids)", nativeQuery = true)
	List<Long> getStartupIdsByCategoryAndSector(boolean active, String category, List<String> sectors, List<Long> ids);

	@Query(value = "select userid from startupapplicationtanseed where accepttanseedterms =:active and active =:active and startupcategory = :category and userid in (:ids)", nativeQuery = true)
	List<Long> getStartupIdsByCategory(boolean active, String category, List<Long> ids);

	@Query(value = "select userid from startupapplicationtanseed where accepttanseedterms =:active and active =:active and sector in (:sectors) and userid in (:ids)", nativeQuery = true)
	List<Long> getStartupIdsBySector(boolean active, List<String> sectors, List<Long> ids);

	@Modifying
	@Transactional
	@Query(value = "UPDATE startuppanelroundquestions " + "SET active = false " + "FROM panelroundquestions "
			+ "JOIN panelrounds ON panelroundquestions.panelroundsid = panelrounds.id "
			+ "JOIN startuppartner ON panelrounds.partnerid = :partnerorinvestorid "
			+ "JOIN startupapplicationtanseed ON startupapplicationtanseed.userid = startuppartner.startupid "
			+ "WHERE startuppartner.fund LIKE '%tanseed%' " + "AND panelrounds.partnerid = :partnerorinvestorid "
			+ "AND startuppanelroundquestions.startupid = :startupId " + "AND startuppanelroundquestions.active = true "
			+ // Ensuring active check for startuppanelroundquestions
			"AND panelroundquestions.active = true " + // Ensuring active check for panelroundquestions
			"AND panelrounds.active = true " + // Ensuring active check for panelrounds
			"AND startuppartner.active = true " + // Ensuring active check for startuppartner
			"AND startupapplicationtanseed.active = true", nativeQuery = true)
	void deactivateStartupPanelRoundQuestionsByStartupIdAndPartnerId(long startupId, long partnerorinvestorid);

	@Modifying
	@Transactional
	@Query(value = "UPDATE startuppanelroundjury " + "SET active = false " + "FROM panelroundjury "
			+ "JOIN panelrounds ON panelroundjury.panelroundsid = panelrounds.id "
			+ "JOIN startuppartner ON panelrounds.partnerid = :partnerorinvestorid "
			+ "JOIN startupapplicationtanseed ON startupapplicationtanseed.userid = startuppartner.startupid "
			+ "WHERE startuppartner.fund LIKE '%tanseed%' " + "AND panelrounds.partnerid = :partnerorinvestorid "
			+ "AND panelroundjury.panelroundsid = panelrounds.id " + "AND startuppanelroundjury.startupid = :startupId "
			+ "AND startuppanelroundjury.active = true " + // Active check for startuppanelroundjury
			"AND panelroundjury.active = true " + // Active check for panelroundjury
			"AND panelrounds.active = true " + // Active check for panelrounds
			"AND startuppartner.active = true " + // Active check for startuppartner
			"AND startupapplicationtanseed.active = true", nativeQuery = true)
	void deactivateStartupPanelJuryByStartupIdAndPartnerId(long startupId, long partnerorinvestorid);

	@Modifying
	@Transactional
	@Query(value = "UPDATE startupjury " + "SET active = false " + "FROM partnerjury "
			+ "JOIN startuppartner ON partnerjury.partnerorinvestorid = :partnerorinvestorid "
			+ "JOIN startupapplicationtanseed ON startupapplicationtanseed.userid = :startupId "
			+ "WHERE startupjury.juryid = partnerjury.juryid " + "AND startuppartner.fund LIKE '%tanseed%' "
			+ "AND startupjury.startupid = :startupId " + "AND startupjury.active = true " + // Active check for
																								// startupjury
			"AND partnerjury.active = true " + "AND startuppartner.active = true " + // Active check for startuppartner
			"AND startupapplicationtanseed.active = true", nativeQuery = true)
	void deactivateStartupJuryByStartupIdAndPartnerId(long startupId, long partnerorinvestorid);

	@Modifying
	@Transactional
	@Query(value = "UPDATE startuppanelround " + "SET active = false " + "FROM panelrounds "
			+ "JOIN startuppartner ON panelrounds.partnerid = :partnerorinvestorid "
			+ "JOIN startupapplicationtanseed ON startupapplicationtanseed.userid = :startupId "
			+ "WHERE startuppartner.fund LIKE '%tanseed%' " + "AND panelrounds.partnerid = :partnerorinvestorid "
			+ "AND startuppanelround.panelroundsid = panelrounds.id " + "AND startuppanelround.startupid = :startupId "
			+ "AND startuppanelround.active = true " + // Active check for startuppanelround
			"AND panelrounds.active = true " + // Active check for panelrounds
			"AND startuppartner.active = true " + // Active check for startuppartner
			"AND startupapplicationtanseed.active = true", nativeQuery = true)
	void deactivateStartupPanelRoundByStartupIdAndPartnerId(long startupId, long partnerorinvestorid);

	@Modifying
	@Transactional
	@Query(value = "UPDATE startuppanelroundquestionsjury " + "SET active = false " + "FROM panelroundquestionsjury "
			+ "JOIN panelroundjury ON panelroundquestionsjury.panelroundjuryid = panelroundjury.id "
			+ "JOIN panelrounds ON panelroundjury.panelroundsid = panelrounds.id "
			+ "JOIN startuppartner ON panelrounds.partnerid = :partnerorinvestorid "
			+ "JOIN startupapplicationtanseed ON startupapplicationtanseed.userid = :startupId "
			+ "WHERE startuppartner.fund LIKE '%tanseed%' " + "AND panelrounds.partnerid = :partnerorinvestorid "
			+ "AND panelroundjury.panelroundsid = panelrounds.id "
			+ "AND startuppanelroundquestionsjury.startupid = :startupId "
			+ "AND startuppanelroundquestionsjury.active = true " + // Active check for startuppanelroundquestionsjury
			"AND panelroundquestionsjury.active = true " + // Active check for panelroundquestionsjury
			"AND panelroundjury.active = true " + // Active check for panelroundjury
			"AND panelrounds.active = true " + // Active check for panelrounds
			"AND startuppartner.active = true " + // Active check for startuppartner
			"AND startupapplicationtanseed.active = true", nativeQuery = true)
	void deactivateStartupPanelRoundQuestionsJuryByStartupIdAndPartnerId(long startupId, long partnerorinvestorid);

}