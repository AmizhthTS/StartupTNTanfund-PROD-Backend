package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.startuptn.tanfund.entitymodel.PanelRoundQuestionsJuryModel;

public interface PanelRoundQuestionsJuryRepository extends JpaRepository<PanelRoundQuestionsJuryModel, Long> {

	PanelRoundQuestionsJuryModel findByPanelroundquestionsidAndPanelroundjuryidAndActive(long panelroundquestionid,
			long panelroundjuryid, boolean active);

	List<PanelRoundQuestionsJuryModel> findByPanelroundquestionsidAndActive(long panelroundquestionid, boolean active);

	List<PanelRoundQuestionsJuryModel> findByPanelroundquestionsidAndActiveAndPanelroundjuryidIn(
			long panelroundquestionid, boolean active, List<Long> panelRoundjuryids);

	@Query(value = "SELECT id FROM panelroundquestionsjury WHERE panelroundjuryid IN (:panelRoundsJuryIdList) AND active = :active ORDER BY id ASC", nativeQuery = true)
	List<Long> getByActiveAndPanelroundJuryIdIn(List<Long> panelRoundsJuryIdList, boolean active);

	List<PanelRoundQuestionsJuryModel> findByPanelroundjuryidAndActive(long id, boolean b);

}