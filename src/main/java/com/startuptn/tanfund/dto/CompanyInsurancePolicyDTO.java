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
public class CompanyInsurancePolicyDTO {

	private long id;
	private long startupApplicationId;

	private String name;
	private String type;
	private String covered;
	private String validity;
	
	private byte[] insuranceDoc;
	private String insuranceDocName;
	private String insuranceDocURL;
	private String docname;

	private ResponseDTO response;
}
