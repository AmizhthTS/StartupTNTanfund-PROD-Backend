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
public class StartupStatusDTO {
	private int status;
	private String bddFirstConnectReportDoc;
	private String bddDeepDiveReportDoc;
	private String icReportDoc;
	private String pscReportDoc;
	private String lddReportDoc;
	private String fddReportDoc;
	private String cpLddReportDoc;
	private String cpFddReportDoc;
	private String csLddReportDoc;
	private String csFddReportDoc;

	private List<ReportCommentDTO> reportComments;
	private boolean generalBddadditionalInfoRequested;
	private boolean generalBddDDadditionalInfoRequested;
	private boolean additionalInfoRequested;
	private boolean bddClarificationRequested;
	private boolean bddDDClarificationRequested;
	private boolean lddClarificationRequested;
	private boolean fddClarificationRequested;
	private boolean enableValidation;
	private boolean bddSubmitButton;
	private boolean bddDeepDiveSubmitButton;
	private boolean lddSubmitButton;
	private boolean fddSubmitButton;
	private boolean cpSubmitButton;
	private boolean lddCpSubmitButton;
	private boolean fddCpSubmitButton;
	private boolean lddCsSubmitButton;
	private boolean fddCsSubmitButton;
	private boolean csSubmitButton;
	private boolean additionalInfoLddCpRequested;
	private boolean additionalInfoFddCpRequested;
	private boolean lddCpCompleted;
	private boolean fddCpCompleted;

	private boolean showlddVerified;
	private boolean showfddVerified;

	private boolean scstadminBddApproveButton;
	private boolean hubadminBddApproveButton;

	private boolean scstadminBddRecommendedButton;
	private boolean hubadminBddRecommendedButton;

	private boolean scstadminBddRejectedButton;
	private boolean hubadminBddRejectedButton;

	private boolean manuallyUpdated;

	private ResponseDTO response;
}