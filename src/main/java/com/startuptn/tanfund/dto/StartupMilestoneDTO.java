package com.startuptn.tanfund.dto;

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
public class StartupMilestoneDTO {

	private long id;
	private long startupId;

	private long milestoneNumber;
	private String name;
	private String metricTrack;
	private String milestoneUp;
	private String milestoneDown;
	private long target;
	private String targetPercentage;
	private long currentlyAchieved;
	private String status;
	private String dueDate;
	private boolean favourite;
	private boolean edit;
	private String lastUpdatedTime;
	
	private String image;
	private String bgColour;
	private String barColour;
	private boolean requestEdit;
	
	private ResponseDTO response;
}
