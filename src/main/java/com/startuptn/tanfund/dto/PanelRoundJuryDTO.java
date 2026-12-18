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
public class PanelRoundJuryDTO {

	private long id;
	private long panelRoundsId;
	private long juryId;
	private String name;
	private String juryName;
	
	private int score;
	private String remarks;
	private boolean mentorTheStartup;
}
