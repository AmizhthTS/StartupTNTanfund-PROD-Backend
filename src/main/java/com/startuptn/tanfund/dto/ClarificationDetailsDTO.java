package com.startuptn.tanfund.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.startup.CompanyInvestmentsOrLoanDTO;
import com.startuptn.tanfund.dto.startup.ComplaintsAndLitigationDTO;
import com.startuptn.tanfund.dto.startup.DetailsOfBorrowingsDTO;
import com.startuptn.tanfund.dto.startup.ImmovablePropertiesDTO;
import com.startuptn.tanfund.dto.startup.IntellectualPropertyDTO;
import com.startuptn.tanfund.dto.startup.MaterialAgreementsDTO;
import com.startuptn.tanfund.dto.startup.RelatedPartyTransactionsDTO;
import com.startuptn.tanfund.dto.startup.RemunerationPaidToDirectorsDTO;
import com.startuptn.tanfund.dto.startup.StartupBorrowingsDTO;
import com.startuptn.tanfund.dto.startup.StartupBranchesDTO;
import com.startuptn.tanfund.dto.startup.StartupDirectorsIntCompaniesDTO;
import com.startuptn.tanfund.dto.startup.StartupFundHistoryDTO;
import com.startuptn.tanfund.dto.startup.StartupInsurancePoliciesDTO;
import com.startuptn.tanfund.dto.startup.StartupLabourLawDTO;
import com.startuptn.tanfund.dto.startup.StartupPolicyDTO;
import com.startuptn.tanfund.dto.startup.StartupShareHoldPatternDTO;
import com.startuptn.tanfund.dto.startup.StartupTeamDetailsDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class ClarificationDetailsDTO {

	private long id;
	private long clarificationId;
	private long partnerorInvestorId;
	private String attribute;
	private String value;
	private String fileUrl;
	private int status;
	private String type;

	private String time;

	private String clarification;
	private List<String> clarificationAll;
	private String response;
	private List<String> responseAll;
	private String documentName;
	private byte[] document;
	private String dinNos;

	private List<StartupFundHistoryDTO> fundRaisedHistory;
	private List<StartupPatentsDTO> patents;
	private List<VendorDTO> vendors;
	private List<StartupCompetitorsDTO> competitors;
	private List<FoundersDTO> founders;
	private List<StartupTeamDetailsDTO> employee;
	private List<String> awards;
	private List<StartupBusinessCustomerDTO> customers;
	private List<StartupDinDTO> startupDinDetails;

	private List<StartupDirectorsIntCompaniesDTO> directorsInterestedCompanies;
	private List<StartupShareHoldPatternDTO> shareHoldingPatterns;
	private List<StartupBorrowingsDTO> borrowings;
	private List<StartupInsurancePoliciesDTO> insurancePolicies;

	private List<StartupBranchesDTO> branches;
	private List<MaterialAgreementsDTO> materialAgreements;
	private List<IntellectualPropertyDTO> intellectualProperty;
	private List<ImmovablePropertiesDTO> immovableProperty;
	private List<ComplaintsAndLitigationDTO> complaintsAndLitigation;
	private List<StartupOrganizationChartDTO> startupTeams;
	private List<StartupLabourLawDTO> startupLabourLaw;
	private List<StartupPolicyDTO> startupPolicy;
	private List<StartupShareHoldPatternDTO> shareHoldPatterns;
	private List<RemunerationPaidToDirectorsDTO> remunerationPaidToDirectors;
	private List<RelatedPartyTransactionsDTO> relatedPartyTransactions;
	private List<DetailsOfBorrowingsDTO> detailsOfBorrowings;
	private List<CompanyInvestmentsOrLoanDTO> companyInvestmentOrLoans;

//	private Boolean nonResidentShareHolder;
//	private Boolean femaCompliances;
//	private Boolean technologyUsageFees;
//	private Boolean licensedSoftware;

	private List<LeaseRentalAgreementsDTO> leaseRentalAgreements;
	private List<BusinessSpecificLicenseDTO> businessSpecificLicenses;
	private List<CompanyInsurancePolicyDTO> companyInsurancePolicies;

	private List<CompanyStatutoryRegisterDTO> companyStatutoryRegisters;
	private List<CompanyRocFiledDTO> companyRocFiled;
	private List<CompanyMeetingsDTO> companyBoardMeetings;
	private List<CompanyMeetingsDTO> companyGeneralMeetings;
	private List<ExistingAuditorAppointmentDTO> existingAuditorAppointments;
	private List<AnnualFilingsLast3YearsDTO> annualFilingsLast3Years;

}
