package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupLddDetailsModel;

@Repository
public interface StartupLddDetailsRepository extends JpaRepository<StartupLddDetailsModel, Long> {

	StartupLddDetailsModel findByStartupapplicationidAndActive(long id, boolean active);

	StartupLddDetailsModel findByIdAndActive(long id, boolean active);
	
	void deleteByStartupapplicationid(long id);

	void deleteByStartupapplicationidAndActive(long id, boolean b);

}
