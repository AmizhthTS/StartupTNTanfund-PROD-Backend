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
public class FDDPriorityDocumentsDTO {

	private long id;
	
	private boolean editForm;
	private boolean superEdit;


	private String provFinancialDocName;
	private byte[] provFinancialDoc;
	private String provFinancialDocURL;

	private String misDocName;
	private byte[] misDoc;
	private String misDocURL;

	private String revenueDocName;
	private byte[] revenueDoc;
	private String revenueDocURL;

	private String ecommerceStatementDocName;
	private byte[] ecommerceStatementDoc;
	private String ecommerceStatementDocURL;

	private String payrollDocName;
	private byte[] payrollDoc;
	private String payrollDocURL;

	private String shareCapitalDocName;
	private byte[] shareCapitalDoc;
	private String shareCapitalDocURL;

	private String fixedAssetsDocName;
	private byte[] fixedAssetsDoc;
	private String fixedAssetsDocURL;

	private String bankBalanceConfrmDocName;
	private byte[] bankBalanceConfrmDoc;
	private String bankBalanceConfrmDocURL;

	private String receivablesDocName;
	private byte[] receivablesDoc;
	private String receivablesDocURL;

	private String payablesDocName;
	private byte[] payablesDoc;
	private String payablesDocURL;

	private String filingsDocName;
	private byte[] filingsDoc;
	private String filingsDocURL;

	private String secretarilaRecordsDocName;
	private byte[] secretarilaRecordsDoc;
	private String secretarilaRecordsDocURL;

	private String billsDocName;
	private byte[] billsDoc;
	private String billsDocURL;

	private String auditFinancialDocName;
	private byte[] auditFinancialDoc;
	private String auditFinancialDocURL;

	private String auditFinancialExcelName;
	private byte[] auditFinancialExcel;
	private String auditFinancialExcelURL;

	private String bankStatementDocName;
	private byte[] bankStatementDoc;
	private String bankStatementDocURL;
	
	private String bankStatementExcelName;
	private byte[] bankStatementExcel;
	private String bankStatementExcelURL;

	private String statutoryComplianceDocName;
	private byte[] statutoryComplianceDoc;
	private String statutoryComplianceDocURL;
	
	private String businessCertificateDocName;
	private byte[] businessCertificateDoc;
	private String businessCertificateDocURL;
	
	private  byte[] accountingDataDoc ;
	private String accountingDataDocName;
	private String accountingDataDocURL;
	
	private String moaDocName;
	private String moaDocURL;

	private String aoaDocName;
	private String aoaDocURL;

	private String startupIndiaDocName ;
	private String startupIndiaDocURL;




	private ResponseDTO response;
}