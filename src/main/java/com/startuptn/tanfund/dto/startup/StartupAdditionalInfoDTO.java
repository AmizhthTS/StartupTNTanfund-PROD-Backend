package com.startuptn.tanfund.dto.startup;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.ResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class StartupAdditionalInfoDTO {

	private long id;
	private long startupId;
	private long userId;

	private String comments;
	private String startupComments;
	private boolean additionalInfo;
	private byte[] additionalDoc;
	private String additionalDocName;

	private String reason;
	private int status;
	private String type;

	private String diligenceArea;
	private String observations;
	private String impact;
	private String risk;

	private String clarification;
	private List<String> clarificationList;
	private String proposeAction;
	private String startupComment;

	private byte[] document;
	private String documentname;

	private ResponseDTO response;
}
