package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.startuptn.tanfund.entitymodel.DropDownConfigModel;

public interface DropDownConfigRepository extends JpaRepository<DropDownConfigModel, Long> {

	@Query(value = "SELECT id, key, json, priority, startdate, enddate, active, createdby, createdtimestamp FROM dropdownconfig "
			+ "WHERE active = :active AND key = :key AND NOW() BETWEEN startdate AND enddate ORDER BY priority DESC LIMIT 1", nativeQuery = true)
	DropDownConfigModel getJsonByKey(@Param("key") String key, @Param("active") boolean active);
}
