package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.ScheduledJobLogModel;

@Repository
public interface ScheduledJobLogRepository extends JpaRepository<ScheduledJobLogModel, Long> {

}
