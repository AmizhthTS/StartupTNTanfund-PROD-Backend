package com.startuptn.tanfund.service;

import org.springframework.http.ResponseEntity;

import com.startuptn.tanfund.dto.AdditionalInfoListDTO;
import com.startuptn.tanfund.dto.ClarificationDetailsDTO;
import com.startuptn.tanfund.dto.ClarificationListDTO;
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

public interface StartupService {

	ResponseEntity<ResponseDTO> startupDetailsSave(StartupDetailsDTO startupDetailsDTO);

	ResponseEntity<ResponseDTO> fundingAndFinancialsSave(StartupFundingAndFinancialsDTO startupFundingAndFinancialsDTO);

	ResponseEntity<ResponseDTO> teamSave(StartupTeamDTO startupTeamDTO);

	ResponseEntity<ResponseDTO> incubationAccProgramSave(StartupIncubationAccProgramDTO startupIncubationAccProgramDTO);

	ResponseEntity<ResponseDTO> productAndMarketSave(StartupProductAndMarketDTO startupProductAndMarketDTO);

	ResponseEntity<ResponseDTO> businessStrategySave(StartupBusinessStrategyDTO startupBusinessStrategyDTO);

	ResponseEntity<ResponseDTO> tractionAndAchievementSave(
			StartupTractionAndAchievementDTO startupTractionAndAchievementDTO);

	ResponseEntity<ResponseDTO> fundingUtilisationSave(StartupFundingUtilisationDTO startupFundingUtilisationDTO);

	ResponseEntity<ResponseDTO> supportingDocsSave(StartupSupportingDocDTO startupSupportingDocDTO);

	ResponseEntity<StartupDetailsDTO> startupDetailsGet();

	ResponseEntity<StartupFundingAndFinancialsDTO> fundingAndFinancialsGet();

	ResponseEntity<StartupTeamDTO> teamGet();

	ResponseEntity<StartupIncubationAccProgramDTO> incubationAccProgramGet();

	ResponseEntity<StartupProductAndMarketDTO> productAndMarketGet();

	ResponseEntity<StartupBusinessStrategyDTO> businessStrategyGet();

	ResponseEntity<StartupTractionAndAchievementDTO> tractionAndAchievementGet();

	ResponseEntity<StartupFundingUtilisationDTO> fundingUtilisationGet();

	ResponseEntity<StartupSupportingDocDTO> supportingDocGet();

	ResponseEntity<ResponseDTO> startupDeclarationSave(StartupDeclarationDTO startupDeclarationDTO);

	ResponseEntity<StartupDeclarationDTO> startupDeclarationGet();

	ResponseEntity<ResponseDTO> feedback(Long id);

	ResponseEntity<ResponseDTO> additionalInfoSave(StartupAdditionalInfoDTO startupsSaveDTO);

	ResponseEntity<StartupAdditionalInfoDTO> additionalInfoGet(Long id);

	ResponseEntity<ResponseDTO> startupTractionsRemove(Long id);

	ResponseEntity<ResponseDTO> startupCustomerTestimonialRemove(Long id);

	ResponseEntity<ResponseDTO> startupFoundersRemove(Long id);

	ResponseEntity<ResponseDTO> startupProductsRemove(Long id);

	ResponseEntity<ResponseDTO> startupAdvisoriesRemove(Long id);

	ResponseEntity<ResponseDTO> startupSupportOrganisationRemove(Long id);

	ResponseEntity<ResponseDTO> startupFundingProgramsRemove(Long id);

	ResponseEntity<ResponseDTO> startupFundDetailsRemove(Long id);

	ResponseEntity<ResponseDTO> startupFundHistoryRemove(Long id);

	ResponseEntity<StartupAllDetailsDTO> startupGetAllDetails();

	ResponseEntity<ResponseDTO> startupAppProgressNotification();

	ResponseEntity<ResponseDTO> applyTANSEED();

	ResponseEntity<StartupPartnersGetDTO> partnerTanseedGet();

	ResponseEntity<StartupAllDetailsDTO> startupGetScstAllDetails();

	ResponseEntity<StartupPartnersGetDTO> partnerList(StartupPartnersGetDTO startupPartnersGetDTO);

	ResponseEntity<StartupAllDetailsDTO> startupAllDetailsICGet();

	ResponseEntity<ResponseDTO> remarksSave(PanelRoundJuryDTO panelRoundJuryDTO);

	ResponseEntity<StartupApplicationDTO> pitchdeckGet(long startupid);

	ResponseEntity<ResponseDTO> startupMarketCompetitorsSave(StartupMarketCompetitorsDTO startupMarketCompetitorsDTO);

	ResponseEntity<StartupMarketCompetitorsDTO> startupMarketCompetitorsGet();

	ResponseEntity<ResponseDTO> clarificationSaveV2(ClarificationDetailsDTO clarificationDetailsDTO);

	ResponseDTO startupcompetitorsremove(Long id);

	ResponseDTO startupfundutilizationremove(Long id);

	ResponseDTO patentRemove(Long id);

	ResponseDTO startupTeamDetailsRemove(Long id);

	ResponseEntity<AdditionalInfoListDTO> additionalInfoHistory(AdditionalInfoListDTO additionalInfoListDTO);

	ResponseEntity<ClarificationListDTO> clarificationHistoryV2(ClarificationListDTO clarificationListDTO);

	ResponseDTO startupBusinesscustomersRemove(Long id);

	ResponseDTO awardsremove(Long id);

	ResponseEntity<ResponseDTO> documentsSave(StartupDocumentsDTO startupDocumentsDTO);

	ResponseEntity<StartupDocumentsDTO> documentsGet();

	ResponseEntity<ResponseDTO> vendorRemove(Long id);

	ResponseEntity<String> validatePan(String pan);

	ResponseEntity<String> validateCin(String cin);

	ResponseEntity<String> founderValidatePan(String pan);

	ResponseEntity<String> founderEmailVerify(String email);

	ResponseEntity<ResponseDTO> lddSectionOneSave(StartupLddDetailsOneDTO startupLddDetailsDTO);

	ResponseEntity<StartupLddDetailsOneDTO> lddSectionOneGet();

	ResponseEntity<ResponseDTO> lddSectionTwoSave(StartupLddDetailsTwoDTO startupLddDetailsSectionTwoDTO);

	ResponseEntity<StartupLddDetailsTwoDTO> lddSectionTwoGet();

	ResponseDTO shareHoldingPatternRemove(Long id);

	ResponseDTO directorsInterestedCompaniesRemove(Long id);

	ResponseDTO borrowingsRemove(Long id);

	ResponseDTO insurancePoliciesRemove(Long id);

	ResponseEntity<ResponseDTO> clarificationFddSave(ClarificationDetailsDTO clarificationDetailsDTO);

	ResponseDTO branchesRemove(Long id);

	ResponseDTO startupPolicyRemove(Long id);

	ResponseDTO immovablePropertyRemove(Long id);

	ResponseDTO intellectualPropertyRemove(Long id);

	ResponseDTO materialAgreementsRemove(Long id);

	ResponseDTO complaintsAndLitigationRemove(Long id);

	ResponseDTO startupShareHoldPatternRemove(Long id);

	ResponseDTO startupDirectorsIntCompaniesRemove(Long id);

	ResponseDTO remunerationPaidToDirectorsRemove(Long id);

	ResponseDTO relatedPartyTransactionsRemove(Long id);

	ResponseDTO detailsOfBorrowingsRemove(Long id);

	ResponseDTO companyInvestmentsOrLoanRemove(Long id);

	ResponseDTO startupLabourLawRemove(Long id);

	ResponseEntity<ResponseDTO> organizationChartRemove(Long id);

	ResponseEntity<ResponseDTO> clarificationLddSave(ClarificationDetailsDTO clarificationDetailsDTO);

	ResponseEntity<ResponseDTO> scstUsersRoundAndStatusUpdate(StartupUpdateDTO startupUpdateDTO);

	ResponseEntity<ResponseDTO> validationCheck();

	ResponseEntity<StartupApplicationDTO> pitchdeckUrlGet(long startupid);
	
	ResponseEntity<StartupApplicationDTO> tanseedPitchdeckUrlGet(long startupid);

	ResponseEntity<ResponseDTO> deleteLeaseRentalAgreement(long id);
	
	ResponseEntity<ResponseDTO> deleteBusinessSpecificLicense(long id);
	
	ResponseEntity<ResponseDTO> deleteCompanyInsurancePolicy(long id);
	
	ResponseEntity<ResponseDTO> deleteAnnualFilingsLast3Years(long id);
	
	ResponseEntity<ResponseDTO> deleteExistingAuditorAppointments(long id);
	
	ResponseEntity<ResponseDTO> deleteCompanyBoardMeeting(long id);
	
	ResponseEntity<ResponseDTO> deleteCompanyRocFiled(long id);
	
	ResponseEntity<ResponseDTO> deleteCompanyStatutoryRegisters(long id);

	ResponseEntity<StartupSCSTProgressStatusDTO> getProgressStatus(long id);

}
