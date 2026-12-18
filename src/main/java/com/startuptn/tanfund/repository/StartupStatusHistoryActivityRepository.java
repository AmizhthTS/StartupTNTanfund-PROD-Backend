package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupStatusHistoryActivityModel;


@Repository
public interface StartupStatusHistoryActivityRepository extends JpaRepository<StartupStatusHistoryActivityModel,  Long>{

}
