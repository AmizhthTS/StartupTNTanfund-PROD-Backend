package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.ImmovablePropertyActivityModel;


@Repository
public interface ImmovablePropertyActivityRepository extends JpaRepository<ImmovablePropertyActivityModel, Long>{

}
