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
public class StartupDTO {

	private long id;
	private long startupId;
	private long partnerOrInvestorId;
	private long fundingprogramversionconfigid;

	private int selected;
	private String remarks;
	private String applicationNo;
	private boolean active;
	private String status;
	private String fund;
	private String email;
	private String phone;
	private String sector;
	private String city;
	private String category;
	private int OnboardType;
	private String onboard;
	private String date;

	private int inprogressRounds;
	private int completedRounds;
	private int totalRounds;

	// For Startup List
	private String startupName;
	private String partnerName;
	private String district;
	private String entityType;
	private String logo;
	private String investorName;

	private List<Long> startupIds;
	private List<Long> partnerOrInvestorIds;
	private ResponseDTO responseDTO;
	private boolean associate;

	private int reviewed;
	private int totalJury;
	private String currentRound;

	private int rank;
	private double score;
	private double weightedScore;
	private int weightedRank;
	private int categoryJuries;
	private boolean additionalInfoRequested;
	private boolean bddClarificationRequested;
	private boolean bddDDClarificationRequested;
	
	private String imageName;
	private byte[] image;
	private boolean cohorts;

	private List<JuryRoundsDTO> jury;
}
