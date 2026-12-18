package com.startuptn.tanfund.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.WorkflowActivityModel;

@Repository
public interface WorkflowActivityRepository extends JpaRepository<WorkflowActivityModel, Integer> {

	Page<WorkflowActivityModel> findByStartupidAndActive(long id, boolean active, Pageable paging);

	Page<WorkflowActivityModel> findByStartupidAndTypeAndActive(long id, String type, boolean active, Pageable paging);

}