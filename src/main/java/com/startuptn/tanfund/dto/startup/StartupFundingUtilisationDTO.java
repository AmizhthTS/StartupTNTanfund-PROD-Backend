package com.startuptn.tanfund.dto.startup;

import java.util.List;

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
public class StartupFundingUtilisationDTO {

	private long id;
	private long userId;
	private boolean editForm;
	private boolean superEdit;
	
	private String uniqueness;
	private String expectedFunding;
	private String utilizationDesc;

	private String fundingRequest;
	private String previousFundingRounds;
	private List<StartupFundDetailsDTO> fundPurposeAmount;

	private ResponseDTO response;
}
