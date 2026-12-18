package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupDocumentsActivityModel;


@Repository
public interface StartupDocumentsActivityRepository extends JpaRepository<StartupDocumentsActivityModel , Long>{

}
