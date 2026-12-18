package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupPanelRoundActivityModel;

@Repository
public interface StartupPanelRoundActivityRepository extends JpaRepository<StartupPanelRoundActivityModel, Long>{

}
