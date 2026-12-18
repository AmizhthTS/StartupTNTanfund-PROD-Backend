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
public class StartupSCSTProgressStatusDTO {

	private long id;
	private String startupName;
	private String applicationNumber;
	private String assignedHub;
	private String submittedDate;
	private int progressStatus;
	private ResponseDTO response;
}