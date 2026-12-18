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
public class AdditionalInfoDTO {

	private long id;
	private String by;
	private String time;
	private String reason;
	private List<String> reasonAll;
	private String remarks;
	private int status;
	private String document;

	private String diligenceArea;
	private String observations;
	private String impact;
	private String risk;

	private String clarification;
	private List<String> clarificationList;
	private String proposeAction;
	private String startupcomment;

}