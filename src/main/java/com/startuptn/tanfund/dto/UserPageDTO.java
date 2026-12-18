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
public class UserPageDTO {

	private long investorId;
	private long roleId;
	private long count;
	private long totalPages;
	private int listSize;
	private int pageNumber;
	private String searchString;
	private int investorProfileType;
	private int active;
	private String download;
	private String startupStage;
	private String city;
	private String revenuStage;
	private Boolean acceptTanseedTerms;
	private boolean applicationStatus;
	private List<String> sectors;
	private List<String> email;
	private String sort;
	private String sortDirection;
	private boolean fav;

	private long totalStartups;
	private int totalInvestorsAssigned;
	private int totalStartupsAssigned;
	
	private List<UserDTO> responseModelList;
	private ResponseDTO response;
	private String organizationType;
}