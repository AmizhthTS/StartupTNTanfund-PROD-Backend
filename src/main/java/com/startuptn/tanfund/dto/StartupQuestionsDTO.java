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
public class StartupQuestionsDTO {

	private long id;
	private long startupPanelRoundQuestionsId;
	private String question;
	private String questionType;
	private String answer;
	private int score;
	private String remarks;

	private List<ScoreDescriptionDTO> scoreDescription;

	private ResponseDTO response;
}
