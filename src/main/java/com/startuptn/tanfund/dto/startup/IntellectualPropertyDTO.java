package com.startuptn.tanfund.dto.startup;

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
public class IntellectualPropertyDTO {

	private long id;
	private String property;
	private String details;
	private String status;
	private String ownedBy;
	
	private byte[] fileDoc;
	private String fileDocName;
	private String fileDocURL;
	
	private String docname;

}