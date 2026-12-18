package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.ExcelActivityModel;

@Repository
public interface ExcelActivityRepository extends JpaRepository<ExcelActivityModel, Integer> {

}
