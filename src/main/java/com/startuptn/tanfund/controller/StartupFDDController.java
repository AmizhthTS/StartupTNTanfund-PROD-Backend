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
import com.startuptn.tanfund.dto.StartupEvaluationStatusDTO;
import com.startuptn.tanfund.dto.StartupStatusDTO;
import com.startuptn.tanfund.dto.startup.fdd.FDDPriorityDocumentsDTO;
import com.startuptn.tanfund.dto.startup.fdd.StartupFddSection1DTO;
import com.startuptn.tanfund.dto.startup.fdd.StartupFddSection2DTO;
import com.startuptn.tanfund.service.StartupFDDService;

@RestController
@RequestMapping(value = "/startup")
public class StartupFDDController {

	@Autowired
	private StartupFDDService startupFDDService;

	@PostMapping(value = "/fdd/prioritydocuments/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> prioritydocumentssave(
			@RequestBody FDDPriorityDocumentsDTO fDDPriorityDocumentsDTO) {
		return startupFDDService.prioritydocumentssave(fDDPriorityDocumentsDTO);
	}

	@GetMapping(value = "/fdd/prioritydocuments/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<FDDPriorityDocumentsDTO> prioritydocumentsget() {
		return startupFDDService.prioritydocumentsGet();
	}

	@PostMapping(value = "/fdd/section/one/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupFddSection1Save(
			@RequestBody StartupFddSection1DTO startupFddSection1DTO) {
		return startupFDDService.startupFddSection1Save(startupFddSection1DTO);
	}

	@GetMapping(value = "/fdd/section/one/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupFddSection1DTO> startupFddSection1Get() {
		return startupFDDService.startupFddSection1Get();
	}

	@PostMapping(value = "/fdd/section/two/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupFddSection2Save(
			@RequestBody StartupFddSection2DTO startupFddSection2DTO) {
		return startupFDDService.startupFddSection2Save(startupFddSection2DTO);
	}

	@GetMapping(value = "/fdd/section/two/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupFddSection2DTO> startupFddSection2Get() {
		return startupFDDService.startupFddSection2Get();
	}

	@GetMapping(value = "/clarifications/status/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupStatusDTO> startupClarificationStatusGet(@RequestParam Long id) {
		return startupFDDService.startupClarificationStatusGetV2(id);
	} 
	@PostMapping(value = "/clarifications/evaluation/status/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupEvaluationStatusDTO> startupClarificationEvaluationStatusGet(@RequestBody StartupEvaluationStatusDTO startupEvaluationStatusDTO) {
		return startupFDDService.startupClarificationEvaluationStatusGet(startupEvaluationStatusDTO);
	}
}