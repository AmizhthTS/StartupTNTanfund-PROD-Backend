package com.startuptn.tanfund.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.startuptn.tanfund.dto.NotificationDTO;
import com.startuptn.tanfund.dto.ThresholdAlertDTO;
import com.startuptn.tanfund.service.NotificationService;

@RestController
@RequestMapping(value = "/notification")
public class NotificationController {

	@Autowired
	private NotificationService notificationService;

	@GetMapping(value = "/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<NotificationDTO> list() {
		return notificationService.list();
	}

	@GetMapping(value = "/scst/admin/threshold/alert/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ThresholdAlertDTO> scstAdminThresholdAlert() {
		return notificationService.scstAdminThresholdAlert();
	}
}