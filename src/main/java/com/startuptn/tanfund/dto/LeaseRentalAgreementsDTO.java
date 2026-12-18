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
public class LeaseRentalAgreementsDTO {

	private long id;
	private long startupApplicationId;

	private String address;
	private String fileName;
	private String fileURL;
	private byte[] file;
	private String docname;
	
	private ResponseDTO response;
}
