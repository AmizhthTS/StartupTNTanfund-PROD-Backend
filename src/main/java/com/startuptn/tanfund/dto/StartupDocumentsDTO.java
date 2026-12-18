package com.startuptn.tanfund.dto;

import java.util.List;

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
public class StartupDocumentsDTO {

	private long id;
	private long startupId;
	private boolean editForm;
	private boolean superEdit;

	private byte[] bankStaComFinYearsDoc;
	private String bankStaComFinYearsDocName;
	private String bankStaComFinYearsDocURL;
	private byte[] bankStaComFinYearsExcel;
	private String bankStaComFinYearsExcelName;
	private String bankStaComFinYearsExcelURL;
	private String disOfRelaParty;
	private byte[] quotationsDoc;
	private String quotationsDocName;
	private String quotationsDocURL;
	private byte[] textSummaryDoc;
	private String textSummaryDocName;
	private String textSummaryDocURL;
	private byte[] businessPlanDoc;
	private String businessPlanDocName;
	private String businessPlanDocURL;

	private byte[] auditFinancialDoc;
	private String auditFinancialDocName;
	private String auditFinancialDocURL;
	private byte[] aoaDoc;
	private String aoaDocName;
	private String aoaDocURL;
	private byte[] startupIndiaDoc;
	private String startupIndiaDocName;
	private String startupIndiaDocURL;
	private String gstLogin;
	private String gstPassword;
	private String incTaxLogin;
	private String incTaxPassword;
	private byte[] filedCopiesDoc;
	private String filedCopiesDocName;
	private String filedCopiesDocURL;
	private byte[] dir3KycDoc;
	private String dir3KycDocName;
	private String dir3KycDocURL;
	private byte[] inc20ADoc;
	private String inc20ADocName;
	private String inc20ADocURL;
	private byte[] formAocDoc;
	private String formAocDocName;
	private String formAocDocURL;
	private byte[] formMgtDoc;
	private String formMgtDocName;
	private String formMgtDocURL;
	private byte[] formDptDoc;
	private String formDptDocName;
	private String formDptDocURL;
	private byte[] esiChllansDoc;
	private String esiChllansDocName;
	private String esiChllansDocURL;
	private byte[] pfChallansDoc;
	private String pfChallansDocName;
	private String pfChallansDocURL;
	private byte[] detailsOfShopDoc;
	private String detailsOfShopDocName;
	private String detailsOfShopDocURL;
	private byte[] detailsOfProfDoc;
	private String detailsOfProfDocName;
	private String detailsOfProfDocURL;
	private byte[] companyLoanDoc;
	private String companyLoanDocName;
	private String companyLoanDocURL;
	private byte[] auditorConfirmDoc;
	private String auditorConfirmDocName;
	private String auditorConfirmDocURL;
	private String auditorConfirm;
	private byte[] employmentAgreeDoc;
	private String employmentAgreeDocName;
	private String employmentAgreeDocURL;
	private String employeeBreakup;
	private byte[] llpIncorporationDoc;
	private String llpIncorporationDocName;
	private String llpIncorporationDocURL;
	private byte[] llpAgreeDoc;
	private String llpAgreeDocName;
	private String llpAgreeDocURL;
	private String dpinOfAllDesigPartners;
	private byte[] filLipDoc;
	private String filLipDocName;
	private String filLipDocURL;
	private byte[] runLlpDoc;
	private String runLlpDocName;
	private String runLlpDocURL;
	private byte[] form3LlpDoc;
	private String form3LlpDocName;
	private String form3LlpDocURL;
	private byte[] form8SasDoc;
	private String form8SasDocName;
	private String form8SasDocURL;
	private byte[] form11LlpDoc;
	private String form11LlpDocName;
	private String form11LlpDocURL;
	private String dinNos;

	private List<VendorDTO> vendorDetails;
	private List<StartupDinDTO> startupDinDetails;

	private Boolean existingCustomerPresent;

	private ResponseDTO response;
}