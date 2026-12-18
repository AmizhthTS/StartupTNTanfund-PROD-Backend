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
public class DocumentRoomDTO {

	private long id;
	private long startupId;
	private String subject;
	private String body;
	private String docName;
	private byte[] doc;
	private String docUrl;
	private long status;
	private String response;

	private String requestedBy;
	private String requestedTime;

	private String submittedTime;
	private boolean docRoomAlert;
	private String startupName;
	private boolean enableRequestClosed;

}