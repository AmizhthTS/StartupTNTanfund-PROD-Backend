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
@Entity(name = "startupldddetails")
public class StartupLddDetailsModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupapplicationid;

	// section1
	private Boolean nonresidentshareholder;
	@Column(columnDefinition = "TEXT")
	private String nonresidentshareholderdoc;
	private Boolean femacompliances;
	private Boolean technologyusagefees;
	@Column(columnDefinition = "TEXT")
	private String technologyusagefeesdoc;
	@Column(columnDefinition = "TEXT")
	private String employeestockoptionplandoc;
	@Column(columnDefinition = "TEXT")
	private String financialstatementdoc;
	@Column(columnDefinition = "TEXT")
	private String shareholderagreementsdoc;
	@Column(columnDefinition = "TEXT")
	private String insurancepolicydoc;
	private Boolean licensedsoftware;
	@Column(columnDefinition = "TEXT")
	private String companysizetype;
	private Boolean employmentrestrictions;
	@Column(columnDefinition = "TEXT")
	private String employmentagreeforemploydoc;
	@Column(columnDefinition = "TEXT")
	private String companyauditreportdoc;
	private Boolean companyauditreport;
	private Boolean companylicensesnecessary;

	// section2
	@Column(columnDefinition = "TEXT")
	private String statutoryregisterspcsdoc;
	@Column(columnDefinition = "TEXT")
	private String rocpcsdoc;
	@Column(columnDefinition = "TEXT")
	private String shareholderminutespcsdoc;
	@Column(columnDefinition = "TEXT")
	private String statutoryregistersdoc;
	@Column(columnDefinition = "TEXT")
	private String rocdoc;
	@Column(columnDefinition = "TEXT")
	private String shareholderminutesdoc;
	private Boolean confirmofkmpappointment;
	private Boolean companyguarantee;
	@Column(columnDefinition = "TEXT")
	private String companyguaranteedoc;
	@Column(columnDefinition = "TEXT")
	private String section185186compliance;
	private Boolean section185186;
	private Boolean companyhavewebsite;
	private Boolean annualreturndisclosure;
	private Boolean companydetailsonwebsite;
	@Column(columnDefinition = "TEXT")
	public String shareissuetransferforms;
	private Boolean annualreturns;
	@Column(columnDefinition = "TEXT")
	private String annualreturnsdoc;
	private Boolean firmsportal;
	@Column(columnDefinition = "TEXT")
	public String employeeagreementdoc;
	@Column(columnDefinition = "TEXT")
	private String aoadoc;

	private boolean active;
	@Column(columnDefinition = "TEXT")
	private String createdby;
	private ZonedDateTime createdtimestamp;
	@Column(columnDefinition = "TEXT")
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
}
