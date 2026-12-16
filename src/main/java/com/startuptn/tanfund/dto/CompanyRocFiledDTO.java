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
public class CompanyRocFiledDTO {

	private long id;
	private long startupApplicationId;
	
	private String financialYear;
	private Boolean formFiled;
	private String remarks;
	
	private byte[] filedRocDoc;
	private String filedRocDocName;
	private String filedRocDocURL;
	private String docname;
	
	private ResponseDTO response;
}
