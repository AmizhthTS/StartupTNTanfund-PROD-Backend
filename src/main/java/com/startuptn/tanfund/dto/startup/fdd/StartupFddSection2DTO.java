package com.startuptn.tanfund.dto.startup.fdd;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupPatentsDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class StartupFddSection2DTO {

	private long id;
	private boolean editForm;
	private boolean superEdit;

	// Patents Documentation (with details like name, stage, number, doc name)
		private List<StartupPatentsDTO> patents;

		private String bankFacilityDocName;
		private byte[] bankFacilityDoc;
		private String bankFacilityDocURL;

		// Rental Agreement Documentation
		private String rentalAgreementDocName;
		private byte[] rentalAgreementDoc;
		private String rentalAgreementDocURL;

		// Advance Policy Documentation
		private String advancePolicyDocName;
		private byte[] advancePolicyDoc;
		private String advancePolicyDocURL;

		// ESOP Documentation
		private String esopDocName;
		private byte[] esopDoc;
		private String esopDocURL;

		// Company Loan Documentation
		private String companyLoanDocName;
		private String companyLoanDocURL;

		// Loan Declaration Documentation
		private String loanDeclarationDocName;
		private byte[] loanDeclarationDoc;
		private String loanDeclarationDocURL;

		// Liability Claim Documentation
		private String liabilityClaimDocName;
		private byte[] liabilityClaimDoc;
		private String liabilityClaimDocURL;

		// Ongoing Litigation Documentation
		private String ongoingLitigationDocName;
		private byte[] ongoingLitigationDoc;
		private String ongoingLitigationDocURL;

		// Pricing Policy Documentation
		private String pricingPolicyDocName;
		private byte[] pricingPolicyDoc;
		private String pricingPolicyDocURL;

		// Key Customer Documentation
		private String keyCustomerDocName;
		private byte[] keyCustomerDoc;
		private String keyCustomerDocURL;

		// Internal Control System Documentation
		private String internalControlSysDocName;
		private byte[] internalControlSysDoc;
		private String internalControlSysDocURL;

		// Notices Documentation
		private String noticesDocName;
		private byte[] noticesDoc;
		private String noticesDocURL;

		// Major Dispute Documentation
		private String majorDisputeDocName;
		private byte[] majorDisputeDoc;
		private String majorDisputeDocURL;
		
	private ResponseDTO response;
}