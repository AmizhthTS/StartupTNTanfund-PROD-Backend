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
import com.startuptn.tanfund.dto.StartupAllDetailsDTO;
import com.startuptn.tanfund.dto.TanseedVersionActionsDTO;
import com.startuptn.tanfund.dto.startup.StartupBusinessStrategyDTO;
import com.startuptn.tanfund.dto.startup.StartupDeclarationDTO;
import com.startuptn.tanfund.dto.startup.StartupDetailsDTO;
import com.startuptn.tanfund.dto.startup.StartupFundingAndFinancialsDTO;
import com.startuptn.tanfund.dto.startup.StartupFundingUtilisationDTO;
import com.startuptn.tanfund.dto.startup.StartupIncubationAccProgramDTO;
import com.startuptn.tanfund.dto.startup.StartupProductAndMarketDTO;
import com.startuptn.tanfund.dto.startup.StartupSupportingDocDTO;
import com.startuptn.tanfund.dto.startup.StartupTeamDTO;
import com.startuptn.tanfund.dto.startup.StartupTractionAndAchievementDTO;
import com.startuptn.tanfund.service.StartupTanseedService;

@RestController
@RequestMapping(value = "/startup/tanseed")
public class StartupTanseedController {

	@Autowired
	private StartupTanseedService startupService;
	
	@GetMapping(value = "/alldetails/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupAllDetailsDTO> startupGetAllDetails() {
		return startupService.startupGetAllDetails();
	}
	
	@PostMapping(value = "/startupdetails/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupDetailsSave(@RequestBody StartupDetailsDTO startupDetailsDTO) {
		return startupService.startupDetailsSave(startupDetailsDTO);
	}

	@PostMapping(value = "/fundingandfinancials/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> fundingAndFinancialsSave(
			@RequestBody StartupFundingAndFinancialsDTO startupFundingAndFinancialsDTO) {
		return startupService.fundingAndFinancialsSave(startupFundingAndFinancialsDTO);
	}

	@PostMapping(value = "/team/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> teamSave(@RequestBody StartupTeamDTO startupTeamDTO) {
		return startupService.teamSave(startupTeamDTO);
	}

	@PostMapping(value = "/incubationaccprogram/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> incubationAccProgramSave(
			@RequestBody StartupIncubationAccProgramDTO startupIncubationAccProgramDTO) {
		return startupService.incubationAccProgramSave(startupIncubationAccProgramDTO);
	}

	@PostMapping(value = "/productandmarket/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> productAndMarketSave(
			@RequestBody StartupProductAndMarketDTO startupProductAndMarketDTO) {
		return startupService.productAndMarketSave(startupProductAndMarketDTO);
	}

	@PostMapping(value = "/businessstrategy/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> businessStrategySave(
			@RequestBody StartupBusinessStrategyDTO startupBusinessStrategyDTO) {
		return startupService.businessStrategySave(startupBusinessStrategyDTO);
	}

	@PostMapping(value = "/tractionandachievement/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> tractionAndAchievementSave(
			@RequestBody StartupTractionAndAchievementDTO startupTractionAndAchievementDTO) {
		return startupService.tractionAndAchievementSave(startupTractionAndAchievementDTO);
	}

	@PostMapping(value = "/fundingutilisation/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> fundingUtilisationSave(
			@RequestBody StartupFundingUtilisationDTO startupFundingUtilisationDTO) {
		return startupService.fundingUtilisationSave(startupFundingUtilisationDTO);
	}

	@PostMapping(value = "/supportingdocs/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> supportingDocsSave(
			@RequestBody StartupSupportingDocDTO startupSupportingDocDTO) {
		return startupService.supportingDocsSave(startupSupportingDocDTO);
	}

	@PostMapping(value = "/startupdeclaration/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupDeclarationSave(
			@RequestBody StartupDeclarationDTO startupDeclarationDTO) {
		return startupService.startupDeclarationSave(startupDeclarationDTO);
	}

	@GetMapping(value = "/startupdetails/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupDetailsDTO> startupDetailsGet() {
		return startupService.startupDetailsGet();
	}

	@GetMapping(value = "/fundingandfinancials/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupFundingAndFinancialsDTO> startupFundingAndFinancialsGet() {
		return startupService.fundingAndFinancialsGet();
	}

	@GetMapping(value = "/team/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupTeamDTO> startupTeamGet() {
		return startupService.teamGet();
	}

	@GetMapping(value = "/incubationaccprogram/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupIncubationAccProgramDTO> startupIncubationAccProgramGet() {
		return startupService.incubationAccProgramGet();
	}

	@GetMapping(value = "/productandmarket/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupProductAndMarketDTO> startupProductAndMarketGet() {
		return startupService.productAndMarketGet();
	}

	@GetMapping(value = "/businessstrategy/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupBusinessStrategyDTO> startupBusinessStrategyGet() {
		return startupService.businessStrategyGet();
	}

	@GetMapping(value = "/tractionandachievement/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupTractionAndAchievementDTO> startupTractionAndAchievementGet() {
		return startupService.tractionAndAchievementGet();
	}

	@GetMapping(value = "/fundingutilisation/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupFundingUtilisationDTO> startupFundingUtilisationGet() {
		return startupService.fundingUtilisationGet();
	}

	@GetMapping(value = "/supportingdocs/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupSupportingDocDTO> startupSupportingDocGet() {
		return startupService.supportingDocGet();
	}

	@GetMapping(value = "/startupdeclaration/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupDeclarationDTO> startupDeclarationGet() {
		return startupService.startupDeclarationGet();
	}

	@GetMapping(value = "/tractions/remove", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupTractionsRemove(@RequestParam Long id) {
		return startupService.startupTractionsRemove(id);
	}

	@GetMapping(value = "/founders/remove", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupFoundersRemove(@RequestParam Long id) {
		return startupService.startupFoundersRemove(id);
	}

	@GetMapping(value = "/products/remove", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupProductsRemove(@RequestParam Long id) {
		return startupService.startupProductsRemove(id);
	}

	@GetMapping(value = "/advisories/remove", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupAdvisoriesRemove(@RequestParam Long id) {
		return startupService.startupAdvisoriesRemove(id);
	}

	@GetMapping(value = "/fundingprograms/remove", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupFundingProgramsRemove(@RequestParam Long id) {
		return startupService.startupFundingProgramsRemove(id);
	}

	@GetMapping(value = "/funddetails/remove", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupFundDetailsRemove(@RequestParam Long id) {
		return startupService.startupFundDetailsRemove(id);
	}

	@GetMapping(value = "/fundhistory/remove", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupFundHistoryRemove(@RequestParam Long id) {
		return startupService.startupFundHistoryRemove(id);
	}
	
	@GetMapping(value = "/supportorganisation/remove", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupSupportOrganisationRemove(@RequestParam Long id) {
		return startupService.startupSupportOrganisationRemove(id);
	}
	
	@GetMapping(value = "/version/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<TanseedVersionActionsDTO> tanseedVersionGet() {
		return startupService.tanseedVersionGet();
	}

}