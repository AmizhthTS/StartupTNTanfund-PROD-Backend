package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.MaintenanceTemplateModel;

@Repository
public interface MaintenanceTemplateRepository extends JpaRepository<MaintenanceTemplateModel, Long> {

	@Query(value = "SELECT message FROM maintenancetemplate WHERE active = :active AND NOW() BETWEEN startdate AND enddate ORDER BY priority DESC LIMIT 1", nativeQuery = true)
	String getByStartDateEndDatePriority(@Param("active") boolean active);

}
