package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.UsersMeetingActivityModel;

@Repository
public interface UsersMeetingActivityRepository extends JpaRepository<UsersMeetingActivityModel, Long>{

}
