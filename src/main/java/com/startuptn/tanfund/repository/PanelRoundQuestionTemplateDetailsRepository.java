package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.startuptn.tanfund.entitymodel.PanelRoundQuestionTemplateDetailsModel;

public interface PanelRoundQuestionTemplateDetailsRepository extends JpaRepository<PanelRoundQuestionTemplateDetailsModel, Long>{

	List<PanelRoundQuestionTemplateDetailsModel> findByPanelroundquestiontemplateidAndActive(long id, boolean active);

}
