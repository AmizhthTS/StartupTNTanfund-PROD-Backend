package com.startuptn.tanfund.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.startuptn.tanfund.dto.AdminRemarksPageDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupListDTO;
import com.startuptn.tanfund.dto.startup.StartupAdditionalInfoDTO;
import com.startuptn.tanfund.service.MentorshipService;

@RestController
@RequestMapping(value = "/mentorship")
public class MentorshipController {

	@Autowired
	private MentorshipService mentorshipService;

	@PostMapping(value = "/scst/status/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> scstMentorshipStatusSave(
			@RequestBody StartupAdditionalInfoDTO startupAdditionalInfoDTO) {
		return mentorshipService.scstMentorshipStatusSaveV3(startupAdditionalInfoDTO);
	}

	@PostMapping(value = "/scst/startup/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupListDTO> scstMentorshipStatuslist(@RequestBody StartupListDTO startupListDTO) {
		return mentorshipService.scstMentorshipStatuslistV2(startupListDTO);
	}

	@PostMapping(value = "/scst/admin/status/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> scstAdminMentorshipStatusSave(
			@RequestBody StartupAdditionalInfoDTO startupAdditionalInfoDTO) {
		return mentorshipService.scstMentorshipAdminStatusSave(startupAdditionalInfoDTO);
	}

	@PostMapping(value = "/scst/admin/startup/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupListDTO> scstMentorshipAdminStartuplist(@RequestBody StartupListDTO startupListDTO) {
		return mentorshipService.scstMentorshipAdminStartuplist(startupListDTO);
	}

	@PostMapping(value = "/scst/remarks/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<AdminRemarksPageDTO> scstMentorRemarksList(
			@RequestBody AdminRemarksPageDTO adminRemarksPageDTO) {
		return mentorshipService.scstMentorRemarksList(adminRemarksPageDTO);
	}

}