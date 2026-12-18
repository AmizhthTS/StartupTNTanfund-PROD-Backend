package com.startuptn.tanfund.dto.startup;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.ResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class StartupDetailsDTO {

	private long id;
	private long userId;
	private boolean editForm;
	private boolean superEdit;
	private long status;

	private String startupName;
	private String startupPhone;
	private String startupEmail;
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
	private String briefStartupDescription;
	private String briefProblemStatement;
	private String briefProposedSolution;
	private String startupCategory;
	private Boolean dpiitRegistered;
	private String dpiitRegNumber;
	private String currentgrowthStage;
	private String companyRegisteredName;

	private String uniqueness;
	private String expectedFunding;
	private String utilizationDesc;
	private String address;
	private String certificateNumber;
	private long pincode;
	private String dpiitCertificateName;
	private byte[] dpiitCertificate;
	private String applicationNo;
	private String uniqueDesc;
	private String fundProjection;

	private boolean tanseedCohort;
	private String tanseedCohortData;
	private Boolean supportRequired;
	private String furtherSupport;
	
	private String moaDocName;
	private byte[] moaDoc;

	private String udayamCertificateName;
	private byte[] udayamCertificate;
	
	private String partnershipDeedName;
	private byte[] partnershipDeed;
	
	private String panNumber;
	
	private ResponseDTO response;
}
