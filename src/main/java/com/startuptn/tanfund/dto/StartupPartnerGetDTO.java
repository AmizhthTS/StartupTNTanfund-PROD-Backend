package com.startuptn.tanfund.dto;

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
public class StartupPartnerGetDTO {

	private long id;
	private String applicationNo;
	private String date;
	private long partnerorInvestorId;
	private int selected;
	private String status;
	private String partnerComments;
	private boolean additionalInfo;
	private String partnerName;
	private ResponseDTO response;
}
