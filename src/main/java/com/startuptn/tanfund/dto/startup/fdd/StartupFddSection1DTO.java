package com.startuptn.tanfund.dto.startup.fdd;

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
public class StartupFddSection1DTO {

	private long id;
	private boolean editForm;
	private boolean superEdit;


	// Alternate Software Documentation
	private String alternateSoftwareDocName;
	private byte[] alternateSoftwareDoc;
	private String alternateSoftwareDocURL;

	// Tie-Up Documentation
	private String tieUpDocName;
	private byte[] tieUpDoc;
	private String tieUpDocURL;

	// Customer Profit Documentation
	private String customerProfitDocName;
	private byte[] customerProfitDoc;
	private String customerProfitDocURL;

	// Resigned Directors Documentation
	private String resignedDirectorsDocName;
	private byte[] resignedDirectorsDoc;
	private String resignedDirectorsDocURL;

	// Business Plan Documentation
	private String businessPlanDocName;
	private byte[] businessPlanDoc;
	private String businessPlanDocURL;

	// Cash Flow Statement Documentation
	private String cashFlowStatementDocName;
	private byte[] cashFlowStatementDoc;
	private String cashFlowStatementDocURL;

	// Existing FDD Report Documentation
	private String existingFddReportDocName;
	private byte[] existingFddReportDoc;
	private String existingFddReportDocURL;

	// SHA Documentation
	private String shaDocName;
	private byte[] shaDoc;
	private String shaDocURL;

	// Valuation Certificate Documentation
	private String valuationCertificateDocName;
	private byte[] valuationCertificateDoc;
	private String valuationCertificateDocURL;

	// Physical Verification Documentation
	private String physicalVerificationDocName;
	private byte[] physicalVerificationDoc;
	private String physicalVerificationDocURL;
	
	private Boolean priorOperations;
	private Boolean priorEntity;
	private String otherNecessaryDocName;
	private byte[] otherNecessaryDoc;
	private String otherNecessaryDocURL;

	private ResponseDTO response;
}