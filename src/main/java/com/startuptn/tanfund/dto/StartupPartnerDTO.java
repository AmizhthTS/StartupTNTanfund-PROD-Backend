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
public class StartupPartnerDTO {

	private long id;
	private long startupId;
	private long partnerOrInvestorId;
	private long fundingprogramversionconfigid;

	private int selected;
	private String answer;
	private String remarks;
	private String sector;
	private String stage;
	private boolean active;

	private int inprogressRounds;
	private int completedRounds;
	private int totalRounds;
	private int roundNo;

	private int roundFlag;
	// For Startup List
	private String startupName;
	private String partnerName;
	private String logo;
	private String comments;
	private String startupComments;

	private int categoryJuries;

	private int rank;
	private String score;
	private double weightedScore;
	private int weightedRank;

	private List<String> juryScore;

	private ResponseDTO response;
}
