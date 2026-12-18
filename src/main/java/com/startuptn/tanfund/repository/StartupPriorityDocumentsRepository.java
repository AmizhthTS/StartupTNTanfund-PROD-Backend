package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.fdd.StartupPriorityDocuments;

@Repository
public interface StartupPriorityDocumentsRepository extends JpaRepository<StartupPriorityDocuments, Long> {

	StartupPriorityDocuments findByStartupapplicationidAndActive(long id, boolean b);

}