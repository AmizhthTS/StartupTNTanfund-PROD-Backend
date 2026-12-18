package com.startuptn.tanfund.dto;

import java.util.List;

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
public class StartupRoundsDTO {

	private long id;
	private long panelRoundId;

	private String startupName;
	private String roundName;
	private double avgScore;
	private String remarks;
	private int status;
	private int panelRoundJuryStatus;
	private boolean completed;
	private List<String> suggestions;
	private int roundNo;

	private List<JuryRoundsDTO> jury;
	private List<StartupQuestionsDTO> startupQuestions;

	private ResponseDTO response;

}
