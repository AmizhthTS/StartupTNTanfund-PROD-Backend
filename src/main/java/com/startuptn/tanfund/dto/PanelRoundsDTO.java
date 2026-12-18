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
public class PanelRoundsDTO {

	private long id;
	private long panelRoundQuestionTemplateId;
	private String name;
	private boolean enableJuryEdit;
	private Long sequence;

	private List<PanelRoundQuestionsDTO> panelRoundQuestions;
	private List<PanelRoundJuryDTO> panelRoundJury;
	private List<Long> juries;
	private List<String> juryNames;
}
