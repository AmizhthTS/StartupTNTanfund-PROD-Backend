package com.startuptn.tanfund.dto.startup;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.AwardsDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupCompetitorsDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class StartupMarketCompetitorsDTO {

	private long id;
	private long userId;
	private boolean editForm;
	private boolean superEdit;

	private String targetCustomers;
	private String marketSize;
	private String marketSizeSource;
	private Boolean surveysConducted;
	private String surveyDetail;
	private String competitors;
	private String awardsorProjects;
	private String acquireCustomers;
	private List<StartupCompetitorsDTO> betterCompetitors;
	private String  betterThanCompetitiors;
	private List<AwardsDTO> awards;
	private ResponseDTO response;
}
