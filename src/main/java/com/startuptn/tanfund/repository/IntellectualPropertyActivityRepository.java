package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.IntellectualPropertyActivityModel;


@Repository
public interface IntellectualPropertyActivityRepository extends JpaRepository<IntellectualPropertyActivityModel, Long>{

}
