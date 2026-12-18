package com.startuptn.tanfund.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class CompanyMeetingsDTO {

	private long id;
	private long startupapplicationid;

	private String financialYear;
	private String date;
	private String remarks;
	private String type;
	
	private byte[] maintainedBoardDoc;
	private String maintainedBoardDocName;
	private String maintainedBoardDocURL;
	private String docname;

	private ResponseDTO response;
}
