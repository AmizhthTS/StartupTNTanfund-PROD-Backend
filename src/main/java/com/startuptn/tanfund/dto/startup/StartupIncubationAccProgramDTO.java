package com.startuptn.tanfund.dto.startup;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupPatentsDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class StartupIncubationAccProgramDTO {

	private long id;
	private long userId;
	private boolean editForm;
	private boolean superEdit;

	private Boolean currentlyIncubated;
	private String incubationCenterName;

	private Boolean patented;

	private byte[] incubationAgreement;
	private String incubationAgreementName;

	private String uniqueness;
	private String expectedFunding;
	private String utilizationDesc;

	private Boolean receivingSupport;
	private List<StartupSupportOrganisationDTO> organizationalSupport;
	private List<StartupPatentsDTO> patents;

	private ResponseDTO response;
}
