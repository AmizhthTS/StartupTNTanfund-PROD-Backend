package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupFoundersActivityModel;

@Repository
public interface StartupFoundersActivityRepository extends JpaRepository<StartupFoundersActivityModel, Long> {

}
