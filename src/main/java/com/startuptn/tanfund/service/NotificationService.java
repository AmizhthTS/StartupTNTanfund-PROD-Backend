package com.startuptn.tanfund.service;

import org.springframework.http.ResponseEntity;

import com.startuptn.tanfund.dto.NotificationDTO;
import com.startuptn.tanfund.dto.ThresholdAlertDTO;

public interface NotificationService {

	ResponseEntity<NotificationDTO> list();

	ResponseEntity<ThresholdAlertDTO> scstAdminThresholdAlert();

}
