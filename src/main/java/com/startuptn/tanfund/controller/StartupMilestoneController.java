package com.startuptn.tanfund.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupMilestoneDTO;
import com.startuptn.tanfund.dto.StartupMilestoneDashboardDTO;
import com.startuptn.tanfund.dto.StartupMilestoneListDTO;
import com.startuptn.tanfund.service.StartupMilestoneService;

@RestController
@RequestMapping(value = "/milestone")
public class StartupMilestoneController {

	@Autowired
	private StartupMilestoneService startupMilestoneService;

	@PostMapping(value = "/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> save(@RequestBody StartupMilestoneDTO startupMilestoneDTO) {
		return startupMilestoneService.save(startupMilestoneDTO);
	}

	@PostMapping(value = "/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupMilestoneListDTO> list(@RequestBody StartupMilestoneListDTO startupMilestoneListDTO) {
		return startupMilestoneService.list(startupMilestoneListDTO);
	}

	@GetMapping(value = "/dashboard")
	public ResponseEntity<StartupMilestoneDashboardDTO> dashboard(@RequestParam long id) {
		return startupMilestoneService.dashboard(id);
	}

	@GetMapping(value = "/delete")
	public ResponseEntity<ResponseDTO> delete(@RequestParam long id) {
		return startupMilestoneService.delete(id);
	}

	@GetMapping(value = "/get")
	public ResponseEntity<StartupMilestoneDTO> get(@RequestParam long id) {
		return startupMilestoneService.get(id);
	}

	@PostMapping(value = "/favourite/save")
	public ResponseEntity<ResponseDTO> favouriteSave(@RequestBody StartupMilestoneDTO startupMilestoneDTO) {
		return startupMilestoneService.favouriteSave(startupMilestoneDTO);
	}

	@PostMapping(value = "/edit/request")
	public ResponseEntity<ResponseDTO> editRequest(@RequestBody StartupMilestoneDTO startupMilestoneDTO) {
		return startupMilestoneService.editRequest(startupMilestoneDTO);
	}
	
	@PostMapping(value = "/edit/approve")
	public ResponseEntity<ResponseDTO> editApproval(@RequestBody StartupMilestoneDTO startupMilestoneDTO) {
		return startupMilestoneService.editApproval(startupMilestoneDTO);
	}
}
