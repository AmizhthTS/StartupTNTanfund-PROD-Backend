package com.startuptn.tanfund.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.startup.StartupApplicationDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class StartupGetDTO {

	private String startupName;
	private String startupEmail;
	private String startupPhone;
	private String applicationNo;
	private int score;
	private int selected;
	private String remarks;
	private boolean showRounds;
	private boolean showQuestions;
	private int roundNo;
	private String date;
	private int status;

	private boolean additionalInfoRequested;
	private boolean enableValidation;
	private String investorName;
	private String partnerName;

	private Boolean hubAdminApproved;
	private Boolean scstAdminApproved;

	private StartupApplicationDTO applicationForm;
	private List<PartnerPanelRoundsReviewDTO> partnerRoundReviews;
	private List<String> adminRemarks;
	private List<String> mentorRemarks;
	private String mentorshipSCSTremarks;
	private String mentorshipHubremarks;
	
	private List<PartnerSCSTRemarksDTO> scstAdminAllRemarks;

	private boolean superEditEnabled;

}
