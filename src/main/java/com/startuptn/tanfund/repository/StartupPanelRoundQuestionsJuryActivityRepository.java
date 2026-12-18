package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsJuryActivityModel;


@Repository
public interface StartupPanelRoundQuestionsJuryActivityRepository extends JpaRepository<StartupPanelRoundQuestionsJuryActivityModel, Long>{

}
