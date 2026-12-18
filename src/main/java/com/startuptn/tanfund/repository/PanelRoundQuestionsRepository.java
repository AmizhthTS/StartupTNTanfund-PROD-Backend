package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.startuptn.tanfund.entitymodel.PanelRoundQuestionsModel;

public interface PanelRoundQuestionsRepository extends JpaRepository<PanelRoundQuestionsModel, Long> {

	List<PanelRoundQuestionsModel> findByPanelroundsidAndActive(long panelroundid, boolean active);

	PanelRoundQuestionsModel findByIdAndActive(long id, boolean active);

	List<PanelRoundQuestionsModel> findByPanelroundsidAndActiveOrderByIdAsc(long id, boolean b);
	
	@Query(value = "select id from panelroundquestions where panelroundsid IN (:panelRoundsIdsList) and active = :active order by id asc", nativeQuery = true)
	List<Long> getByActiveAndPanelroundsidIn(boolean active, List<Long> panelRoundsIdsList);

}