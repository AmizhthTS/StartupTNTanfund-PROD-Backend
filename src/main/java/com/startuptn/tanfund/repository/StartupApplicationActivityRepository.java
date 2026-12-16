package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupApplicationActivityModel;

@Repository
public interface StartupApplicationActivityRepository extends JpaRepository<StartupApplicationActivityModel, Long> {

}
