package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.AgingNotificationConfigModel;

@Repository
public interface AgingNotificationConfigRepository extends JpaRepository<AgingNotificationConfigModel, Long> {

	@Query(value = """
			    SELECT days
			    FROM agingnotificationconfig
			    WHERE phase LIKE CONCAT('%', :phase, '%')
			    AND active = :active
			""", nativeQuery = true)
	Long getDaysByPhaseAndActive(String phase, boolean active);

}
