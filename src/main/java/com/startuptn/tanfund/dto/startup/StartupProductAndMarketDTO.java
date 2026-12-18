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
public class StartupProductAndMarketDTO {

	private long id;
	private long userid;
	private boolean editForm;
	private boolean superEdit;

	private String about;
	private Boolean intellectualProps;
	private String marketAnalysis;

	private String uniqueness;
	private String expectedFunding;
	private String utilizationDesc;

	private String overviewOfProduct;
	private Boolean productOrServiceTested;
	private String productOrServiceTestedDesc;
	private String productOrServiceUnique;

	private String testingReportName;
	private byte[] testingReport;
	private String productOverviewName;
	private byte[] productOverview;
	private String solutionProcessDiagName;
	private byte[] solutionProcessDiag;
	private List<String> technologyStack;
	private List<StartupProductsDTO> products;

	private ResponseDTO response;
}
