package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.startuptn.tanfund.entitymodel.StartupTeamDetailsModel;

public interface StartupTeamDetailsRepository extends JpaRepository<StartupTeamDetailsModel, Long> {
	StartupTeamDetailsModel findByIdAndActive(long id, boolean active);

	List<StartupTeamDetailsModel> findByStartupapplicationidAndActive(long id, boolean b);
}
