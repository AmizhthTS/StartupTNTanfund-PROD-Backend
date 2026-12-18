package com.startuptn.tanfund.dto.startup;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupBusinessCustomerDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class StartupBusinessStrategyDTO {

	private long id;
	private long userid;
	private boolean editForm;
	private boolean superEdit;

	private String businessModel;
	private String revenueGenerationModel;
	private String marketingStrategy;
	private String customerAcquisitionCost;
	private String lifeTimeValue;

	private String uniqueness;
	private String expectedFunding;
	private String utilizationDesc;
	private String problemAffectCustomers;

	private String customerAcquisitionTimeline;
	private boolean deliveryOrOneTimeSalespart;
	private boolean manufactureComponents;
	private String unitCosts;
	private byte[] letterOfIntent;
	private String letterOfIntentName;
	private String validationPurposes;

	private Boolean existingCustomerPresent;
	private String customerDetails;
	private Boolean lettersFromPotentialCustomers;


	private String briefProblemStatement;
	private String briefProposedSolution;
	private String problemIdentified;
	
	private byte[] solutionProcessDiag;
	private String solutionProcessDiagName;


	private String solutionAddressProblem;
	private List<StartupBusinessCustomerDTO> startupBusinessCustomers;

	private ResponseDTO response;
}
