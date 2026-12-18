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
public class StartupSupportingDocDTO {

	private long id;
	private long userid;
	private boolean editForm;
	private boolean superEdit;

	private boolean holdIP;
	private byte[] ipCertificate;
	private String ipCertificateName;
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
	
	private Boolean supportRequired;
	private String furtherSupport;
	
	private String uniqueness;
	private String expectedFunding;
	private String utilizationDesc;
	
	private ResponseDTO response;
}
