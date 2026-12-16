package com.startuptn.tanfund.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class StartupQuestionsListDTO {

	private long id;
	private long startupId;
	private long partnerOrInvestorId;
	private long panelRoundId;

	private int mentorthestartup;
	private int status;
	private String remarks;
	private int recommend;
	private double finalscore;
	private boolean edit;
	private List<String> suggestions;
	private String statusMessage;

	private List<StartupRoundsDTO> startupRounds;
	private List<StartupQuestionsDTO> startupQuestions;
	private ResponseDTO response;
}
