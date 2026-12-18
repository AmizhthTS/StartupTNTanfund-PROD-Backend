package com.startuptn.tanfund.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class StartupPartnersGetDTO {
	
	private long count;
	private long totalPages;
	private int listSize;
	private int pageNumber;
	private String searchString;
	private String fund;
	private boolean bddClarificationRequested;
	private boolean bddDDClarificationRequested;
	private boolean lddClarificationRequested;
	private boolean fddClarificationRequested;
	private boolean fddCpClarificationRequested;
	private boolean lddCpClarificationRequested;

	
	private List<StartupPartnerGetDTO> startupPartner;
	private ResponseDTO response;
}
