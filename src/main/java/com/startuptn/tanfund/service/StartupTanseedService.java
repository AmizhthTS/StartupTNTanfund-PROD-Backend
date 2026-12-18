package com.startuptn.tanfund.service;

import org.springframework.http.ResponseEntity;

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

public interface StartupTanseedService {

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

	ResponseEntity<ResponseDTO> startupDeclarationSave(StartupDeclarationDTO startupDeclarationDTO);

	ResponseEntity<StartupDetailsDTO> startupDetailsGet();

	ResponseEntity<StartupFundingAndFinancialsDTO> fundingAndFinancialsGet();

	ResponseEntity<StartupTeamDTO> teamGet();

	ResponseEntity<StartupIncubationAccProgramDTO> incubationAccProgramGet();

	ResponseEntity<StartupProductAndMarketDTO> productAndMarketGet();

	ResponseEntity<StartupBusinessStrategyDTO> businessStrategyGet();

	ResponseEntity<StartupTractionAndAchievementDTO> tractionAndAchievementGet();

	ResponseEntity<StartupFundingUtilisationDTO> fundingUtilisationGet();

	ResponseEntity<StartupSupportingDocDTO> supportingDocGet();

	ResponseEntity<StartupDeclarationDTO> startupDeclarationGet();

	ResponseEntity<ResponseDTO> startupTractionsRemove(Long id);

	ResponseEntity<ResponseDTO> startupFoundersRemove(Long id);

	ResponseEntity<ResponseDTO> startupProductsRemove(Long id);

	ResponseEntity<ResponseDTO> startupAdvisoriesRemove(Long id);

	ResponseEntity<ResponseDTO> startupFundingProgramsRemove(Long id);

	ResponseEntity<ResponseDTO> startupFundDetailsRemove(Long id);

	ResponseEntity<ResponseDTO> startupFundHistoryRemove(Long id);

	ResponseEntity<StartupAllDetailsDTO> startupGetAllDetails();

	ResponseEntity<ResponseDTO> startupSupportOrganisationRemove(Long id);

	ResponseEntity<TanseedVersionActionsDTO> tanseedVersionGet();

}
