package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.MeetingLogModel;

@Repository
public interface MeetingLogRepository extends JpaRepository<MeetingLogModel, Long> {

}
