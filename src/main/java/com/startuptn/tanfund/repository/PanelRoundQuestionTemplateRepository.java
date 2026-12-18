package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.startuptn.tanfund.entitymodel.PanelRoundQuestionTemplateModel;

public interface PanelRoundQuestionTemplateRepository extends JpaRepository<PanelRoundQuestionTemplateModel, Long>{

	PanelRoundQuestionTemplateModel findByIdAndActive(long panelRoundQuestiontemplateId, boolean active);

}
