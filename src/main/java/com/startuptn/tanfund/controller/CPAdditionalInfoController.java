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

import com.startuptn.tanfund.dto.AdditionalInfoListDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.startup.StartupAdditionalInfoDTO;
import com.startuptn.tanfund.service.CPAdditionalInfoService;

@RestController
@RequestMapping(value = "/cp")
public class CPAdditionalInfoController {

	@Autowired
	private CPAdditionalInfoService cPAdditionalInfoService;

	@PostMapping(value = "/partner/additionalinfo/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> additionalInfoSave(@RequestBody StartupAdditionalInfoDTO startupsSaveDTO) {
		return cPAdditionalInfoService.partnerAdditionalInfoSave(startupsSaveDTO);
	}

	@PostMapping(value = "/partner/startups/additionalinfo/history", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<AdditionalInfoListDTO> additionalInfoHistory(
			@RequestBody AdditionalInfoListDTO additionalInfoListDTO) {
		return cPAdditionalInfoService.partnerAdditionalInfoHistory(additionalInfoListDTO);
	}

	@PostMapping(value = "/partner/startups/additionalinfo/resubmit", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> additionalInfoResubmit(
			@RequestBody StartupAdditionalInfoDTO startupAdditionalInfoDTO) {
		return cPAdditionalInfoService.partnerAdditionalInfoResubmit(startupAdditionalInfoDTO);
	}

	@PostMapping(value = "/partner/startups/additionalinfo/status/save", produces = {
			MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> additionalInfoStatusSave(
			@RequestBody StartupAdditionalInfoDTO startupAdditionalInfoDTO) {
		return cPAdditionalInfoService.partnerAdditionalInfoStatusSave(startupAdditionalInfoDTO);
	}

	@GetMapping(value = "partner/additionalinfo/get")
	public ResponseEntity<StartupAdditionalInfoDTO> partnerAdditionalInfoGet(@RequestParam Long id) {
		return cPAdditionalInfoService.partnerAdditionalInfoGet(id);
	}

	@PostMapping(value = "/startup/additionalinfo/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupadditionalInfoSave(
			@RequestBody StartupAdditionalInfoDTO startupsSaveDTO) {
		return cPAdditionalInfoService.startupadditionalInfoSave(startupsSaveDTO);
	}

	@GetMapping(value = "/startup/additionalinfo/get")
	public ResponseEntity<StartupAdditionalInfoDTO> additionalInfoGet(@RequestParam Long id) {
		return cPAdditionalInfoService.startupAdditionalInfoGet(id);
	}

	@PostMapping(value = "/startup/additionalinfo/history", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<AdditionalInfoListDTO> startupadditionalInfoHistory(
			@RequestBody AdditionalInfoListDTO additionalInfoListDTO) {
		return cPAdditionalInfoService.startupadditionalInfoHistory(additionalInfoListDTO);
	}

	@PostMapping(value = "/scstadmin/additionalinfo/history", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<AdditionalInfoListDTO> scstAdminCpAdditionalInfoHistory(
			@RequestBody AdditionalInfoListDTO additionalInfoListDTO) {
		return cPAdditionalInfoService.scstAdminCpAdditionalInfoHistory(additionalInfoListDTO);
	}

	@PostMapping(value = "/partner/propose/action/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> proposeActionSave(
			@RequestBody StartupAdditionalInfoDTO startupAdditionalInfoDTO) {
		return cPAdditionalInfoService.partnerProposeActionSave(startupAdditionalInfoDTO);
	}

}