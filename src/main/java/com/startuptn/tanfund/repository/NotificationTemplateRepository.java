package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.NotificationTemplateModel;

@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplateModel, Long> {

	@Query(value = "SELECT * FROM notificationtemplate WHERE mode = :mode AND type = :type AND active = :active AND NOW() BETWEEN startdate AND enddate ORDER BY priority DESC LIMIT 1", nativeQuery = true)
	NotificationTemplateModel getByModeAndTypeAndActive(@Param("mode") String mode, @Param("type") String type,
			@Param("active") Boolean active);

	@Query(value = "SELECT * FROM notificationtemplate WHERE mode = :mode AND type = :type AND active = :active AND NOW() BETWEEN startdate AND enddate", nativeQuery = true)
	List<NotificationTemplateModel> getTemplateList(@Param("mode") String mode, @Param("type") String type,
			@Param("active") Boolean active);

}