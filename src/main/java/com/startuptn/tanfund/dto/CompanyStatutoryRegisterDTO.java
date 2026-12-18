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
public class CompanyStatutoryRegisterDTO {

	private long id;
	private long startupApplicationId;

	private String details;
	private String remarks;
	private byte[] statutoryRegisterDoc;
	private String statutoryRegisterDocName;
	private String statutoryRegisterDocURL;
	private String docname;

	private ResponseDTO response;
}
