package com.startuptn.tanfund.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class StartupScoreDetailsDTO {

	private String name;
	private String juries;
	private double weightedScore;
}