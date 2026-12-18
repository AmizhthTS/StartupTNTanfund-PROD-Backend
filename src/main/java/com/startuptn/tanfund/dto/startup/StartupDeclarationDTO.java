package com.startuptn.tanfund.dto.startup;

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
public class StartupDeclarationDTO {

	private long id;
	private long userId;
	private boolean editForm;
	private boolean superEdit;

	private boolean initialSubmit;
	private boolean acceptTermsAndConditions;
	private boolean acceptPrivacyPolicy;
	private boolean acceptAgreement;
	private boolean acceptTanseedTerms;
	private boolean optedForTanseed;
	private boolean acceptscstTerms;
	private boolean throughInvestorConnect;
	private boolean acceptNDATerms;

	private String agreement;
	private String tanseedAgreement;
	
	private int scstStatus;

	private String uniqueness;
	private String expectedFunding;
	private String utilizationDesc;

	private ResponseDTO response;

}