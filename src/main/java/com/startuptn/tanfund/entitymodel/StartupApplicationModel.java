package com.startuptn.tanfund.entitymodel;

import java.time.ZonedDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Entity(name = "startupapplication")
public class StartupApplicationModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long userid;

	// startup Details
	@Column(columnDefinition = "TEXT", nullable = true)
	private String startuplogoname;
	@Column(columnDefinition = "TEXT")
	private String entitytype;
	@Column(columnDefinition = "TEXT")
	private String entitytypeother;
	@Column(columnDefinition = "TEXT")
	private String incorporateddate;
	@Column(columnDefinition = "TEXT")
	private String incorpcertificatename;
	@Column(columnDefinition = "TEXT")
	private String certificatenumber;
	@Column(columnDefinition = "TEXT")
	private String sector;
	@Column(columnDefinition = "TEXT")
	private String website;
	@Column(columnDefinition = "TEXT")
	private String linkedin;
	@Column(columnDefinition = "TEXT")
	private String country;
	@Column(columnDefinition = "TEXT")
	private String state;
	@Column(columnDefinition = "TEXT")
	private String city;
	@Column(columnDefinition = "TEXT")
	private long pincode;
	@Column(columnDefinition = "TEXT")
	private String address;
	@Column(columnDefinition = "TEXT")
	private String startupstage;
	@Column(columnDefinition = "TEXT")
	private String briefstartupdescription;
	@Column(columnDefinition = "TEXT")
	private String briefproblemstatement;
	@Column(columnDefinition = "TEXT")
	private String briefproposedsolution;
	@Column(columnDefinition = "TEXT")
	private String startupcategory;
	private Boolean dpiitregistered;
	@Column(columnDefinition = "TEXT")
	private String dpiitregnumber;
	@Column(columnDefinition = "TEXT")
	private String dpiitcertificatename;
	@Column(columnDefinition = "TEXT")
	private String uniquedesc;
	private Boolean supportrequired;
	@Column(columnDefinition = "TEXT")
	private String furthersupport;
	private boolean tanseedcohort;
	@Column(columnDefinition = "TEXT")
	private String tanseedcohortdata;
	@Column(columnDefinition = "TEXT")
	private String currentgrowthstage;

	// Fundings And Financials
	@Column(columnDefinition = "TEXT")
	private String tentativevaluation;
	@Column(columnDefinition = "TEXT")
	private String prefinvestortype;
	@Column(columnDefinition = "TEXT")
	private String investticketsize;
	@Column(columnDefinition = "TEXT")
	private String investmentinstrumenttype;
	@Column(columnDefinition = "TEXT")
	private String revenustage;
	@Column(columnDefinition = "TEXT")
	private String annualrevenue;
	@Column(columnDefinition = "TEXT")
	private String monthlyburnrate;
	@Column(columnDefinition = "TEXT")
	private String totalfundsraised;
	@Column(columnDefinition = "TEXT")
	private String fundprojection;
	@Column(columnDefinition = "TEXT")
	private String roundsfinancing;
	private boolean partofaccprog;
	@Column(columnDefinition = "TEXT")
	private String accprogname;
	@Column(columnDefinition = "TEXT")
	private String revenueturnover;
	@Column(columnDefinition = "TEXT")
	private String companyregisteredname;

	// Incubation or Acceleration Program
	private Boolean currentlyincubated;

	private Boolean patented;
	@Column(columnDefinition = "TEXT")
	private String patentdocname;
	@Column(columnDefinition = "TEXT")
	private String incubationcentername;
	private String incubationagreement;
	private Boolean receivingsupport;

	// Product & Market
	@Column(columnDefinition = "TEXT")
	private String about;
	private Boolean intellectualprops;
	@Column(columnDefinition = "TEXT")
	private String marketanalysis;
	@Column(columnDefinition = "TEXT")
	private String technologystack;
	@Column(columnDefinition = "TEXT")
	private String overviewofproduct;
	private Boolean productorservicetested;
	@Column(columnDefinition = "TEXT")
	private String productorservicetesteddesc;
	@Column(columnDefinition = "TEXT")
	private String testingreports;
	@Column(columnDefinition = "TEXT")
	private String productoverview;
	@Column(columnDefinition = "TEXT")
	private String productorserviceunique;
	@Column(columnDefinition = "TEXT")
	private String solutionprocessdiag;

	// Business Strategy
	@Column(columnDefinition = "TEXT")
	private String businessmodel;
	@Column(columnDefinition = "TEXT")
	private String revenuegenerationmodel;
	@Column(columnDefinition = "TEXT")
	private String marketingstrategy;
	@Column(columnDefinition = "TEXT")
	private String customeracquisitioncost;
	@Column(columnDefinition = "TEXT")
	private String lifetimevalue;
	@Column(columnDefinition = "TEXT")
	private String customeracquisitiontimeline;
	private boolean deliveryoronetimesalespart;
	private boolean manufacturecomponents;
	@Column(columnDefinition = "TEXT")
	private String unitcosts;
	@Column(columnDefinition = "TEXT")
	private String solutionoverview;
	@Column(columnDefinition = "TEXT")
	private String letterofintent;
	@Column(columnDefinition = "TEXT")
	private String validationpurposes;
	private Boolean customercontactdetails;
	private Boolean lettersfrompotentialcustomers;
	// @Column(columnDefinition = "TEXT")
	// private String overviewdocument;
	private Boolean existingcustomerpresent;
	@Column(columnDefinition = "TEXT")
	private String customerdetails;
	@Column(columnDefinition = "TEXT")
	private String solutionaddressproblem;

	// Traction & Achievements
	@Column(columnDefinition = "TEXT")
	private String noofcustomers;
	@Column(columnDefinition = "TEXT")
	private String growthrate;
	@Column(columnDefinition = "TEXT")
	private String majorachievements;
	@Column(columnDefinition = "TEXT")
	private String fulltimeemployee;
	@Column(columnDefinition = "TEXT")
	private String parttimeemployee;
	private boolean currentlyaccelator;
	@Column(columnDefinition = "TEXT")
	private String accelatorprogramname;
	@Column(columnDefinition = "TEXT")
	private String linktomedia;
	@Column(columnDefinition = "TEXT")
	private String linktolinkedin;
	@Column(columnDefinition = "TEXT")
	private String problemidentified;
	@Column(columnDefinition = "TEXT")
	private String problemaffectcustomers;

	// Funding Utilization
	@Column(columnDefinition = "TEXT")
	private String fundingrequest;
	@Column(columnDefinition = "TEXT")
	private String previousfundingrounds;
	@Column(columnDefinition = "TEXT")
	private String fundAmount;
	@Column(columnDefinition = "TEXT")
	private String purpose;

	// Supporting Documents
	@Column(columnDefinition = "TEXT")
	private String pitchdeckname;
	@Column(columnDefinition = "TEXT")
	private String elevatorpitch;
	@Column(columnDefinition = "TEXT")
	private String videopitchlink;
	@Column(columnDefinition = "TEXT")
	private String financialprojectionsname;
	@Column(columnDefinition = "TEXT")
	private String userdataname;
	@Column(columnDefinition = "TEXT")
	private String analysisreportname;
	@Column(columnDefinition = "TEXT")
	private String supportingdocname;
	private boolean holdip;
	@Column(columnDefinition = "TEXT")
	private String ipcertificatename;

	// Declaration
	@Column(columnDefinition = "TEXT")
	private String termsandconditions;
	@Column(columnDefinition = "TEXT")
	private String privacyPolicy;
	private boolean acceptagreement;
	private boolean accepttermsandconditions;
	private boolean acceptprivacypolicy;
	private boolean accepttanseedterms;
	private boolean acceptscstterms;
	private boolean throughinvestorconnect;
	@Column(columnDefinition = "TEXT")
	private String applicationno;
	private boolean acceptndaterms;

	// Team Info
	private Boolean currentemployeepresent;
	private int teammemebers;
	@Column(columnDefinition = "TEXT")
	private String employeeroles;
	private Boolean holdingsharegt50;
	
	private boolean active;
	private boolean tanseedass;

	@Column(columnDefinition = "boolean default true")
	private boolean edit;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
	private ZonedDateTime createdtimestamp;

	@Column(columnDefinition = "TEXT")
	private String testimonial;

	@Column(columnDefinition = "TEXT")
	private String uniqueness;
	@Column(columnDefinition = "TEXT")
	private String expectedfunding;
	@Column(columnDefinition = "TEXT")
	private String utilizationdesc;

	@Column(columnDefinition = "TEXT")
	private String remarks;
	@Column(columnDefinition = "TEXT")
	private String moadocname;
	@Column(columnDefinition = "TEXT")
	private String udayamcertificatename;
	@Column(columnDefinition = "TEXT")
	private String partnershipdeedname;
	@Column(columnDefinition = "TEXT")
	private String pannumber;

	private boolean superedit;

}