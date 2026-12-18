package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.ExistingAuditorAppointmentModel;

@Repository
public interface ExistingAuditorAppointmentRepository extends JpaRepository<ExistingAuditorAppointmentModel, Long> {

	ExistingAuditorAppointmentModel findByIdAndActive(long id, boolean active);

	List<ExistingAuditorAppointmentModel> findByStartupapplicationidAndActive(long startupAppId, boolean active);

}