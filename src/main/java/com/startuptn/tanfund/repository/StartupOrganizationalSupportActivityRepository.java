package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupOrganizationalSupportActivityModel;

@Repository
public interface StartupOrganizationalSupportActivityRepository
		extends JpaRepository<StartupOrganizationalSupportActivityModel, Long> {

}
