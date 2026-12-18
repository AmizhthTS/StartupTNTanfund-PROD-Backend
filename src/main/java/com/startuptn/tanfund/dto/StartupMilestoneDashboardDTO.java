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
public class StartupMilestoneDashboardDTO {

	private String lastUpadtedOn;
//	private String dueOn;
//	private String daysToGo;
	private String overallProgress;
	private String image;
	private String bgColour;
	private String barColour;

	private List<StartupMilestoneDTO> milestones;
	private List<MilestoneFavouriteDTO> favourites;
	private ResponseDTO response;

}
