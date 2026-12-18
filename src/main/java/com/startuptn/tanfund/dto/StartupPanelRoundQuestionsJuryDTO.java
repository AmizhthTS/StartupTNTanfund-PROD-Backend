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
public class StartupPanelRoundQuestionsJuryDTO {

	private long id;
	private long startupPartnerRoundId;
	private long panelRoundQuestionsId;
	private int rating;
	private  boolean active;
	
	private String comments;
	
	private ResponseDTO response;
}
