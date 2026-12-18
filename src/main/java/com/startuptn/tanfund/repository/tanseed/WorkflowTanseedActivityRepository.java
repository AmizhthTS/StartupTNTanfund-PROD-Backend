package com.startuptn.tanfund.repository.tanseed;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.tanseed.WorkflowTanseedActivityModel;

@Repository
public interface WorkflowTanseedActivityRepository extends JpaRepository<WorkflowTanseedActivityModel, Integer> {

}
