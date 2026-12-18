package com.startuptn.tanfund.dto.startup;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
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
public class StartupApplicationDTO {

	private long id;

	private String startupName;
	private String startupLogoName;
	private byte[] startupLogo;
	private String entityType;
	private String entityTypeOther;
	private String incorporatedDate;
	private String inCorpCertificateName;
	private byte[] inCorpCertificate;
	private String sector;
	private String website;
	private String linkedIn;
	private String country;
	private String state;
	private String city;
	private String startupStage;
	private String technologies;
	private String startupCategory;
	private Boolean dpiitRegistered;
	private String dpiitRegNumber;
	private String panNumber;
	private String companyRegisteredName;
	
	// Expected Valuation
	private String tentativeValuation;
	// Preferred Investor Type
	private List<StartupFundingProgramsDTO> startupFundingPrograms;
	private String fundingStage;
	// Desired Funding Amount
	private String investTicketSize;
	private String stakeHoldersEquity;
	private List<String> investmentInstrumentType;
	private String revenueStage;
	private String annualRevenue;
	private String monthlyBurnRate;
	private String totalFundsRaised;
	private List<StartupFundHistoryDTO> fundHistory;
	private String uniqueDesc;
	private String fundProjection;
	private String teamSize;
	private List<StartupFoundersDTO> startupFounders;
	private List<StartupFoundersDTO> startupAdvisories;

	private Boolean currentlyIncubated;
	private String incubationCenterName;
	private Boolean receivingSupport;
	private List<StartupSupportOrganisationDTO> organizationalSupport;

	private String about;
	private Boolean intellectualProps;
	private String marketAnalysis;
	private List<StartupProductsDTO> products;

	private String businessModel;
	private String revenueGenerationModel;
	private String marketingStrategy;
	private String customerAcquisitionCost;
	private String lifeTimeValue;

	private String noOfCustomers;
	private String growthRate;
	private String majorAchievements;
	private List<StartupCustomerTestimonialDTO> customerTestimonials;

	private String fundingRequest;
	private List<String> preferredInvestorType;
	private String fundAmount;

	private byte[] pitchDeck;
	private String pitchDeckName;
	private String elevatorPitch;
	private String videoPitchLink;
	private byte[] financialProjections;
	private String financialProjectionsName;
	private byte[] userData;
	private String userDataName;
	private byte[] analysisReport;
	private String analysisReportName;
	private byte[] supportingDoc;
	private String supportingDocName;
	
	private String briefStartupDescription;
	private String briefProblemStatement;
	private String briefProposedSolution;
	private List<String> technologyStack;
	private String testimonial;
	private List<StartupTractionsDTO> tractions;
	private String previousFundingRounds;
	private List<StartupFundDetailsDTO> fundPurposeAmount;
	private List<StartupFundUtilisationDTO> startupfundutilization;

	private boolean editForm;
	private boolean acceptTermsAndConditions;
	private boolean acceptPrivacyPolicy;
	private boolean acceptAgreement;
	private boolean acceptscstTerms;
	
	private String uniqueness;
	private String expectedFunding;
	private String utilizationDesc;
	private String address;
	private String certificateNumber;
	private long pincode;
	private String applicationNo;
	
	private String moaDocName;
	private byte[] moaDoc;
	
	private String partnershipDeedName;
	private byte[] partnershipDeed;
	
	private String udayamCertificateName;
	private byte[] udayamCertificate;
	
	private String dpiitCertificateName;
	private byte[] dpiitCertificate;
	private boolean fav;
	private String comments;
	
	private String date;
}
