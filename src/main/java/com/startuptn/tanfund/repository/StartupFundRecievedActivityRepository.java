package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupFundRecievedActivityModel;

@Repository
public interface StartupFundRecievedActivityRepository extends JpaRepository<StartupFundRecievedActivityModel, Long>  {

}
