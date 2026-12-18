package com.startuptn.tanfund.entitymodel;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class DropDownJSONB {

	// For Startups and Investors
	private List<String> legalEntities;
	private List<String> startupStages;
	private List<String> sectors;
	private List<String> prefInvestorTypes;
	private List<String> desiredFundingAmount;
	private List<String> prefFundingInstruments;
	private List<String> revenueStages;
	private List<String> previousFundHistoryInstruments;
	private List<String> technologyStacks;
	private List<String> businessModels;
	private List<String> tractionsTypes;
	private List<String> previousFundingStatus;
	private List<String> purposes;
	private List<String> startupEvaluations;
	private List<FundingProgramJSONB> fundingPrograms;
	private List<String> startupCategory;
	private List<String> districts;
	private List<String> suggestions;
	private List<String> roundsFinancing;
	private List<String> utilizationOfFunds;
	private List<String> externalFunding;
	private List<String> reports;
	private List<String> milestones;

	// Investor
	private List<String> geoPreferences;
	private List<String> investCharacterstics;
	private List<String> expertise;
}