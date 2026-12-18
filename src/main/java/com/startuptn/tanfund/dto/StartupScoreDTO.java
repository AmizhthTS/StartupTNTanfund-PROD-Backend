package com.startuptn.tanfund.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class StartupScoreDTO {

	private long startupId;
	private long panelroundId;
	private List<StartupScoreDetailsDTO> category;
	private ResponseDTO response;
}
