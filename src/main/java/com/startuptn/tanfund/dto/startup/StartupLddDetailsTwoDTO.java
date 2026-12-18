package com.startuptn.tanfund.dto.startup;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.AnnualFilingsLast3YearsDTO;
import com.startuptn.tanfund.dto.CompanyMeetingsDTO;
import com.startuptn.tanfund.dto.CompanyRocFiledDTO;
import com.startuptn.tanfund.dto.CompanyStatutoryRegisterDTO;
import com.startuptn.tanfund.dto.ExistingAuditorAppointmentDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupOrganizationChartDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class StartupLddDetailsTwoDTO {

	private long id;

	private byte[] statutoryRegistersPcsDoc;
	private byte[] rocPcsDoc;
	private byte[] shareholderMinutesPcsDoc;
	private byte[] statutoryRegistersDoc;
	private byte[] rocDoc;
	private byte[] shareholderMinutesDoc;
	private byte[] companyGuaranteeDoc;
	private byte[] annualReturnsDoc;

	private String statutoryRegistersDocName;
	private String rocDocName;
	private String shareholderMinutesDocName;
	private String statutoryRegistersPcsDocName;
	private String rocDocPcsName;
	private String shareholderMinutesDocPcsName;
	private String companyGuaranteeDocName;
	private String annualReturnsDocName;

	private String statutoryRegistersDocURL;
	private String rocDocURL;
	private String shareholderMinutesDocURL;
	private String statutoryRegistersDocPcsURL;
	private String rocDocPcsURL;
	private String shareholderMinutesDocPcsURL;
	private String companyGuaranteeDocURL;
	private String annualReturnsDocURL;

	private boolean editForm;
	private boolean superEdit;
	private Boolean confirmOfKMPAppointment;
	private Boolean companyGuarantee;
	private Boolean section185186ComplianceCheck;
	private String section185186Compliance;

	private Boolean companyHaveWebsite;
	private Boolean annualReturnDisclosure;
	private Boolean companyDetailsOnWebsite;

	private String shareIssueTransferForms;
	private Boolean annualReturns;
	private Boolean firmsPortal;

	private List<AnnualFilingsLast3YearsDTO> annualFilingsLast3Years;
	private List<ExistingAuditorAppointmentDTO> existingAuditorAppointments;
	private List<CompanyMeetingsDTO> companyBoardMeetings;
	private List<CompanyMeetingsDTO> companyGeneralMeetings;
	private List<CompanyRocFiledDTO> companyRocFiled;
	private List<CompanyStatutoryRegisterDTO> companyStatutoryRegisters;
	
	private List<StartupShareHoldPatternDTO> shareHoldingPatterns;
	private List<StartupDirectorsIntCompaniesDTO> directorsInterestedCompanies;
	private List<RemunerationPaidToDirectorsDTO> remunerationPaidToDirectors;
	private List<RelatedPartyTransactionsDTO> relatedPartyTransactions;
	private List<DetailsOfBorrowingsDTO> detailsOfBorrowings;
	private List<CompanyInvestmentsOrLoanDTO> companyInvestmentsOrLoan;
	private List<StartupOrganizationChartDTO> startupOrganizationChart;

	private ResponseDTO response;

}