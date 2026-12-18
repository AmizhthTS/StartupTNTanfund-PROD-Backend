package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.startuptn.tanfund.entitymodel.StartupDinDetailsModel;

public interface StartupDinDetailsRepository extends JpaRepository<StartupDinDetailsModel, Long> {

	StartupDinDetailsModel findByIdAndActive(long id, boolean active);

	List<StartupDinDetailsModel> findByStartupapplicationidAndActive(long id, boolean b);

}
