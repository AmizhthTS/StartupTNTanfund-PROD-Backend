package com.startuptn.tanfund.dto;

import java.time.LocalDate;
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
public class StartupMilestoneListDTO {

	private long count;
	private long totalPages;
	private int pageNumber;
	private int listSize;
	private long startupId;
	private String searchString;
	private int progress;
	private LocalDate startDate;
	private LocalDate endDate;

	private List<StartupMilestoneDTO> milestones;
	private ResponseDTO response;
}
