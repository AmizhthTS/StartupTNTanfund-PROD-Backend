package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.PanelRoundsActivityModel;

@Repository
public interface PanelRoundsActivityRepository extends JpaRepository<PanelRoundsActivityModel, Long>{

}
