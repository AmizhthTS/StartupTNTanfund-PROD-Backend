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
public class StartupListDTO {

	private long count;
	private long totalPages;
	private int listSize;
	private int pageNumber;
	private String appNoSearchString;

	private long fundId;
	private long fundVersionId;
	private boolean associatedList;
	private long panelRoundId;
	private String startupCategory;
	private String report;
	private String district;
	private String hub;
	private String fund;
	private String searchString;
	private String download;
	private List<String> email;
	private int year;
	private int month;
	private int round;
	private long juryId;
	private long investorId;
	private List<String> sectors;
	private List<StartupDTO> startups;
	// private List<SCSTDetailsDTO> scstDetails;
	private List<TanseedNameListDTO> tanseedAppliedDeatils;
	private int status;

	private int OnboardType;
	private int sort;

	private int startYear;
	private int startMonth;
	private int endYear;
	private int endMonth;

	private String gender;
	private String preferredSectors;
	private String startDate;
	private String endDate;
	private boolean cohorts;

	private String phaseValue;

	private ResponseDTO response;
}
