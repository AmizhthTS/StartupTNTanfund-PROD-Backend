package com.startuptn.tanfund.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.fdd.StartupFddDetailsModel;

@Repository
public interface StartupFddDetailsRepository extends JpaRepository<StartupFddDetailsModel, Long> {

	StartupFddDetailsModel findByStartupapplicationidAndActive(long id, boolean b);
	void deleteByStartupapplicationid(long id);

	void deleteByStartupapplicationidAndActive(long id, boolean b);

}