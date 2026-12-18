package com.startuptn.tanfund.dto;

import java.util.List;
import java.util.Map;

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
public class StartupPartnerListDTO {

	private long count;
	private long totalPages;
	private int pageNumber;
	private int listSize;
	private String searchString;

	private int sort;

	private String key;
	private long panelRoundId;
	private boolean roundCompleted;
	private boolean showRank;
	private boolean enablePromoteRound;
	private boolean firstPanelRound;
    private List<JuryStartupCountDTO> juryStartupCountList;
	private List<String> juryNames;
	private List<StartupPartnerDTO> startups;
	private ResponseDTO response;
}
