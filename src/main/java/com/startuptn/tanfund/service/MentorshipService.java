package com.startuptn.tanfund.service;

import org.springframework.http.ResponseEntity;

import com.startuptn.tanfund.dto.AdminRemarksPageDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupListDTO;
import com.startuptn.tanfund.dto.startup.StartupAdditionalInfoDTO;

public interface MentorshipService {

	ResponseEntity<ResponseDTO> scstMentorshipStatusSaveV3(StartupAdditionalInfoDTO startupAdditionalInfoDTO);

	ResponseEntity<StartupListDTO> scstMentorshipStatuslistV2(StartupListDTO startupListDTO);

	ResponseEntity<ResponseDTO> scstMentorshipAdminStatusSave(StartupAdditionalInfoDTO startupAdditionalInfoDTO);

	ResponseEntity<StartupListDTO> scstMentorshipAdminStartuplist(StartupListDTO startupListDTO);

	ResponseEntity<AdminRemarksPageDTO> scstMentorRemarksList(AdminRemarksPageDTO adminRemarksPageDTO);
}