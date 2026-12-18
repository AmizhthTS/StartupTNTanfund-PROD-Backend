package com.startuptn.tanfund.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.startuptn.tanfund.dto.AdditionalInfoListDTO;
import com.startuptn.tanfund.dto.ClarificationDetailsDTO;
import com.startuptn.tanfund.dto.ClarificationListDTO;
import com.startuptn.tanfund.dto.InvestmentCPDocumentsDTO;
import com.startuptn.tanfund.dto.InvestmentCSDocumentsDTO;
import com.startuptn.tanfund.dto.PanelRoundJuryDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupAllDetailsDTO;
import com.startuptn.tanfund.dto.StartupDocumentsDTO;
import com.startuptn.tanfund.dto.StartupPartnersGetDTO;
import com.startuptn.tanfund.dto.StartupSCSTProgressStatusDTO;
import com.startuptn.tanfund.dto.StartupUpdateDTO;
import com.startuptn.tanfund.dto.startup.StartupAdditionalInfoDTO;
import com.startuptn.tanfund.dto.startup.StartupApplicationDTO;
import com.startuptn.tanfund.dto.startup.StartupBusinessStrategyDTO;
import com.startuptn.tanfund.dto.startup.StartupDeclarationDTO;
import com.startuptn.tanfund.dto.startup.StartupDetailsDTO;
import com.startuptn.tanfund.dto.startup.StartupFundingAndFinancialsDTO;
import com.startuptn.tanfund.dto.startup.StartupFundingUtilisationDTO;
import com.startuptn.tanfund.dto.startup.StartupIncubationAccProgramDTO;
import com.startuptn.tanfund.dto.startup.StartupLddDetailsOneDTO;
import com.startuptn.tanfund.dto.startup.StartupLddDetailsTwoDTO;
import com.startuptn.tanfund.dto.startup.StartupMarketCompetitorsDTO;
import com.startuptn.tanfund.dto.startup.StartupProductAndMarketDTO;
import com.startuptn.tanfund.dto.startup.StartupSupportingDocDTO;
import com.startuptn.tanfund.dto.startup.StartupTeamDTO;
import com.startuptn.tanfund.dto.startup.StartupTractionAndAchievementDTO;
import com.startuptn.tanfund.service.InvestmentDocumentsService;
import com.startuptn.tanfund.service.StartupService;
import com.startuptn.tanfund.util.PDFUtil;
import com.startuptn.tanfund.util.StartupPartnerUtil;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping(value = "/startup")
public class StartupController {

	@Autowired
	private StartupService startupService;

	@Autowired
	private InvestmentDocumentsService investmentDocumentsService;

	@Autowired
	private StartupPartnerUtil startupPartnerUtil;

	@Autowired
	private PDFUtil pDFUtil;

	@PostMapping(value = "/startupdetails/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupDetailsSave(@RequestBody StartupDetailsDTO startupDetailsDTO) {
		return startupService.startupDetailsSave(startupDetailsDTO);
	}

	@PostMapping(value = "fundingandfinancials/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> fundingAndFinancialsSave(
			@RequestBody StartupFundingAndFinancialsDTO startupFundingAndFinancialsDTO) {
		return startupService.fundingAndFinancialsSave(startupFundingAndFinancialsDTO);
	}

	@PostMapping(value = "team/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> teamSave(@RequestBody StartupTeamDTO startupTeamDTO) {
		return startupService.teamSave(startupTeamDTO);
	}

	@PostMapping(value = "incubationaccprogram/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> incubationAccProgramSave(
			@RequestBody StartupIncubationAccProgramDTO startupIncubationAccProgramDTO) {
		return startupService.incubationAccProgramSave(startupIncubationAccProgramDTO);
	}

	@PostMapping(value = "productandmarket/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> productAndMarketSave(
			@RequestBody StartupProductAndMarketDTO startupProductAndMarketDTO) {
		return startupService.productAndMarketSave(startupProductAndMarketDTO);
	}

	@PostMapping(value = "businessstrategy/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> businessStrategySave(
			@RequestBody StartupBusinessStrategyDTO startupBusinessStrategyDTO) {
		return startupService.businessStrategySave(startupBusinessStrategyDTO);
	}

	@PostMapping(value = "tractionandachievement/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> tractionAndAchievementSave(
			@RequestBody StartupTractionAndAchievementDTO startupTractionAndAchievementDTO) {
		return startupService.tractionAndAchievementSave(startupTractionAndAchievementDTO);
	}

	@PostMapping(value = "fundingutilisation/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> fundingUtilisationSave(
			@RequestBody StartupFundingUtilisationDTO startupFundingUtilisationDTO) {
		return startupService.fundingUtilisationSave(startupFundingUtilisationDTO);
	}

	@PostMapping(value = "supportingdocs/save", produces = { MediaType.APPLICATION_JSON_VALUE })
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

	@PostMapping(value = "/partners/list")
	public ResponseEntity<StartupPartnersGetDTO> partnerList(@RequestBody StartupPartnersGetDTO startupPartnersGetDTO) {
		return startupService.partnerList(startupPartnersGetDTO);
	}

	@GetMapping(value = "/partner/feedback")
	public ResponseEntity<ResponseDTO> feedback(@RequestParam Long id) {
		return startupService.feedback(id);
	}

	@PostMapping(value = "/additionalinfo/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> additionalInfoSave(@RequestBody StartupAdditionalInfoDTO startupsSaveDTO) {
		return startupService.additionalInfoSave(startupsSaveDTO);
	}

	@GetMapping(value = "/additionalinfo/get")
	public ResponseEntity<StartupAdditionalInfoDTO> additionalInfoGet(@RequestParam Long id) {
		return startupService.additionalInfoGet(id);
	}

	@GetMapping(value = "/tractions/remove", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupTractionsRemove(@RequestParam Long id) {
		return startupService.startupTractionsRemove(id);
	}

	@GetMapping(value = "/customertestimonial/remove", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupCustomerTestimonialRemove(@RequestParam Long id) {
		return startupService.startupCustomerTestimonialRemove(id);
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

	@GetMapping(value = "/supportorganisation/remove", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupSupportOrganisationRemove(@RequestParam Long id) {
		return startupService.startupSupportOrganisationRemove(id);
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

	@GetMapping(value = "/alldetails/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupAllDetailsDTO> startupGetAllDetails() {
		return startupService.startupGetAllDetails();
	}

	@GetMapping(value = "/alldetails/ic/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupAllDetailsDTO> startupAllDetailsICGet() {
		return startupService.startupAllDetailsICGet();
	}

	@GetMapping(value = "/alldetails/scst/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupAllDetailsDTO> startupGetScstAllDetails() {
		return startupService.startupGetScstAllDetails();
	}

	@GetMapping(value = "/assigntopartner", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> assignStartupToPartnerManual(@RequestParam Long partnerid) {
		return startupPartnerUtil.assignStartupToPartnerManual(partnerid);
	}

	@GetMapping(value = "/assignalltopartner", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> assignStartupToPartnerAuto() {
		return startupPartnerUtil.assignStartupToPartnerAuto();
	}

	@GetMapping(value = "/applyTANSEED", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> applyTANSEED() {
		return startupService.applyTANSEED();
	}

	@GetMapping(value = "/partners/tanseed/get")
	public ResponseEntity<StartupPartnersGetDTO> partnerTanseedList() {
		return startupService.partnerTanseedGet();
	}

//	@Scheduled(cron = "0 30 1 * * 4", zone = "Asia/Kolkata")
	@GetMapping(value = "/progress/notification")
	public ResponseEntity<ResponseDTO> startupAppProgressNotification() {
		return startupService.startupAppProgressNotification();
	}

	@PostMapping(value = "remarks/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> remarksSave(@RequestBody PanelRoundJuryDTO panelRoundJuryDTO) {
		return startupService.remarksSave(panelRoundJuryDTO);
	}

	@GetMapping(value = "/pitchdeck/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupApplicationDTO> pitchdeckGet(@RequestParam long startupid) {
		return startupService.pitchdeckGet(startupid);
	}

	@PostMapping(value = "/manual/associate", produces = { MediaType.APPLICATION_JSON_VALUE })
	public String manualAssociate(@RequestBody List<Long> startupids) {
		return startupPartnerUtil.manualAssociate(startupids);
	}

	@GetMapping(value = "/details/pdf")
	public void startupDetailsPdf(@RequestParam long id, HttpServletResponse response) throws IOException {
		pDFUtil.startupDetailsPdf(id, response);
	}

	@PostMapping(value = "/marketcompetitors/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupMarketCompetitorsSave(
			@RequestBody StartupMarketCompetitorsDTO startupMarketCompetitorsDTO) {
		return startupService.startupMarketCompetitorsSave(startupMarketCompetitorsDTO);
	}

	@GetMapping(value = "/marketcompetitors/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupMarketCompetitorsDTO> startupMarketCompetitorsGet() {
		return startupService.startupMarketCompetitorsGet();
	}

	// SCST BDD Clarifications
	@PostMapping(value = "/clarification/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> clarificationSave(@RequestBody ClarificationDetailsDTO clarificationDetailsDTO) {
		return startupService.clarificationSaveV2(clarificationDetailsDTO);
	}

	// SCST LDD Clarifications
	@PostMapping(value = "/clarification/ldd/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> clarificationLddSave(
			@RequestBody ClarificationDetailsDTO clarificationDetailsDTO) {
		return startupService.clarificationLddSave(clarificationDetailsDTO);
	}

	// SCST FDD Clarifications
	@PostMapping(value = "/clarification/fdd/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> clarificationFddSave(
			@RequestBody ClarificationDetailsDTO clarificationDetailsDTO) {
		return startupService.clarificationFddSave(clarificationDetailsDTO);
	}

	@DeleteMapping(value = "/competitors/remove")
	public ResponseEntity<ResponseDTO> startupcompetitorsremove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.startupcompetitorsremove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/fundutilization/remove")
	public ResponseEntity<ResponseDTO> startupfundutilizationremove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.startupfundutilizationremove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/patent/remove")
	public ResponseEntity<ResponseDTO> patentRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.patentRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/teamdetails/remove")
	public ResponseEntity<ResponseDTO> startupTeamDetailsRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.startupTeamDetailsRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@PostMapping(value = "/additionalinfo/history", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<AdditionalInfoListDTO> additionalInfoHistory(
			@RequestBody AdditionalInfoListDTO additionalInfoListDTO) {
		return startupService.additionalInfoHistory(additionalInfoListDTO);
	}

	@PostMapping(value = "/clarification/history", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ClarificationListDTO> clarificationHistory(
			@RequestBody ClarificationListDTO clarificationListDTO) {
		return startupService.clarificationHistoryV2(clarificationListDTO);
	}

	@DeleteMapping(value = "/businesscustomers/remove")
	public ResponseEntity<ResponseDTO> startupBusinesscustomersRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.startupBusinesscustomersRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/awards/remove")
	public ResponseEntity<ResponseDTO> awardsremove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.awardsremove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@PostMapping(value = "/documents/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> documentsSave(@RequestBody StartupDocumentsDTO startupDocumentsDTO) {
		return startupService.documentsSave(startupDocumentsDTO);
	}

	@GetMapping(value = "/documents/get")
	public ResponseEntity<StartupDocumentsDTO> documentsGet() {
		return startupService.documentsGet();
	}

	@DeleteMapping(value = "/vendor/remove", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> vendorRemove(@RequestParam Long id) {
		return startupService.vendorRemove(id);
	}

	@DeleteMapping(value = "/organization/chart/remove")
	public ResponseEntity<ResponseDTO> organizationChartRemove(@RequestParam Long id) {
		return startupService.organizationChartRemove(id);
	}

	@GetMapping(value = "/pan/validate", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<String> validatePan(@RequestParam String pan) {
		return startupService.validatePan(pan);
	}

	@GetMapping(value = "/cin/validate", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<String> validateCin(@RequestParam String cin) {
		return startupService.validateCin(cin);
	}

	@GetMapping(value = "/founder/pan/validate", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<String> founderValidatePan(@RequestParam String pan) {
		return startupService.founderValidatePan(pan);
	}

	@GetMapping(value = "/founder/email/verify", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<String> founderEmailVerify(@RequestParam String email) {
		return startupService.founderEmailVerify(email);
	}

	@PostMapping(value = "/ldd/sectionone/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> lddSectionOneSave(@RequestBody StartupLddDetailsOneDTO startupLddDetailsDTO) {
		return startupService.lddSectionOneSave(startupLddDetailsDTO);
	}

	@GetMapping(value = "/ldd/sectionone/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupLddDetailsOneDTO> lddSectionOneGet() {
		return startupService.lddSectionOneGet();
	}

	@PostMapping(value = "/ldd/sectiontwo/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> lddSectionTwoSave(
			@RequestBody StartupLddDetailsTwoDTO startupLddDetailsSectionTwoDTO) {
		return startupService.lddSectionTwoSave(startupLddDetailsSectionTwoDTO);
	}

	@GetMapping(value = "/ldd/sectiontwo/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupLddDetailsTwoDTO> lddSectionTwoGet() {
		return startupService.lddSectionTwoGet();
	}

	@DeleteMapping(value = "/ldd/shareholdingpattern/remove")
	public ResponseEntity<ResponseDTO> shareHoldingPatternRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.shareHoldingPatternRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/directorsinterestedcompanies/remove")
	public ResponseEntity<ResponseDTO> directorsInterestedCompaniesRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.directorsInterestedCompaniesRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/borrowings/remove")
	public ResponseEntity<ResponseDTO> borrowingsRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.borrowingsRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/insurancepolicies/remove")
	public ResponseEntity<ResponseDTO> insurancePoliciesRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.insurancePoliciesRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/branches/remove")
	public ResponseEntity<ResponseDTO> branchesRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.branchesRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/startupPolicy/remove")
	public ResponseEntity<ResponseDTO> startupPolicyRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.startupPolicyRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/immovableProperty/remove")
	public ResponseEntity<ResponseDTO> immovablePropertyRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.immovablePropertyRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/startupLabourLaw/remove")
	public ResponseEntity<ResponseDTO> startupLabourLawRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.startupLabourLawRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/intellectualProperty/remove")
	public ResponseEntity<ResponseDTO> intellectualPropertyRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.intellectualPropertyRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/materialAgreements/remove")
	public ResponseEntity<ResponseDTO> materialAgreementsRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.materialAgreementsRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/complaintsAndLitigation/remove")
	public ResponseEntity<ResponseDTO> complaintsAndLitigationRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.complaintsAndLitigationRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/startupShareHoldPattern/remove")
	public ResponseEntity<ResponseDTO> startupShareHoldPatternRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.startupShareHoldPatternRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/startupDirectorsIntCompanies/remove")
	public ResponseEntity<ResponseDTO> startupDirectorsIntCompaniesRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.startupDirectorsIntCompaniesRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/remunerationPaidToDirectors/remove")
	public ResponseEntity<ResponseDTO> remunerationPaidToDirectorsRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.remunerationPaidToDirectorsRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/relatedPartyTransactions/remove")
	public ResponseEntity<ResponseDTO> relatedPartyTransactionsRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.relatedPartyTransactionsRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/detailsOfBorrowings/remove")
	public ResponseEntity<ResponseDTO> detailsOfBorrowingsRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.detailsOfBorrowingsRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(value = "/ldd/companyInvestmentsOrLoan/remove")
	public ResponseEntity<ResponseDTO> companyInvestmentsOrLoanRemove(@RequestParam Long id) {
		ResponseDTO responseDTO = startupService.companyInvestmentsOrLoanRemove(id);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@PostMapping(value = "/scst/round/update", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> scstUsersRoundAndStatusUpdate(@RequestBody StartupUpdateDTO startupUpdateDTO) {
		return startupService.scstUsersRoundAndStatusUpdate(startupUpdateDTO);
	}

	@PostMapping(value = "/validate")
	public ResponseEntity<ResponseDTO> validationCheck() {
		return startupService.validationCheck();
	}

	@GetMapping(value = "/pitchdeckurl/get")
	public ResponseEntity<StartupApplicationDTO> pitchdeckUrlGet(@RequestParam long startupid) {
		return startupService.pitchdeckUrlGet(startupid);
	}

	@GetMapping(value = "/tanseed/pitchdeckurl/get")
	public ResponseEntity<StartupApplicationDTO> tanseedPitchdeckUrlGet(@RequestParam long startupid) {
		return startupService.tanseedPitchdeckUrlGet(startupid);
	}

	@DeleteMapping(value = "/delete/leaserentalagreement")
	public ResponseEntity<ResponseDTO> deleteLeaseRentalAgreement(@RequestParam long id) {
		return startupService.deleteLeaseRentalAgreement(id);
	}

	@DeleteMapping(value = "/delete/businessspeclicense")
	public ResponseEntity<ResponseDTO> deleteBusinessSpecificLicense(@RequestParam long id) {
		return startupService.deleteBusinessSpecificLicense(id);
	}

	@DeleteMapping(value = "/delete/companyinsurancepolicy")
	public ResponseEntity<ResponseDTO> deleteCompanyInsurancePolicy(@RequestParam long id) {
		return startupService.deleteCompanyInsurancePolicy(id);
	}

	@DeleteMapping(value = "/delete/annualfilings")
	public ResponseEntity<ResponseDTO> deleteAnnualFilingsLast3Years(@RequestParam long id) {
		return startupService.deleteAnnualFilingsLast3Years(id);
	}

	@DeleteMapping(value = "/delete/existingauditor")
	public ResponseEntity<ResponseDTO> deleteExistingAuditorAppointments(@RequestParam long id) {
		return startupService.deleteExistingAuditorAppointments(id);
	}

	@DeleteMapping(value = "/delete/companymeeting")
	public ResponseEntity<ResponseDTO> deleteCompanyBoardMeeting(@RequestParam long id) {
		return startupService.deleteCompanyBoardMeeting(id);
	}

	@DeleteMapping(value = "/delete/companyrocfiled")
	public ResponseEntity<ResponseDTO> deleteCompanyRocFiled(@RequestParam long id) {
		return startupService.deleteCompanyRocFiled(id);
	}

	@DeleteMapping(value = "/delete/companystatutoryregisters")
	public ResponseEntity<ResponseDTO> deleteCompanyStatutoryRegisters(@RequestParam long id) {
		return startupService.deleteCompanyStatutoryRegisters(id);
	}

	@PostMapping(value = "/invdoc/cp/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> cpSave(@RequestBody InvestmentCPDocumentsDTO investmentCPDocumentsDTO) {
		return investmentDocumentsService.cpSave(investmentCPDocumentsDTO);
	}

	@GetMapping(value = "/invdoc/cp/get")
	public ResponseEntity<InvestmentCPDocumentsDTO> cpGet() {
		return investmentDocumentsService.cpGet();
	}

	@PostMapping(value = "/invdoc/cs/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> cpSave(@RequestBody InvestmentCSDocumentsDTO investmentCSDocumentsDTO) {
		return investmentDocumentsService.csSave(investmentCSDocumentsDTO);
	}

	@GetMapping(value = "/invdoc/cs/get")
	public ResponseEntity<InvestmentCSDocumentsDTO> csGet() {
		return investmentDocumentsService.csGet();
	}
	
	@GetMapping(value = "/scst/progressstatus")
	public ResponseEntity<StartupSCSTProgressStatusDTO> getProgressStatus(@RequestParam int id) {
		return startupService.getProgressStatus(id);
	}
}