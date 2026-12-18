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
public class PanelRoundQuestionsJuryDTO {

	private long id;
	private long panelRoundQuestionsId;
	private long juryId;
	
	private int score;
	private int recommendation;
	private int finalScore;
	private String remarks;
	private ResponseDTO response;
}
