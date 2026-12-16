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
public class StartupJuryDTO {

	private long id;
	private String roundName;
	private long startupId;
	private long partnerId;
	private boolean mentorTheStartup;
	private int score;
	private String remarks;
	private boolean recommend;
	private boolean showRounds;
	private int finalScore;
	private int avgScore;
	private String juryName;
	
	private List<StartupJuryDTO>  startupJury;

}
