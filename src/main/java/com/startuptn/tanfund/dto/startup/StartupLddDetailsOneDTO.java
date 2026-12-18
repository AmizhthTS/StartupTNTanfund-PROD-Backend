package com.startuptn.tanfund.dto.startup;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.BusinessSpecificLicenseDTO;
import com.startuptn.tanfund.dto.CompanyInsurancePolicyDTO;
import com.startuptn.tanfund.dto.LeaseRentalAgreementsDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupOrganizationChartDTO;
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
public class StartupLddDetailsOneDTO {

	private long id;

	private boolean editForm;
	private boolean superEdit;
	// Information from the Company
	// Existing non Editable
	private String mainAddress;
	private String incorporatedDate;

	private String moaDocURL;
	public String moaDocName;
	public byte[] moaDoc;

	private String employmentAgreeDocURL;
	public String employmentAgreeDocName;
	public byte[] employmentAgreeDoc;

	private String employmentAgreeForEmployDocURL;
	public String employmentAgreeForEmployDocName;
	public byte[] employmentAgreeForEmployDoc;

	private String bankStaComFinYearsDocURL;
	public String bankStaComFinYearsDocName;
	public byte[] bankStaComFinYearsDoc;

	private String aoaDocURL;
	public String aoaDocName;
	public byte[] aoaDoc;

	private List<StartupPatentsDTO> patents;
	private List<StartupTeamDetailsDTO> startupTeams;

	// New Fields
	private List<StartupBranchesDTO> branches;
	private Boolean nonResidentShareholder;

	private byte[] nonResidentShareholderDoc;
	private String nonResidentShareholderDocName;
	private String nonResidentShareholderDocURL;

	private Boolean femaCompliance;

	private Boolean technologyUsageFees;
	private byte[] technologyUsageFeesDoc;
	private String technologyUsageFeesDocName;
	private String technologyUsageFeesDocURL;

	private byte[] employeeStockOptionPlanDoc;
	private String employeeStockOptionPlanDocName;
	private String employeeStockOptionPlanDocURL;

	private byte[] shareholderAgreementsDoc;
	private String shareholderAgreementsDocName;
	private String shareholderAgreementsDocURL;

	private byte[] insurancePolicyDoc;
	private String insurancePolicyDocName;
	private String insurancePolicyDocURL;

	private byte[] financialStatementDoc;
	private String financialStatementDocName;
	private String financialStatementDocURL;

	private Boolean companyAuditReport;
	private byte[] companyAuditReportDoc;
	private String companyAuditReportDocName;
	private String companyAuditReportDocURL;

	private Boolean companyLicensesNecessary;

	private String companySizeType;
	private Boolean employmentRestrictions;
	private Boolean licensedSoftware;

	private List<LeaseRentalAgreementsDTO> leaseRentalAgreements;
	private List<BusinessSpecificLicenseDTO> businessSpecificLicenses;
	private List<CompanyInsurancePolicyDTO> companyInsurancePolicies;
	private List<MaterialAgreementsDTO> materialAgreements;
	private List<IntellectualPropertyDTO> intellectualProperty;
	private List<ImmovablePropertiesDTO> immovableProperty;
	private List<ComplaintsAndLitigationDTO> complaintsAndLitigation;
	private List<StartupLabourLawDTO> startupLabourLaw;
	private List<StartupPolicyDTO> startupPolicy;
	private List<StartupOrganizationChartDTO> startupOrganizationChart;
	private boolean aoaEditable;
	private boolean empAgreeEditable;

	private ResponseDTO response;

}