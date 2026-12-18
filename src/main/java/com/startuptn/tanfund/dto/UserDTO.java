package com.startuptn.tanfund.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.startup.StartupFoundersDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class UserDTO {

	// User
	private long id;
	private long roleId;
	private String userName;
	private String email;
	private String phone;
	private String oldPassword;
	private String newPassword;
	private String otp;
	private boolean accountVerified;
	private boolean active;

	// User Profile
	private long profileId;
	private long fundingProgramVersionConfigId;
	private String name;
	private String organizationLogoName;
	private byte[] organizationLogo;
	private String organizationType;
	private String organizationBrief;
	private String estdYear;
	private String city;
	private String state;
	private String country;
	private String totalInvestmentCommitted;
	private String aun;
	private boolean investedInTNbasedStartup;
	private int noOfPortfolioStartups;
	private int noOfStartupsInPipeline;
	private String portfolio;
	private String linkedIn;
	private String twitter;
	private String website;
	private String pocName;
	private String pocDesignation;
	private String pocEmail;
	private String pocPhone;
	private List<String> preferredSectors;
	private List<String> startupStages;
	private List<String> fundingStatuses;
	private List<String> geoPreferences;
	private List<String> investTicketSize;
	private boolean openToCoInvest;
	private String startupEvaluation;
	private String startupEvaluationOther;
	private List<String> revenueStage;
	private List<String> investmentInstrumentType;
	private List<String> businessModels;
	private String expectedValuation;
	private String comments;
	private boolean acceptTermsAndConditions;
	private boolean acceptPrivacyPolicy;

	private boolean revenueMaking;
	private boolean userAlreadyExist;
	private boolean associate;
	private List<String> minRevenue;
	private List<String> investmentCharacterstics;
	// Jury
	private String expertise;

	private String sector;
	private String startupStage;
	private String startupRevenueStage;
	private boolean markAsPresent;
	private boolean fav;
	private String annualRevenue;
	private String totalFundRaised;
	private String incubationName;
	private String about;
	private String customers;
	private String pitchDeckName;
	private String category;
	private List<StartupFoundersDTO> founders;

	private ResponseDTO response;
}