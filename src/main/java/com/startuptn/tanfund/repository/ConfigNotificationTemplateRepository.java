package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.startuptn.tanfund.entitymodel.ConfigNotificationTemplateModel;

public interface ConfigNotificationTemplateRepository extends JpaRepository<ConfigNotificationTemplateModel, Long> {

	@Query(value = "SELECT * FROM confignotificationtemplate WHERE mode = :mode AND type = :type AND active = :active AND NOW() BETWEEN startdate AND enddate ORDER BY priority DESC LIMIT 1", nativeQuery = true)
	ConfigNotificationTemplateModel getByModeAndTypeAndActive(String mode, String type, boolean active);

}
