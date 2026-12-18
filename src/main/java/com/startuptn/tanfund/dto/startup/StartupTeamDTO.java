package com.startuptn.tanfund.dto.startup;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.ResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class StartupTeamDTO {

	private long id;
	private long userid;

	private boolean editForm;
	private boolean superEdit;
	private Boolean currentEmployeePresent;
	private int teamMemebers;
	private List<String> employeeRoles;
	
	private Boolean holdingSharegt50;

	private List<StartupFoundersDTO> startupFounders;
	private List<StartupFoundersDTO> startupAdvisories;
	private List<StartupTeamDetailsDTO> startupTeams;
	private ResponseDTO response;
}
