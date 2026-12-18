package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupProductsActivityModel;

@Repository
public interface StartupProductsActivityRepository extends JpaRepository<StartupProductsActivityModel, Integer> {

}
