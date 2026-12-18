package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupBusinessCustomerActivityModel;


@Repository
public interface StartupBusinessCustomerActivityRepository extends JpaRepository<StartupBusinessCustomerActivityModel , Long> {

}
