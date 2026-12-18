package com.startuptn.tanfund.dto.startup;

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
public class StartupTeamDetailsDTO {
	private long id;
	private String name;
	private String role;
	private String responsibility;
	private String education;
	private String professionalExperience;
	private String relevantExperience;
	private String coveredUnderPF;
	private String type;

}
