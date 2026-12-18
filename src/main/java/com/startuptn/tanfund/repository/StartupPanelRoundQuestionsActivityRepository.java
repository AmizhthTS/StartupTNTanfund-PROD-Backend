package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsActivityModel;

@Repository
public interface StartupPanelRoundQuestionsActivityRepository extends JpaRepository<StartupPanelRoundQuestionsActivityModel, Long>{

}
