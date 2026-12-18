package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.UserRemoveLogModel;

@Repository
public interface UserRemoveLogRepository extends JpaRepository<UserRemoveLogModel, Long> {

}
