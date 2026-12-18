package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupCompetitorsModel;

@Repository
public interface StartupCompetitorsRepository extends JpaRepository<StartupCompetitorsModel, Long> {

	StartupCompetitorsModel findByIdAndActive(Long id, boolean b);

	List<StartupCompetitorsModel> findByStartupapplicationidAndActive(long id, boolean active);

}