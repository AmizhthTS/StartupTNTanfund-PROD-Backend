package com.startuptn.tanfund.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class StartupAllDetailsDTO {

	private int detailsPercent;
	private int fundingFinancialsPercent;
	private int marketAndCompetitorsPercent;
	private int teamInfoPercent;
	private int incAccDetailsPercent;
	private int productMarketPercent;
	private int businessStrategyPercent;
	private int tractionPercent;
	private int fundingUtilPercent;
	private int documentsPercent;
	private int lddSectionOnePercent;
	private int lddSectionTwoPercent;
	private int fddPriorityDocumentsPercent;
	private int fddSectionOnepercent;
	private int fddSectionTwoPercent;
	private int investmentCPDocumentsPercent;
	private int investmentCSDocumentsPercent;

	private int enableSubmitButton;
	private int enableTanseedButton;
	private boolean optedForTanseed;
	private boolean showAdditionalInfo;
	private boolean showDeepDiveInfo;
	private boolean showLddInfo;
	private boolean showFddInfo;
	private boolean showCpInfo;
	private boolean showCsInfo;

	private String tanseedRegEndDate;
	private String currentVersion;

	private String startupStatus;
	private String applicationNo;
	private ResponseDTO response;
}
