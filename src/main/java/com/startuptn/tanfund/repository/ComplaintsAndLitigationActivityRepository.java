package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.ComplaintsAndLitigationActivityModel;


@Repository
public interface ComplaintsAndLitigationActivityRepository extends JpaRepository<ComplaintsAndLitigationActivityModel, Long>{

}
