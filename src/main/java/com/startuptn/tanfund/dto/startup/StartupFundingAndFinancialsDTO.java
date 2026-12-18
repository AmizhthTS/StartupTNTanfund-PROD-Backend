package com.startuptn.tanfund.dto.startup;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupFundUtilisationDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class StartupFundingAndFinancialsDTO {

	private long id;
	private long userId;
	private boolean editForm;
	private boolean superEdit;


	// Expected Valuation
	private String tentativeValuation;
	// Preferred Investor Type
	private List<String> preferredInvestorType;
	private String investTicketSize;
	private List<String> investmentInstrumentType;
	private String revenueStage;
	private String annualRevenue;
	private String monthlyBurnRate;
	private String totalFundsRaised;
	private String uniqueness;
	private String expectedFunding;
	private String utilizationDesc;
	private String fundProjection;
	private List<StartupFundHistoryDTO> fundHistory;
	private List<StartupFundingProgramsDTO> startupFundingPrograms;
	private List<StartupFundUtilisationDTO> startupfundutilization;
	private List<String> roundsfinancing;
	private String accProgName;
	private boolean partofAccProg;
	private String fundAmount;
	private String revenueTurnover;

	private byte[] pitchDeck;
	private String pitchDeckName;
	private String currentGrowthStage;

	private ResponseDTO response;
}
