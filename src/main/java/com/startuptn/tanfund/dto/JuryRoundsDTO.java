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
public class JuryRoundsDTO {

	private long id;
	private String name;
	private int mentorTheStartup;
	private String remarks;
	private int score;
	private int recommended;
	private int status;
	private boolean markAsPresent;
	private List<String> suggestions;

	private List<StartupQuestionsDTO> startupQuestions;
}
