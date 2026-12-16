package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupPmtNotificationModel;

@Repository
public interface StartupPmtNotificationRepository extends JpaRepository<StartupPmtNotificationModel, Long> {

	StartupPmtNotificationModel findByActiveAndMilestoneidAndStatus(boolean active, long milestoneId, int status);

	StartupPmtNotificationModel findByActiveAndMilestoneid(boolean active, long milestoneId);

	StartupPmtNotificationModel findByActiveAndMilestoneidAndStatusAndCurrentstatus(boolean active, long milestoneId,
			int status, int currentStatus);
}
