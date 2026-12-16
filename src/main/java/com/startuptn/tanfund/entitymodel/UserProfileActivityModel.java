package com.startuptn.tanfund.entitymodel;

import com.fasterxml.jackson.annotation.JsonIgnoreType;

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
@Entity(name = "userprofileactivity")
@JsonIgnoreType
public class UserProfileActivityModel {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long userid;
	private long roleid;
	private long fundingprogramversionconfigid;
	private long userprofileid;

	@Column(columnDefinition = "TEXT")
	private String organizationtype;
	@Column(columnDefinition = "TEXT")
	private String organizationbrief;
	@Column(columnDefinition = "TEXT")
	private String organizationlogo;
	@Column(columnDefinition = "TEXT")
	private String estdyear;
	@Column(columnDefinition = "TEXT")
	private String city;
	@Column(columnDefinition = "TEXT")
	private String state;
	@Column(columnDefinition = "TEXT")
	private String country;
	private int noofportfoliostartups;
	@Column(columnDefinition = "TEXT")
	private String website;
	@Column(columnDefinition = "TEXT")
	private String pocname;
	@Column(columnDefinition = "TEXT")
	private String designation;
	@Column(columnDefinition = "TEXT")
	private String linkedin;
	@Column(columnDefinition = "TEXT")
	private String portfolio;
	@Column(columnDefinition = "TEXT")
	private String twitter;

	@Column(columnDefinition = "TEXT")
	private String preferredsectors;
	@Column(columnDefinition = "TEXT")
	private String investticketsize;
	private boolean revenuemaking;
	@Column(columnDefinition = "TEXT")
	private String minrevenue;
	@Column(columnDefinition = "TEXT")
	private String startupstages;
	@Column(columnDefinition = "TEXT")
	private String fundingstatuses;
	@Column(columnDefinition = "TEXT")
	private String geopreferences;
	private boolean opentocoinvest;
	@Column(columnDefinition = "TEXT")
	private String revenuestage;
	@Column(columnDefinition = "TEXT")
	private String startupevaluation;
	@Column(columnDefinition = "TEXT")
	private String comments;
	// @Column(columnDefinition = "TEXT")
	private String investmentcharacterstics;
	@Column(columnDefinition = "TEXT")
	private String investmentinstrumenttype;
	@Column(columnDefinition = "TEXT")
	private String businessmodels;
	@Column(columnDefinition = "TEXT")
	private String termsandconditions;
	@Column(columnDefinition = "TEXT")
	private String privacyPolicy;
	@Column(columnDefinition = "TEXT")
	private String expertise;
	private boolean accepttermsandconditions;
	private boolean acceptprivacypolicy;

	@Column(columnDefinition = "TEXT")
	private String totalinvestmentcommitted;
	@Column(columnDefinition = "TEXT")
	private String aun;
	private boolean investedintnbasedstartup;
	private int noofstartupsinpipeline;
	@Column(columnDefinition = "TEXT")
	private String pocemail;
	@Column(columnDefinition = "TEXT")
	private String pocphone;
	@Column(columnDefinition = "TEXT")
	private String startupevaluationother;
	@Column(columnDefinition = "TEXT")
	private String expectedvaluation;
}
