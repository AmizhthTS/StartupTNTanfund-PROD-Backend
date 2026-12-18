package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.fdd.StartupFddDetailsActivityModel;

@Repository
public interface StartupFddDetailsActivityRepository extends JpaRepository<StartupFddDetailsActivityModel, Long>{

}
