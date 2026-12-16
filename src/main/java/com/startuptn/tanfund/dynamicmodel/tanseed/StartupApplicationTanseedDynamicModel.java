package com.startuptn.tanfund.dynamicmodel.tanseed;

import java.time.ZonedDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class StartupApplicationTanseedDynamicModel {

	private long id;
	private long userid;

	private String applicationno;
	private String startuplogoname;

	private String entitytype;
	private String entitytypeother;

	private String incorporateddate;

	private String incorpcertificatename;

	private String startupstage;

	private String sector;
	private String country;

	private String state;
	private String city;

	private String briefstartupdescription;

	private String briefproblemstatement;

	private String briefproposedsolution;

	private String website;
	private String startupcategory;
	private Boolean dpiitregistered;

	private String dpiitregnumber;

	private String linkedin;

	// Fundings And Financials

	private String tentativevaluation;

	private String prefinvestortype;

	private String investmentinstrumenttype;

	private String revenustage;
	private String investticketsize;

	private String monthlyburnrate;

	private String annualrevenue;

	private String totalfundsraised;

	// Incubation or Acceleration Program
	private Boolean currentlyincubated;

	private String incubationcentername;
	private Boolean receivingsupport;

	// Product & Market

	private String about;
	private Boolean intellectualprops;

	private String marketanalysis;

	private String technologystack;
	private Boolean patented;

	// Business Strategy

	private String businessmodel;

	private String revenuegenerationmodel;

	private String marketingstrategy;

	// Traction & Achievements

	private String noofcustomers;

	private String growthrate;
	private String majorachievements;

	private String testimonial;
	private String previousfundingrounds;

	// Supporting Documents

	private String pitchdeckname;

	private String elevatorpitch;

	private String videopitchlink;

	private String financialprojectionsname;

	private String userdataname;

	private String analysisreportname;

	private String supportingdocname;

	// Declaration

	private String agreement;
	private String tanseedagreement;
	private boolean acceptagreement;
	private boolean accepttermsandconditions;
	private boolean acceptprivacypolicy;
	private boolean accepttanseedterms;
	private boolean tanseedass;

	private boolean edit;
	private boolean active;
	private String createdby;
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
	private ZonedDateTime createdtimestamp;
}