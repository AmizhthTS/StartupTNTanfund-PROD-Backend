package com.startuptn.tanfund.dto.startup;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class SCSTStartupListDTO {

	private long count;
	private long totalPages;
	private int listSize;
	private int pageNumber;
	private long juryID;

	private boolean alert;
	private boolean notificationAlert;
	private String district;
	private String hub;
	private String searchString;
	private String appNoSearchString;
	private int onboardType;
	private int status;
	private int fromMonth;
	private int toMonthName;
	private int fromYear;
	private int toYear;
	private String phase;
	// 0 all
	// 1 pending with startup
	// 2 pending with stakeholder
	private int clarificationType;
	private String exportType;
	private boolean clarificationPendingWithstartup;
	private boolean clarificationPendingWithStakeholder;
	private String phaseValue;

	private ResponseDTO response;
	private List<StartupDTO> startups;
}