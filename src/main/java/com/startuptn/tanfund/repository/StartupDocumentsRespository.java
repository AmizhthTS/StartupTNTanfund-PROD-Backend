package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupDocumentsModel;

@Repository
public interface StartupDocumentsRespository extends JpaRepository<StartupDocumentsModel, Integer> {

	StartupDocumentsModel findByIdAndActive(long id, boolean active);

	StartupDocumentsModel findByStartupidAndActive(long startupId, boolean active);
	
	void deleteByStartupid(long id);

	void deleteByStartupidAndActive(long id, boolean b);
	

}