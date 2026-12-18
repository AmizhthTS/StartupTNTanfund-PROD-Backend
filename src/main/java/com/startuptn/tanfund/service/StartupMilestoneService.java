package com.startuptn.tanfund.service;

import org.springframework.http.ResponseEntity;

import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupMilestoneDTO;
import com.startuptn.tanfund.dto.StartupMilestoneDashboardDTO;
import com.startuptn.tanfund.dto.StartupMilestoneListDTO;

public interface StartupMilestoneService {

	ResponseEntity<ResponseDTO> save(StartupMilestoneDTO startupMilestoneDTO);

	ResponseEntity<StartupMilestoneListDTO> list(StartupMilestoneListDTO startupMilestoneListDTO);

	ResponseEntity<StartupMilestoneDashboardDTO> dashboard(long id);

	ResponseEntity<ResponseDTO> delete(long id);

	ResponseEntity<StartupMilestoneDTO> get(long id);

	ResponseEntity<ResponseDTO> favouriteSave(StartupMilestoneDTO startupMilestoneDTO);
	
	ResponseEntity<ResponseDTO> editRequest(StartupMilestoneDTO startupMilestoneDTO);
	
	ResponseEntity<ResponseDTO> editApproval(StartupMilestoneDTO startupMilestoneDTO);
}
