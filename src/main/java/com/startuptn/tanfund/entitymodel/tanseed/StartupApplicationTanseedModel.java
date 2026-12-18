package com.startuptn.tanfund.entitymodel.tanseed;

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
@Entity(name = "startupapplicationtanseed")
public class StartupApplicationTanseedModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long userid;

	// startup Details
	@Column(columnDefinition = "TEXT")
	private String applicationno;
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
	private String startupstage;
	@Column(columnDefinition = "TEXT")
	private String sector;
	@Column(columnDefinition = "TEXT")
	private String country;
	@Column(columnDefinition = "TEXT")
	private String state;
	@Column(columnDefinition = "TEXT")
	private String city;
	@Column(columnDefinition = "TEXT")
	private String briefstartupdescription;
	@Column(columnDefinition = "TEXT")
	private String briefproblemstatement;
	@Column(columnDefinition = "TEXT")
	private String briefproposedsolution;
	@Column(columnDefinition = "TEXT")
	private String website;
	@Column(columnDefinition = "TEXT")
	private String startupcategory;
	private Boolean dpiitregistered;
	@Column(columnDefinition = "TEXT")
	private String dpiitregnumber;
	@Column(columnDefinition = "TEXT")
	private String linkedin;

	// Fundings And Financials
	@Column(columnDefinition = "TEXT")
	private String tentativevaluation;
	@Column(columnDefinition = "TEXT")
	private String prefinvestortype;
	@Column(columnDefinition = "TEXT")
	private String investmentinstrumenttype;
	@Column(columnDefinition = "TEXT")
	private String revenustage;
	@Column(columnDefinition = "TEXT")
	private String investticketsize;
	@Column(columnDefinition = "TEXT")
	private String monthlyburnrate;
	@Column(columnDefinition = "TEXT")
	private String annualrevenue;
	@Column(columnDefinition = "TEXT")
	private String totalfundsraised;

	// Incubation or Acceleration Program
	private Boolean currentlyincubated;
	@Column(columnDefinition = "TEXT")
	private String incubationcentername;
	private Boolean receivingsupport;

	// Product & Market
	@Column(columnDefinition = "TEXT")
	private String about;
	private Boolean intellectualprops;
	@Column(columnDefinition = "TEXT")
	private String marketanalysis;
	@Column(columnDefinition = "TEXT")
	private String technologystack;
	private Boolean patented;

	// Business Strategy
	@Column(columnDefinition = "TEXT")
	private String businessmodel;
	@Column(columnDefinition = "TEXT")
	private String revenuegenerationmodel;
	@Column(columnDefinition = "TEXT")
	private String marketingstrategy;

	// Traction & Achievements
	@Column(columnDefinition = "TEXT")
	private String noofcustomers;
	@Column(columnDefinition = "TEXT")
	private String growthrate;
	@Column(columnDefinition = "TEXT")
	private String majorachievements;
	@Column(columnDefinition = "TEXT")
	private String testimonial;
	@Column(columnDefinition = "TEXT")
	private String previousfundingrounds;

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

	// Declaration
	@Column(columnDefinition = "TEXT")
	private String agreement;
	private String tanseedagreement;
	private boolean acceptagreement;
	private boolean accepttermsandconditions;
	private boolean acceptprivacypolicy;
	private boolean accepttanseedterms;
	private boolean tanseedass;

	private boolean edit;
	private boolean active;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
	private ZonedDateTime createdtimestamp;
}