package com.startuptn.tanfund.service.implementation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.dto.ClarificationDTO;
import com.startuptn.tanfund.dto.ClarificationDetailsDTO;
import com.startuptn.tanfund.dto.FoundersDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupBusinessCustomerDTO;
import com.startuptn.tanfund.dto.StartupCompetitorsDTO;
import com.startuptn.tanfund.dto.StartupOrganizationChartDTO;
import com.startuptn.tanfund.dto.StartupPatentsDTO;
import com.startuptn.tanfund.dto.startup.ComplaintsAndLitigationDTO;
import com.startuptn.tanfund.dto.startup.ImmovablePropertiesDTO;
import com.startuptn.tanfund.dto.startup.MaterialAgreementsDTO;
import com.startuptn.tanfund.dto.startup.StartupBranchesDTO;
import com.startuptn.tanfund.dto.startup.StartupLabourLawDTO;
import com.startuptn.tanfund.dto.startup.StartupTeamDetailsDTO;
import com.startuptn.tanfund.entitymodel.AwardsModel;
import com.startuptn.tanfund.entitymodel.ComplaintsAndLitigationModel;
import com.startuptn.tanfund.entitymodel.FddConfigModel;
import com.startuptn.tanfund.entitymodel.ImmovablePropertyModel;
import com.startuptn.tanfund.entitymodel.IntellectualPropertyModel;
import com.startuptn.tanfund.entitymodel.MaterialAgreementsModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupBranchesModel;
import com.startuptn.tanfund.entitymodel.StartupBusinessCustomerModel;
import com.startuptn.tanfund.entitymodel.StartupCompetitorsModel;
import com.startuptn.tanfund.entitymodel.StartupDocumentsModel;
import com.startuptn.tanfund.entitymodel.StartupFddModel;
import com.startuptn.tanfund.entitymodel.StartupFoundersModel;
import com.startuptn.tanfund.entitymodel.StartupLabourLawModel;
import com.startuptn.tanfund.entitymodel.StartupLddDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupMarketCompetitorsModel;
import com.startuptn.tanfund.entitymodel.StartupOrganizationChartModel;
import com.startuptn.tanfund.entitymodel.StartupPatentsModel;
import com.startuptn.tanfund.entitymodel.StartupTeamDetailsModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.fdd.StartupFddDetailsModel;
import com.startuptn.tanfund.entitymodel.fdd.StartupPriorityDocuments;
import com.startuptn.tanfund.repository.AwardsRepository;
import com.startuptn.tanfund.repository.ComplaintsAndLitigationRepository;
import com.startuptn.tanfund.repository.FddConfigRepository;
import com.startuptn.tanfund.repository.ImmovablePropertyRepository;
import com.startuptn.tanfund.repository.IntellectualPropertyRepository;
import com.startuptn.tanfund.repository.MaterialAgreementsRepository;
import com.startuptn.tanfund.repository.StartupFddDetailsRepository;
import com.startuptn.tanfund.repository.StartupApplicationRepository;
import com.startuptn.tanfund.repository.StartupBranchesRepository;
import com.startuptn.tanfund.repository.StartupBusinessCustomerRepository;
import com.startuptn.tanfund.repository.StartupCompetitorsRepository;
import com.startuptn.tanfund.repository.StartupDocumentsRespository;
import com.startuptn.tanfund.repository.StartupFddRepository;
import com.startuptn.tanfund.repository.StartupFoundersRepository;
import com.startuptn.tanfund.repository.StartupLabourLawRepository;
import com.startuptn.tanfund.repository.StartupLddDetailsRepository;
import com.startuptn.tanfund.repository.StartupMarketCompetitorsRepository;
import com.startuptn.tanfund.repository.StartupOrganizationChartRepository;
import com.startuptn.tanfund.repository.StartupPatentsRepository;
import com.startuptn.tanfund.repository.StartupPriorityDocumentsRepository;
import com.startuptn.tanfund.repository.StartupTeamDetailsRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.util.AWSUtil;
import com.startuptn.tanfund.util.AesUtil;

@Service
public class PartnerFDDServiceImpl {

	@Autowired
	private StartupApplicationRepository startupApplicationRepository;

	@Autowired
	private FddConfigRepository fddConfigRepository;

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private StartupFddRepository startupFddRepository;

	@Autowired
	private StartupPriorityDocumentsRepository startupPriorityDocumentsRepository;

	@Autowired
	private StartupDocumentsRespository startupDocumentsRespository;

	@Autowired
	private StartupFddDetailsRepository fddRepository;

	@Autowired
	private StartupPatentsRepository startupPatentsRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private StartupMarketCompetitorsRepository startupMarketCompetitorsRepository;

	@Autowired
	private StartupCompetitorsRepository startupCompetitorsRepository;

	@Autowired
	private AwardsRepository awardsRepository;

	@Autowired
	private StartupFoundersRepository startupFoundersRepository;

	@Autowired
	private StartupTeamDetailsRepository startupTeamDetailsRepository;

	@Autowired
	private StartupBusinessCustomerRepository startupBusinessCustomerRepository;

	@Autowired
	private StartupOrganizationChartRepository startupOrganizationChartRepository;

	@Autowired
	private StartupLddDetailsRepository startupLddDetailsRepository;

	@Autowired
	private StartupBranchesRepository startupBranchesRepository;

	@Autowired
	private ImmovablePropertyRepository immovablePropertyRepository;

	@Autowired
	private IntellectualPropertyRepository intellectualPropertyRepository;

	@Autowired
	private ComplaintsAndLitigationRepository complaintsAndLitigationRepository;

	@Autowired
	private StartupLabourLawRepository startupLabourLawRepository;

	@Autowired
	private MaterialAgreementsRepository materialAgreementsRepository;

	public ClarificationDTO fddList(ClarificationDTO clarificationDTO, UserModel userModel) {

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(clarificationDTO.getStartupId(), true);

		List<FddConfigModel> fddConfigModelList = null;
		if (clarificationDTO.getCategory().equals("prioritydocuments")) {
			fddConfigModelList = fddConfigRepository.findByActiveAndTitleAndRound(true, "prioritydocuments",
					clarificationDTO.getRound());
			if (fddConfigModelList != null && fddConfigModelList.size() > 0) {
				clarificationDTO = priorityDocuments(fddConfigModelList, startupApplicationModel.getId(),
						clarificationDTO.getStartupId());
			}
		} else if (clarificationDTO.getCategory().equals("fddsection1")) {
			fddConfigModelList = fddConfigRepository.findByActiveAndTitleAndRound(true, "fddsection1",
					clarificationDTO.getRound());
			if (fddConfigModelList != null && fddConfigModelList.size() > 0) {
				clarificationDTO = fddsection1(fddConfigModelList, startupApplicationModel.getId(),
						clarificationDTO.getStartupId());
			}
		} else if (clarificationDTO.getCategory().equals("fddsection2")) {
			fddConfigModelList = fddConfigRepository.findByActiveAndTitleAndRound(true, "fddsection2",
					clarificationDTO.getRound());
			if (fddConfigModelList != null && fddConfigModelList.size() > 0) {
				clarificationDTO = fddsection2(fddConfigModelList, startupApplicationModel.getId(),
						clarificationDTO.getStartupId());
			}
		} else if (clarificationDTO.getCategory().equals("prior1")) {
			fddConfigModelList = fddConfigRepository.findByActiveAndTitleAndRound(true, "prior1",
					clarificationDTO.getRound());
			if (fddConfigModelList != null && fddConfigModelList.size() > 0) {
				clarificationDTO = prior1(fddConfigModelList, startupApplicationModel.getId(),
						clarificationDTO.getStartupId());
			}
		} else if (clarificationDTO.getCategory().equals("prior2")) {
			fddConfigModelList = fddConfigRepository.findByActiveAndTitleAndRound(true, "prior2",
					clarificationDTO.getRound());
			if (fddConfigModelList != null && fddConfigModelList.size() > 0) {
				clarificationDTO = prior2(fddConfigModelList, startupApplicationModel.getId(),
						clarificationDTO.getStartupId());
			}
		} else if (clarificationDTO.getCategory().equals("prior3")) {
			fddConfigModelList = fddConfigRepository.findByActiveAndTitleAndRound(true, "prior3",
					clarificationDTO.getRound());
			if (fddConfigModelList != null && fddConfigModelList.size() > 0) {
				clarificationDTO = prior3(fddConfigModelList, startupApplicationModel.getId(),
						clarificationDTO.getStartupId());
			}
		} else if (clarificationDTO.getCategory().equals("prior4")) {
			fddConfigModelList = fddConfigRepository.findByActiveAndTitleAndRound(true, "prior4",
					clarificationDTO.getRound());
			if (fddConfigModelList != null && fddConfigModelList.size() > 0) {
				clarificationDTO = prior4(fddConfigModelList, startupApplicationModel.getId(),
						clarificationDTO.getStartupId());
			}
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		clarificationDTO.setResponse(response);
		return clarificationDTO;
	}

	private ClarificationDTO priorityDocuments(List<FddConfigModel> fddConfigModelList, long startupApplicationId,
			long startupid) {
		ClarificationDTO clarificationDTO = new ClarificationDTO();
		List<ClarificationDetailsDTO> clarificationDetailsDTOList = new ArrayList<>();
		for (FddConfigModel fddConfigModel : fddConfigModelList) {
			ClarificationDetailsDTO clarificationDetailsDTO = new ClarificationDetailsDTO();
			clarificationDetailsDTO.setId(fddConfigModel.getId());
			clarificationDetailsDTO.setAttribute(fddConfigModel.getDisplayname());

			StartupFddModel startupFddModel = startupFddRepository
					.findByFddconfigidAndStartupidAndActive(fddConfigModel.getId(), startupid, true);
			if (startupFddModel != null) {
				clarificationDetailsDTO.setStatus(startupFddModel.getStatus());

				String clarification = "";
				if (startupFddModel.getClarification() != null && startupFddModel.getClarification().contains("#")) {
					String[] splitComments = startupFddModel.getClarification().split("#");
					clarification = splitComments[0];
					clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
					clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
				} else {
					clarification = startupFddModel.getClarification();
				}
				clarificationDetailsDTO.setClarification(clarification);
				clarificationDetailsDTO.setResponse(startupFddModel.getResponse());

				if (startupFddModel.getDocumentName() != null && !startupFddModel.getDocumentName().isEmpty()) {
					String preSignedFileUrl = awsUtil.getpreSignedFile(5, startupFddModel.getDocumentName());
					if (!preSignedFileUrl.isEmpty()) {
						clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
					}
				}
			}

			StartupPriorityDocuments startupPriorityDocumentsModel = startupPriorityDocumentsRepository
					.findByStartupapplicationidAndActive(startupApplicationId, true);
			if (startupPriorityDocumentsModel != null) {
				if (fddConfigModel.getAttribute().equalsIgnoreCase("accountingdatadocname")) {
					if (startupPriorityDocumentsModel.getAccountingdatadocname() != null
							&& !startupPriorityDocumentsModel.getAccountingdatadocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getAccountingdatadocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}

				if (fddConfigModel.getAttribute().equalsIgnoreCase("provfinancialdocname")) {
					if (startupPriorityDocumentsModel.getProvfinancialdocname() != null
							&& !startupPriorityDocumentsModel.getProvfinancialdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getProvfinancialdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("auditfinancialdocname")) {
					if (startupPriorityDocumentsModel.getAuditfinancialdocname() != null
							&& !startupPriorityDocumentsModel.getAuditfinancialdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getAuditfinancialdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("auditfinancialexcelname")) {
					if (startupPriorityDocumentsModel.getAuditfinancialexcelname() != null
							&& !startupPriorityDocumentsModel.getAuditfinancialexcelname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getAuditfinancialexcelname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("misdocname")) {
					if (startupPriorityDocumentsModel.getMisdocname() != null
							&& !startupPriorityDocumentsModel.getMisdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getMisdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("revenuedocname")) {
					if (startupPriorityDocumentsModel.getRevenuedocname() != null
							&& !startupPriorityDocumentsModel.getRevenuedocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getRevenuedocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("ecommercestatementdocname")) {
					if (startupPriorityDocumentsModel.getEcommercestatementdocname() != null
							&& !startupPriorityDocumentsModel.getEcommercestatementdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getEcommercestatementdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("payrolldocname")) {
					if (startupPriorityDocumentsModel.getPayrolldocname() != null
							&& !startupPriorityDocumentsModel.getPayrolldocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getPayrolldocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					} else {
						clarificationDetailsDTO.setFileUrl(
								"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Payroll_ShareCapital_Format.xlsx");
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("sharecapitaldocname")) {
					if (startupPriorityDocumentsModel.getSharecapitaldocname() != null
							&& !startupPriorityDocumentsModel.getSharecapitaldocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getSharecapitaldocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					} else {
						clarificationDetailsDTO.setFileUrl(
								"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Payroll_ShareCapital_Format.xlsx");
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("fixedassetsdocname")) {
					if (startupPriorityDocumentsModel.getFixedassetsdocname() != null
							&& !startupPriorityDocumentsModel.getFixedassetsdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getFixedassetsdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("bankbalanceconfrmdocname")) {
					if (startupPriorityDocumentsModel.getBankbalanceconfrmdocname() != null
							&& !startupPriorityDocumentsModel.getBankbalanceconfrmdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getBankbalanceconfrmdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("receivablesdocname")) {
					if (startupPriorityDocumentsModel.getReceivablesdocname() != null
							&& !startupPriorityDocumentsModel.getReceivablesdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getReceivablesdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("payablesdocname")) {
					if (startupPriorityDocumentsModel.getPayablesdocname() != null
							&& !startupPriorityDocumentsModel.getPayablesdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getPayablesdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("filingsdocname")) {
					if (startupPriorityDocumentsModel.getFilingsdocname() != null
							&& !startupPriorityDocumentsModel.getFilingsdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getFilingsdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("secretarilarecordsdocname")) {
					if (startupPriorityDocumentsModel.getSecretarilarecordsdocname() != null
							&& !startupPriorityDocumentsModel.getSecretarilarecordsdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getSecretarilarecordsdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("billsdocname")) {
					if (startupPriorityDocumentsModel.getBillsdocname() != null
							&& !startupPriorityDocumentsModel.getBillsdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getBillsdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				// new

				if (fddConfigModel.getAttribute().equalsIgnoreCase("bankstatementdocname")) {
					if (startupPriorityDocumentsModel.getBankstatementdocname() != null
							&& !startupPriorityDocumentsModel.getBankstatementdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getBankstatementdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}

				if (fddConfigModel.getAttribute().equalsIgnoreCase("bankstatementexcelname")) {
					if (startupPriorityDocumentsModel.getBankstatementexcelname() != null
							&& !startupPriorityDocumentsModel.getBankstatementexcelname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getBankstatementexcelname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}

				if (fddConfigModel.getAttribute().equalsIgnoreCase("statutorycompliancename")) {
					if (startupPriorityDocumentsModel.getStatutorycompliancedocname() != null
							&& !startupPriorityDocumentsModel.getStatutorycompliancedocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getStatutorycompliancedocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					} else {
						clarificationDetailsDTO.setFileUrl(
								"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/SCST_Annexure_4.xlsx");
					}
				}

				if (fddConfigModel.getAttribute().equalsIgnoreCase("businesscertificatedocname")) {
					if (startupPriorityDocumentsModel.getBusinesscertificatedocname() != null
							&& !startupPriorityDocumentsModel.getBusinesscertificatedocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								startupPriorityDocumentsModel.getBusinesscertificatedocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					} else {
						clarificationDetailsDTO.setFileUrl(
								"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/SCST_Annexure_1_2_3.xlsx");
					}
				}

				StartupApplicationModel startupApplicationModel = startupApplicationRepository
						.findByIdAndActive(startupApplicationId, true);

				if (startupApplicationModel != null) {

					if (fddConfigModel.getAttribute().equalsIgnoreCase("moadocname")) {
						if (startupApplicationModel.getMoadocname() != null
								&& !startupApplicationModel.getMoadocname().isEmpty()) {
							String preSignedFileUrl = awsUtil.getpreSignedFile(5,
									startupApplicationModel.getMoadocname());
							if (!preSignedFileUrl.isEmpty()) {
								clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
							}
						}
					}

					StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
							.findByStartupidAndActive(startupApplicationModel.getId(), true);
					if (startupDocumentsModel != null) {
						if (fddConfigModel.getAttribute().equalsIgnoreCase("aoadoc")) {
							if (startupDocumentsModel.getAoadoc() != null
									&& !startupDocumentsModel.getAoadoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getAoadoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}
						if (fddConfigModel.getAttribute().equalsIgnoreCase("startupindiadoc")) {
							if (startupDocumentsModel.getStartupindiadoc() != null
									&& !startupDocumentsModel.getStartupindiadoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getStartupindiadoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}
					}

				}

			}

			clarificationDetailsDTOList.add(clarificationDetailsDTO);
		}
		clarificationDTO.setPriorityDocuments(clarificationDetailsDTOList);
		return clarificationDTO;
	}

	private ClarificationDTO fddsection1(List<FddConfigModel> fddConfigModelList, long startupApplicationId,
			long startupid) {

		ClarificationDTO clarificationDTO = new ClarificationDTO();
		List<ClarificationDetailsDTO> clarificationDetailsDTOList = new ArrayList<>();
		for (FddConfigModel fddConfigModel : fddConfigModelList) {
			ClarificationDetailsDTO clarificationDetailsDTO = new ClarificationDetailsDTO();
			clarificationDetailsDTO.setId(fddConfigModel.getId());
			clarificationDetailsDTO.setAttribute(fddConfigModel.getDisplayname());

			StartupFddModel startupFddModel = startupFddRepository
					.findByFddconfigidAndStartupidAndActive(fddConfigModel.getId(), startupid, true);
			if (startupFddModel != null) {
				clarificationDetailsDTO.setStatus(startupFddModel.getStatus());

				String clarification = "";
				if (startupFddModel.getClarification() != null && startupFddModel.getClarification().contains("#")) {
					String[] splitComments = startupFddModel.getClarification().split("#");
					clarification = splitComments[0];
					clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
					clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
				} else {
					clarification = startupFddModel.getClarification();
				}
				clarificationDetailsDTO.setClarification(clarification);
				clarificationDetailsDTO.setResponse(startupFddModel.getResponse());

				if (startupFddModel.getDocumentName() != null && !startupFddModel.getDocumentName().isEmpty()) {
					String preSignedFileUrl = awsUtil.getpreSignedFile(5, startupFddModel.getDocumentName());
					if (!preSignedFileUrl.isEmpty()) {
						clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
					}
				}
			}

			StartupFddDetailsModel fddModel = fddRepository.findByStartupapplicationidAndActive(startupApplicationId,
					true);
			if (fddModel != null) {

				if (fddConfigModel.getAttribute().equalsIgnoreCase("alternatesoftwaredocname")) {
					if (fddModel.getAlternatesoftwaredocname() != null
							&& !fddModel.getAlternatesoftwaredocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getAlternatesoftwaredocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("tieupdocname")) {
					if (fddModel.getTieupdocname() != null && !fddModel.getTieupdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getTieupdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("customerprofitdocname")) {
					if (fddModel.getCustomerprofitdocname() != null && !fddModel.getCustomerprofitdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getCustomerprofitdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("resigneddirectorsdocname")) {
					if (fddModel.getResigneddirectorsdocname() != null
							&& !fddModel.getResigneddirectorsdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getResigneddirectorsdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("businessplandocname")) {
					if (fddModel.getBusinessplandocname() != null && !fddModel.getBusinessplandocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getBusinessplandocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("cashflowstatementdocname")) {
					if (fddModel.getCashflowstatementdocname() != null
							&& !fddModel.getCashflowstatementdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getCashflowstatementdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("existingfddreportdocname")) {
					if (fddModel.getExistingfddreportdocname() != null
							&& !fddModel.getExistingfddreportdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getExistingfddreportdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("shadocname")) {
					if (fddModel.getShadocname() != null && !fddModel.getShadocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getShadocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("valuationcertificatedocname")) {
					if (fddModel.getValuationcertificatedocname() != null
							&& !fddModel.getValuationcertificatedocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getValuationcertificatedocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("physicalverificationdocname")) {
					if (fddModel.getPhysicalverificationdocname() != null
							&& !fddModel.getPhysicalverificationdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getPhysicalverificationdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}

				if (fddConfigModel.getAttribute().equalsIgnoreCase("prioroperations")) {
					if (fddModel.getPrioroperations() != null && fddModel.getPrioroperations() == true) {
						clarificationDetailsDTO.setValue("Yes");
					}
				}

				if (fddConfigModel.getAttribute().equalsIgnoreCase("priorentity")) {
					if (fddModel.getPriorentity() != null && fddModel.getPriorentity() == true) {
						clarificationDetailsDTO.setValue("Yes");
					}
				}

				if (fddConfigModel.getAttribute().equalsIgnoreCase("othernecessarydocname")) {
					if (fddModel.getOthernecessarydoc() != null && !fddModel.getOthernecessarydoc().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getOthernecessarydoc());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
			}
			clarificationDetailsDTOList.add(clarificationDetailsDTO);
		}
		clarificationDTO.setFddSection1(clarificationDetailsDTOList);
		return clarificationDTO;
	}

	private ClarificationDTO fddsection2(List<FddConfigModel> fddConfigModelList, long startupApplicationId,
			long startupid) {

		ClarificationDTO clarificationDTO = new ClarificationDTO();
		List<ClarificationDetailsDTO> clarificationDetailsDTOList = new ArrayList<>();
		for (FddConfigModel fddConfigModel : fddConfigModelList) {
			ClarificationDetailsDTO clarificationDetailsDTO = new ClarificationDetailsDTO();
			clarificationDetailsDTO.setId(fddConfigModel.getId());
			clarificationDetailsDTO.setAttribute(fddConfigModel.getDisplayname());

			StartupFddModel startupFddModel = startupFddRepository
					.findByFddconfigidAndStartupidAndActive(fddConfigModel.getId(), startupid, true);
			if (startupFddModel != null) {
				clarificationDetailsDTO.setStatus(startupFddModel.getStatus());

				String clarification = "";
				if (startupFddModel.getClarification() != null && startupFddModel.getClarification().contains("#")) {
					String[] splitComments = startupFddModel.getClarification().split("#");
					clarification = splitComments[0];
					clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
					clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
				} else {
					clarification = startupFddModel.getClarification();
				}
				clarificationDetailsDTO.setClarification(clarification);
				clarificationDetailsDTO.setResponse(startupFddModel.getResponse());

				if (startupFddModel.getDocumentName() != null && !startupFddModel.getDocumentName().isEmpty()) {
					String preSignedFileUrl = awsUtil.getpreSignedFile(5, startupFddModel.getDocumentName());
					if (!preSignedFileUrl.isEmpty()) {
						clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
					}
				}
			}

			StartupFddDetailsModel fddModel = fddRepository.findByStartupapplicationidAndActive(startupApplicationId,
					true);
			if (fddModel != null) {

				if (fddConfigModel.getAttribute().equalsIgnoreCase("patents")) {

					List<StartupPatentsModel> startupPatentsModelList = startupPatentsRepository
							.findByStartupapplicationidAndActive(startupApplicationId, true);
					if (startupPatentsModelList != null && startupPatentsModelList.size() > 0) {

						List<StartupPatentsDTO> startupPatentsDTOList = startupPatentsModelList.stream().map(model -> {
							StartupPatentsDTO startupPatentsDTO = StartupPatentsDTO.builder().id(model.getId())
									.name(model.getName()).number(model.getNumber()).stage(model.getStage()).build();
							if (model.getDocname() != null && !model.getDocname().isEmpty()) {
								String fileName = model.getDocname();
								String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
								if (!preSignedFileUrl.isEmpty()) {
									startupPatentsDTO.setDocname(preSignedFileUrl);
									startupPatentsDTO.setDoc("something".getBytes());
								}
							}
							return startupPatentsDTO;
						}).collect(Collectors.toList());
						clarificationDetailsDTO.setPatents(startupPatentsDTOList);
					}

				}

				if (fddConfigModel.getAttribute().equalsIgnoreCase("bankfacilitydocname")) {
					if (fddModel.getBankfacilitydocname() != null && !fddModel.getBankfacilitydocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getBankfacilitydocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("rentalagreementdocname")) {
					if (fddModel.getRentalagreementdocname() != null
							&& !fddModel.getRentalagreementdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getRentalagreementdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("advancepolicydocname")) {
					if (fddModel.getAdvancepolicydocname() != null && !fddModel.getAdvancepolicydocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getAdvancepolicydocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("esopdocname")) {
					if (fddModel.getEsopdocname() != null && !fddModel.getEsopdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getEsopdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("liabilityclaimdocname")) {
					if (fddModel.getLiabilityclaimdocname() != null && !fddModel.getLiabilityclaimdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getLiabilityclaimdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("loandeclarationdocname")) {
					if (fddModel.getLoandeclarationdocname() != null
							&& !fddModel.getLoandeclarationdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getLoandeclarationdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}

				if (fddConfigModel.getAttribute().equalsIgnoreCase("companyloandoc")) {
					StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
							.findByStartupidAndActive(startupApplicationId, true);
					if (startupDocumentsModel != null && startupDocumentsModel.getCompanyloandoc() != null
							&& !startupDocumentsModel.getCompanyloandoc().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
								startupDocumentsModel.getCompanyloandoc());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}

				if (fddConfigModel.getAttribute().equalsIgnoreCase("ongoinglitigationdocname")) {
					if (fddModel.getOngoinglitigationdocname() != null
							&& !fddModel.getOngoinglitigationdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getOngoinglitigationdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("pricingpolicydocname")) {
					if (fddModel.getPricingpolicydocname() != null && !fddModel.getPricingpolicydocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getPricingpolicydocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("keycustomerdocname")) {
					if (fddModel.getKeycustomerdocname() != null && !fddModel.getKeycustomerdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getKeycustomerdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("internalcontrolsysdocname")) {
					if (fddModel.getInternalcontrolsysdocname() != null
							&& !fddModel.getInternalcontrolsysdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getInternalcontrolsysdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("noticesdocname")) {
					if (fddModel.getNoticesdocname() != null && !fddModel.getNoticesdocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getNoticesdocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}
				if (fddConfigModel.getAttribute().equalsIgnoreCase("majordisputedocname")) {
					if (fddModel.getMajordisputedocname() != null && !fddModel.getMajordisputedocname().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
								fddModel.getMajordisputedocname());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}

			}
			clarificationDetailsDTOList.add(clarificationDetailsDTO);
		}
		clarificationDTO.setFddSection2(clarificationDetailsDTOList);
		return clarificationDTO;
	}

	private ClarificationDTO prior1(List<FddConfigModel> fddConfigModelList, long startupApplicationId,
			long startupid) {

		ClarificationDTO clarificationDTO = new ClarificationDTO();
		List<ClarificationDetailsDTO> clarificationDetailsDTOList = new ArrayList<>();

		UserModel userModel = userRepository.findByIdAndActive(startupid, true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(startupid,
				true);
		if (startupApplicationModel != null) {
			StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
					.findByStartupidAndActive(startupApplicationModel.getId(), true);
			for (FddConfigModel fddConfigModel : fddConfigModelList) {
				ClarificationDetailsDTO clarificationDetailsDTO = new ClarificationDetailsDTO();
				clarificationDetailsDTO.setId(fddConfigModel.getId());
				clarificationDetailsDTO.setAttribute(fddConfigModel.getDisplayname());

				StartupFddModel startupFddModel = startupFddRepository
						.findByFddconfigidAndStartupidAndActive(fddConfigModel.getId(), startupid, true);
				if (startupFddModel != null) {
					clarificationDetailsDTO.setStatus(startupFddModel.getStatus());

					String clarification = "";
					if (startupFddModel.getClarification() != null
							&& startupFddModel.getClarification().contains("#")) {
						String[] splitComments = startupFddModel.getClarification().split("#");
						clarification = splitComments[0];
						clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
						clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
					} else {
						clarification = startupFddModel.getClarification();
					}
					clarificationDetailsDTO.setClarification(clarification);
					clarificationDetailsDTO.setResponse(startupFddModel.getResponse());

					if (startupFddModel.getDocumentName() != null && !startupFddModel.getDocumentName().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFile(5, startupFddModel.getDocumentName());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}

				StartupFddDetailsModel fddModel = fddRepository
						.findByStartupapplicationidAndActive(startupApplicationId, true);
				if (fddModel != null) {

					if (fddConfigModel.getAttribute().equalsIgnoreCase("partnershipdeedname")) {
						if (startupApplicationModel.getPartnershipdeedname() != null
								&& !startupApplicationModel.getPartnershipdeedname().isEmpty()) {

							String fileName = startupApplicationModel.getPartnershipdeedname();

							String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
							if (!preSignedFileUrl.isEmpty()) {
								clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
							}
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("pitchdeckname")) {
						if (startupApplicationModel.getPitchdeckname() != null
								&& !startupApplicationModel.getPitchdeckname().isEmpty()) {

							String fileName = startupApplicationModel.getPitchdeckname();

							String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
							if (!preSignedFileUrl.isEmpty()) {
								clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
							}
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("applicantname")) {
						if (userModel.getName() != null && !userModel.getName().isEmpty()) {

							clarificationDetailsDTO.setValue(userModel.getName());
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("companyname")) {
						if (userModel.getName() != null && !userModel.getName().isEmpty()) {

							clarificationDetailsDTO.setValue(userModel.getName());
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("entitytype")) {
						if (startupApplicationModel.getEntitytype() != null
								&& !startupApplicationModel.getEntitytype().isEmpty()) {

							clarificationDetailsDTO.setValue(startupApplicationModel.getEntitytype());
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("emailid")) {
						if (userModel.getEmail() != null && !userModel.getEmail().isEmpty()) {

							clarificationDetailsDTO.setValue(userModel.getEmail());
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("phone")) {
						if (userModel.getPhone() != null && !userModel.getPhone().isEmpty()) {

							clarificationDetailsDTO.setValue(userModel.getPhone());
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("phone")) {
						if (userModel.getPhone() != null && !userModel.getPhone().isEmpty()) {

							clarificationDetailsDTO.setValue(userModel.getPhone());
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("currentgrowthstage")) {
						if (startupApplicationModel.getCurrentgrowthstage() != null
								&& !startupApplicationModel.getCurrentgrowthstage().isEmpty()) {

							clarificationDetailsDTO.setValue(startupApplicationModel.getCurrentgrowthstage());
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("productorserviceunique")) {
						if (startupApplicationModel.getProductorserviceunique() != null
								&& !startupApplicationModel.getProductorserviceunique().isEmpty()) {

							clarificationDetailsDTO.setValue(startupApplicationModel.getProductorserviceunique());
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("currentlyincubated")) {
						if (startupApplicationModel.getCurrentlyincubated() != null
								&& startupApplicationModel.getCurrentlyincubated() == true) {

							clarificationDetailsDTO.setValue("yes");
						} else {
							clarificationDetailsDTO.setValue("No");
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("incubationcentername")) {
						if (startupApplicationModel.getIncubationcentername() != null
								&& !startupApplicationModel.getIncubationcentername().isEmpty()) {

							clarificationDetailsDTO.setValue(startupApplicationModel.getIncubationcentername());
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("businessmodel")) {
						if (startupApplicationModel.getBusinessmodel() != null
								&& !startupApplicationModel.getBusinessmodel().isEmpty()) {

							clarificationDetailsDTO.setValue(startupApplicationModel.getBusinessmodel());
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("udayamcertificatename")) {
						if (startupApplicationModel.getUdayamcertificatename() != null
								&& !startupApplicationModel.getUdayamcertificatename().isEmpty()) {
							String preSignedFileUrl = awsUtil.getpreSignedFile(5,
									startupApplicationModel.getUdayamcertificatename());
							if (!preSignedFileUrl.isEmpty()) {
								clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
							}
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("incorpcertificatename")) {
						if (startupApplicationModel.getIncorpcertificatename() != null
								&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {
							String preSignedFileUrl = awsUtil.getpreSignedFile(5,
									startupApplicationModel.getIncorpcertificatename());
							if (!preSignedFileUrl.isEmpty()) {
								clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
							}
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("moadocname")) {
						if (startupApplicationModel.getMoadocname() != null
								&& !startupApplicationModel.getMoadocname().isEmpty()) {
							String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile",
									startupApplicationModel.getMoadocname());

							if (!preSignedFileUrl.isEmpty()) {
								clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
							}
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("mainAddress")) {
						String address = startupApplicationModel.getAddress() + "," + startupApplicationModel.getCity()
								+ "," + startupApplicationModel.getPincode() + "," + startupApplicationModel.getState();
						clarificationDetailsDTO.setValue(address);
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("incorporatedate")) {
						clarificationDetailsDTO.setValue(startupApplicationModel.getIncorporateddate());
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("moadocname")) {
						if (startupApplicationModel.getMoadocname() != null
								&& !startupApplicationModel.getMoadocname().isEmpty()) {
							String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile",
									startupApplicationModel.getMoadocname());
							if (!preSignedFileUrl.isEmpty()) {
								clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
							}
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("fundrequest")) {
						if (startupApplicationModel.getFundingrequest() != null
								&& !startupApplicationModel.getFundingrequest().isEmpty()) {

							clarificationDetailsDTO.setValue(startupApplicationModel.getFundingrequest());
						}
					}

					if (startupDocumentsModel != null) {

						if (fddConfigModel.getAttribute().equalsIgnoreCase("startupindiadoc")) {
							if (startupDocumentsModel.getStartupindiadoc() != null
									&& !startupDocumentsModel.getStartupindiadoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getStartupindiadoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("aoadoc")) {
							if (startupDocumentsModel.getAoadoc() != null
									&& !startupDocumentsModel.getAoadoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getAoadoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("llpincorporationdoc")) {
							if (startupDocumentsModel.getLlpincorporationdoc() != null
									&& !startupDocumentsModel.getLlpincorporationdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getLlpincorporationdoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}

							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("aoadoc")) {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getAoadoc() != null
										&& !startupDocumentsModel.getAoadoc().isEmpty()) {
									String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
											startupDocumentsModel.getAoadoc());
									if (!preSignedFileUrl.isEmpty()) {
										clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
									}
								}
							}
						}
					}
				}
				clarificationDetailsDTOList.add(clarificationDetailsDTO);
			}
		}
		clarificationDTO.setPrior1(clarificationDetailsDTOList);
		return clarificationDTO;
	}

	private ClarificationDTO prior2(List<FddConfigModel> fddConfigModelList, long startupApplicationId,
			long startupid) {

		ClarificationDTO clarificationDTO = new ClarificationDTO();
		List<ClarificationDetailsDTO> clarificationDetailsDTOList = new ArrayList<>();
		StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(startupid,
				true);
		if (startupApplicationModel != null) {
			StartupMarketCompetitorsModel startupMarketCompetitors = startupMarketCompetitorsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			for (FddConfigModel fddConfigModel : fddConfigModelList) {
				ClarificationDetailsDTO clarificationDetailsDTO = new ClarificationDetailsDTO();
				clarificationDetailsDTO.setId(fddConfigModel.getId());
				clarificationDetailsDTO.setAttribute(fddConfigModel.getDisplayname());

				StartupFddModel startupFddModel = startupFddRepository
						.findByFddconfigidAndStartupidAndActive(fddConfigModel.getId(), startupid, true);
				if (startupFddModel != null) {
					clarificationDetailsDTO.setStatus(startupFddModel.getStatus());

					String clarification = "";
					if (startupFddModel.getClarification() != null
							&& startupFddModel.getClarification().contains("#")) {
						String[] splitComments = startupFddModel.getClarification().split("#");
						clarification = splitComments[0];
						clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
						clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
					} else {
						clarification = startupFddModel.getClarification();
					}
					clarificationDetailsDTO.setClarification(clarification);
					clarificationDetailsDTO.setResponse(startupFddModel.getResponse());

					if (startupFddModel.getDocumentName() != null && !startupFddModel.getDocumentName().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFile(5, startupFddModel.getDocumentName());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}

				StartupFddDetailsModel fddModel = fddRepository
						.findByStartupapplicationidAndActive(startupApplicationId, true);
				if (fddModel != null) {

					if (fddConfigModel.getAttribute().equalsIgnoreCase("briefproblemstatement")) {
						clarificationDetailsDTO.setValue(startupApplicationModel.getBriefproblemstatement());
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("problemidentified")) {
						clarificationDetailsDTO.setValue(startupApplicationModel.getProblemidentified());
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("problemaffectcustomers")) {
						clarificationDetailsDTO.setValue(startupApplicationModel.getProblemaffectcustomers());
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("briefproposedsolution")) {
						clarificationDetailsDTO.setValue(startupApplicationModel.getBriefproposedsolution());
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("solutionaddressproblem")) {
						clarificationDetailsDTO.setValue(startupApplicationModel.getSolutionaddressproblem());
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("overviewofproduct")) {
						clarificationDetailsDTO.setValue(startupApplicationModel.getOverviewofproduct());
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("productoverviewdoc")) {
						if (startupApplicationModel.getProductoverview() != null
								&& !startupApplicationModel.getProductoverview().isEmpty()) {
							String preSignedFileUrl = awsUtil.getpreSignedFile(5,
									startupApplicationModel.getProductoverview());
							if (!preSignedFileUrl.isEmpty()) {
								clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
							}
						}
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("solutionprocessdiagname")) {
						if (startupApplicationModel.getSolutionprocessdiag() != null
								&& !startupApplicationModel.getSolutionprocessdiag().isEmpty()) {
							String preSignedFileUrl = awsUtil.getpreSignedFile(5,
									startupApplicationModel.getSolutionprocessdiag());
							if (!preSignedFileUrl.isEmpty()) {
								clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
							}
						}
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("productorservicetested")) {
						if (startupApplicationModel.getProductorservicetested() != null
								&& startupApplicationModel.getProductorservicetested() == true) {
							clarificationDetailsDTO
									.setValue("Yes," + startupApplicationModel.getProductorservicetesteddesc());
						} else {
							clarificationDetailsDTO.setValue("Not Tested");
						}
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("patented")) {
						if (startupApplicationModel.getPatented() == true) {
							List<StartupPatentsModel> startupPatentsModelList = startupPatentsRepository
									.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
							if (startupPatentsModelList != null && startupPatentsModelList.size() > 0) {

								List<StartupPatentsDTO> startupPatentsDTOList = startupPatentsModelList.stream()
										.map(model -> {
											StartupPatentsDTO startupPatentsDTO = StartupPatentsDTO.builder()
													.id(model.getId()).name(model.getName()).number(model.getNumber())
													.stage(model.getStage()).build();

											if (model.getDocname() != null && !model.getDocname().isEmpty()) {

												String fileName = model.getDocname();

												String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
												if (!preSignedFileUrl.isEmpty()) {
													startupPatentsDTO.setDocname(preSignedFileUrl);
													startupPatentsDTO.setDoc("something".getBytes());
												}
											}
											return startupPatentsDTO;
										}).collect(Collectors.toList());

								clarificationDetailsDTO.setPatents(startupPatentsDTOList);
							} else {
								clarificationDetailsDTO.setValue("No");
							}
						} else {
							clarificationDetailsDTO.setValue("No");
						}
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("incubationagreement")) {
						if (startupApplicationModel.getCurrentlyincubated() != null
								&& startupApplicationModel.getCurrentlyincubated() == true) {
							if (startupApplicationModel.getIncubationagreement() != null
									&& !startupApplicationModel.getIncubationagreement().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile",
										startupApplicationModel.getIncubationagreement());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}
					}

					if (startupMarketCompetitors != null) {
						if (fddConfigModel.getAttribute().equalsIgnoreCase("targetcustomers")) {
							if (startupMarketCompetitors != null) {
								clarificationDetailsDTO.setValue(startupMarketCompetitors.getTargetcustomers());
							}
						}
						if (fddConfigModel.getAttribute().equalsIgnoreCase("marketsize")) {
							if (startupMarketCompetitors != null) {
								clarificationDetailsDTO.setValue(startupMarketCompetitors.getMarketsize());
							}
						}
						if (fddConfigModel.getAttribute().equalsIgnoreCase("marketsizesource")) {
							if (startupMarketCompetitors != null) {
								clarificationDetailsDTO.setValue(startupMarketCompetitors.getMarketsizesource());
							}
						}
						if (fddConfigModel.getAttribute().equalsIgnoreCase("acquirecustomers")) {
							if (startupMarketCompetitors != null) {
								clarificationDetailsDTO.setValue(startupMarketCompetitors.getAcquirecustomers());
							}
						}
						if (fddConfigModel.getAttribute().equalsIgnoreCase("betterthancompetitiors")) {
							if (startupMarketCompetitors != null) {
								clarificationDetailsDTO.setValue(startupMarketCompetitors.getBetterthancompetitiors());
							}
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("competitors")) {
						List<StartupCompetitorsModel> startupCompetitorsModelList = startupCompetitorsRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
						if (startupCompetitorsModelList != null && startupCompetitorsModelList.size() > 0) {
							List<StartupCompetitorsDTO> startupCompetitorsDTOList = startupCompetitorsModelList.stream()
									.map(model -> {
										StartupCompetitorsDTO startupCompetitorsDTO = StartupCompetitorsDTO.builder()
												.id(model.getId()).name(model.getName()).advantage(model.getAdvantage())
												.build();
										return startupCompetitorsDTO;
									}).collect(Collectors.toList());
							clarificationDetailsDTO.setCompetitors(startupCompetitorsDTOList);
						} else {
							clarificationDetailsDTO.setValue("Not Provided");
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("awardsorprojects")) {
						List<AwardsModel> awardsModelList = awardsRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
						if (awardsModelList != null && awardsModelList.size() > 0) {
							List<String> awards = awardsModelList.stream().map(model -> {
								String award = model.getAward();
								return award;
							}).collect(Collectors.toList());
							clarificationDetailsDTO.setAwards(awards);
						} else {
							clarificationDetailsDTO.setValue("Not Provided");
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("educationandexperience")) {

						List<StartupFoundersModel> startupFoundersModelList = startupFoundersRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
						if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
							List<FoundersDTO> foundersDTOList = new ArrayList<>();
							for (StartupFoundersModel startupFoundersModel : startupFoundersModelList) {
								FoundersDTO foundersDTO = new FoundersDTO();

								foundersDTO.setName(startupFoundersModel.getName());
								foundersDTO.setEducation(startupFoundersModel.getEducation());
								foundersDTO.setExperience(startupFoundersModel.getExperience());
								foundersDTO.setCompaniesOwned(startupFoundersModel.getCompaniesowned());
								foundersDTOList.add(foundersDTO);
							}
							clarificationDetailsDTO.setFounders(foundersDTOList);
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("employees")) {

						if (startupApplicationModel.getCurrentemployeepresent() != null
								&& startupApplicationModel.getCurrentemployeepresent() == true) {
							clarificationDetailsDTO.setAttribute("Current Employees");
							List<StartupTeamDetailsModel> startupTeamDetailsModelList = startupTeamDetailsRepository
									.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
							if (startupTeamDetailsModelList != null && startupTeamDetailsModelList.size() > 0) {
								List<StartupTeamDetailsDTO> startupTeamDetailsDTOList = startupTeamDetailsModelList
										.stream().map(startupTeamDetailsModel -> {
											StartupTeamDetailsDTO startupTeamDetailsDTO = StartupTeamDetailsDTO
													.builder().id(startupTeamDetailsModel.getId())
													.name(startupTeamDetailsModel.getName())
													.role(startupTeamDetailsModel.getRole())
													.responsibility(startupTeamDetailsModel.getResponsibility())
													.education(startupTeamDetailsModel.getEducation())
													.professionalExperience(
															startupTeamDetailsModel.getProfessionalexperience())
													.relevantExperience(startupTeamDetailsModel.getRelevantexperience())
													.build();
											return startupTeamDetailsDTO;
										}).collect(Collectors.toList());
								clarificationDetailsDTO.setEmployee(startupTeamDetailsDTOList);
							}
						} else {
							clarificationDetailsDTO.setValue(startupApplicationModel.getEmployeeroles());
						}
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("deliveryoronetimesalespart")) {
						if (startupApplicationModel.isDeliveryoronetimesalespart()) {
							clarificationDetailsDTO.setValue("Yes");
						} else {
							clarificationDetailsDTO.setValue("No");
						}
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("manufacturecomponents")) {
						if (startupApplicationModel.isManufacturecomponents()) {
							clarificationDetailsDTO.setValue("Yes");
						} else {
							clarificationDetailsDTO.setValue("No");
						}
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("unitcosts")) {
						clarificationDetailsDTO.setValue(startupApplicationModel.getUnitcosts());
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("solutionoverview")) {
						clarificationDetailsDTO.setValue(startupApplicationModel.getSolutionoverview());
					}
				}
				clarificationDetailsDTOList.add(clarificationDetailsDTO);
			}
		}
		clarificationDTO.setPrior2(clarificationDetailsDTOList);
		return clarificationDTO;
	}

	private ClarificationDTO prior3(List<FddConfigModel> fddConfigModelList, long startupApplicationId,
			long startupid) {

		ClarificationDTO clarificationDTO = new ClarificationDTO();
		List<ClarificationDetailsDTO> clarificationDetailsDTOList = new ArrayList<>();

		StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(startupid,
				true);
		if (startupApplicationModel != null) {
			StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
					.findByStartupidAndActive(startupApplicationModel.getId(), true);
			for (FddConfigModel fddConfigModel : fddConfigModelList) {
				ClarificationDetailsDTO clarificationDetailsDTO = new ClarificationDetailsDTO();
				clarificationDetailsDTO.setId(fddConfigModel.getId());
				clarificationDetailsDTO.setAttribute(fddConfigModel.getDisplayname());

				StartupFddModel startupFddModel = startupFddRepository
						.findByFddconfigidAndStartupidAndActive(fddConfigModel.getId(), startupid, true);
				if (startupFddModel != null) {
					clarificationDetailsDTO.setStatus(startupFddModel.getStatus());

					String clarification = "";
					if (startupFddModel.getClarification() != null
							&& startupFddModel.getClarification().contains("#")) {
						String[] splitComments = startupFddModel.getClarification().split("#");
						clarification = splitComments[0];
						clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
						clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
					} else {
						clarification = startupFddModel.getClarification();
					}
					clarificationDetailsDTO.setClarification(clarification);
					clarificationDetailsDTO.setResponse(startupFddModel.getResponse());

					if (startupFddModel.getDocumentName() != null && !startupFddModel.getDocumentName().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFile(5, startupFddModel.getDocumentName());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}

				StartupFddDetailsModel fddModel = fddRepository
						.findByStartupapplicationidAndActive(startupApplicationId, true);
				if (fddModel != null) {

					if (fddConfigModel.getAttribute().equalsIgnoreCase("customercontactdetails")) {

						if (startupApplicationModel.getExistingcustomerpresent() != null
								&& startupApplicationModel.getExistingcustomerpresent() == true) {
							List<StartupBusinessCustomerModel> startupBusinessCustomerModelList = startupBusinessCustomerRepository
									.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
							if (startupBusinessCustomerModelList != null
									&& startupBusinessCustomerModelList.size() > 0) {
								List<StartupBusinessCustomerDTO> startupBusinessCustomerDTOList = startupBusinessCustomerModelList
										.stream().map(startupBusinessModel -> {
											StartupBusinessCustomerDTO startupBusinessCustomerDTO = StartupBusinessCustomerDTO
													.builder().id(startupBusinessModel.getId())
													.name(startupBusinessModel.getName())
													.email(startupBusinessModel.getEmail())
													.phone(startupBusinessModel.getPhone())
													.canContact(startupBusinessModel.getCancontact())
													.location(startupBusinessModel.getLocation()).build();
											return startupBusinessCustomerDTO;
										}).collect(Collectors.toList());
								clarificationDetailsDTO.setCustomers(startupBusinessCustomerDTOList);
							} else {
								clarificationDetailsDTO.setValue("No");
							}
						} else {
							clarificationDetailsDTO.setValue("No");
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("startupTeams")) {
						List<StartupOrganizationChartModel> startupOrganizationChartList = startupOrganizationChartRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

						if (startupOrganizationChartList != null && startupOrganizationChartList.size() > 0) {

							List<StartupOrganizationChartDTO> startupOrganizationChartDTOList = startupOrganizationChartList
									.stream()
									.map(model -> StartupOrganizationChartDTO.builder().id(model.getId())
											.coveredUnderPF(model.isCoveredunderpf() ? model.isCoveredunderpf() : false)
											.type(model.getType() != null ? model.getType() : "Not Provided")
											.totalEmployees(
													model.getTotalemployees() > 0 ? model.getTotalemployees() : 0)
											.build())
									.collect(Collectors.toList());

							clarificationDetailsDTO.setStartupTeams(startupOrganizationChartDTOList);
						}
					}

					if (startupDocumentsModel != null) {
						if (fddConfigModel.getAttribute().equalsIgnoreCase("bankstacomfinyearsdoc")) {
							if (startupDocumentsModel.getBankstacomfinyearsdoc() != null
									&& !startupDocumentsModel.getBankstacomfinyearsdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getBankstacomfinyearsdoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("bankstacomfinyearsexcel")) {
							if (startupDocumentsModel.getBankstacomfinyearsexcel() != null
									&& !startupDocumentsModel.getBankstacomfinyearsexcel().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getBankstacomfinyearsexcel());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("businessplandoc")) {
							if (startupDocumentsModel.getBusinessplandoc() != null
									&& !startupDocumentsModel.getBusinessplandoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getBusinessplandoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("disofrelayparty")) {
							clarificationDetailsDTO.setValue(startupDocumentsModel.getDisofrelaparty());
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("quotationdoc")) {
							if (startupDocumentsModel.getQuotationsdoc() != null
									&& !startupDocumentsModel.getQuotationsdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getQuotationsdoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("auditfinancialdoc")) {
							if (startupDocumentsModel.getAuditfinancialdoc() != null
									&& !startupDocumentsModel.getAuditfinancialdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getAuditfinancialdoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						AesUtil aesUtil = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);

						if (fddConfigModel.getAttribute().equalsIgnoreCase("itportalcreds")) {

							String Username = "Not Provided";
							String Password = "Not Provided";
							if (startupDocumentsModel.getInctaxlogin() != null
									&& !startupDocumentsModel.getInctaxlogin().isEmpty()) {
								Username = aesUtil.decrypt(startupDocumentsModel.getInctaxlogin());
							}

							if (startupDocumentsModel.getInctaxpassword() != null
									&& !startupDocumentsModel.getInctaxpassword().isEmpty()) {
								Password = aesUtil.decrypt(startupDocumentsModel.getInctaxpassword());
							}

							String itportalCreds = "Username: " + Username + " & Password: " + Password;
							clarificationDetailsDTO.setValue(itportalCreds);

						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("gstportalcreds")) {

							String Username = "Not Provided";
							String Password = "Not Provided";
							if (startupDocumentsModel.getGstlogin() != null
									&& !startupDocumentsModel.getGstlogin().isEmpty()) {
								Username = aesUtil.decrypt(startupDocumentsModel.getGstlogin());
							}

							if (startupDocumentsModel.getGstpassword() != null
									&& !startupDocumentsModel.getGstpassword().isEmpty()) {
								Password = aesUtil.decrypt(startupDocumentsModel.getGstpassword());
							}

							String itportalCreds = "Username: " + Username + " & Password: " + Password;
							clarificationDetailsDTO.setValue(itportalCreds);

						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("esichllansdoc")) {
							if (startupDocumentsModel.getEsichllansdoc() != null
									&& !startupDocumentsModel.getEsichllansdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getEsichllansdoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("pfchallansdoc")) {
							if (startupDocumentsModel.getPfchallansdoc() != null
									&& !startupDocumentsModel.getPfchallansdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getPfchallansdoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("detailsofshopdoc")) {
							if (startupDocumentsModel.getDetailsofshopdoc() != null
									&& !startupDocumentsModel.getDetailsofshopdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getDetailsofshopdoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("detailsofprofdoc")) {
							if (startupDocumentsModel.getDetailsofprofdoc() != null
									&& !startupDocumentsModel.getDetailsofprofdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getDetailsofprofdoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("companyloandoc")) {
							if (startupDocumentsModel.getCompanyloandoc() != null
									&& !startupDocumentsModel.getCompanyloandoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getCompanyloandoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("auditorconfirm")) {
							clarificationDetailsDTO.setValue(startupDocumentsModel.getAuditorconfirm());
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("auditorconfirmdoc")) {
							if (startupDocumentsModel.getAuditorconfirmdoc() != null
									&& !startupDocumentsModel.getAuditorconfirmdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getAuditorconfirmdoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("employeebreakup")) {
							if (startupDocumentsModel.getEmployeebreakup() != null
									&& !startupDocumentsModel.getEmployeebreakup().isEmpty()) {
								clarificationDetailsDTO.setValue(startupDocumentsModel.getEmployeebreakup());
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("employmentagreedoc")) {
							if (startupDocumentsModel.getEmploymentagreedoc() != null
									&& !startupDocumentsModel.getEmploymentagreedoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getEmploymentagreedoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								} else {
									clarificationDetailsDTO.setValue("Not Provided");
								}
							} else {
								clarificationDetailsDTO.setValue("Not Provided");
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("dinnos")) {
							if (startupDocumentsModel.getDinnos() != null
									&& !startupDocumentsModel.getDinnos().isEmpty()) {

								clarificationDetailsDTO.setValue(startupDocumentsModel.getDinnos());
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("dir3kycdoc")) {
							if (startupDocumentsModel.getDir3kycdoc() != null
									&& !startupDocumentsModel.getDir3kycdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getDir3kycdoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("inc20adoc")) {
							if (startupDocumentsModel.getInc20adoc() != null
									&& !startupDocumentsModel.getInc20adoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getInc20adoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("formaocdoc")) {
							if (startupDocumentsModel.getFormaocdoc() != null
									&& !startupDocumentsModel.getFormaocdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getFormaocdoc());

								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("formmgtdoc")) {
							if (startupDocumentsModel.getFormmgtdoc() != null
									&& !startupDocumentsModel.getFormmgtdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getFormmgtdoc());

								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("formdptdoc")) {
							if (startupDocumentsModel.getFormdptdoc() != null
									&& !startupDocumentsModel.getFormdptdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getFormdptdoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}
					}
				}
				clarificationDetailsDTOList.add(clarificationDetailsDTO);
			}
		}
		clarificationDTO.setPrior3(clarificationDetailsDTOList);
		return clarificationDTO;
	}

	private ClarificationDTO prior4(List<FddConfigModel> fddConfigModelList, long startupApplicationId,
			long startupid) {

		ClarificationDTO clarificationDTO = new ClarificationDTO();
		List<ClarificationDetailsDTO> clarificationDetailsDTOList = new ArrayList<>();
		StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(startupid,
				true);
		if (startupApplicationModel != null) {
			StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
					.findByStartupidAndActive(startupApplicationModel.getId(), true);
			List<IntellectualPropertyModel> intellectualPropertyList = intellectualPropertyRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			for (FddConfigModel fddConfigModel : fddConfigModelList) {
				ClarificationDetailsDTO clarificationDetailsDTO = new ClarificationDetailsDTO();
				clarificationDetailsDTO.setId(fddConfigModel.getId());
				clarificationDetailsDTO.setAttribute(fddConfigModel.getDisplayname());

				StartupFddModel startupFddModel = startupFddRepository
						.findByFddconfigidAndStartupidAndActive(fddConfigModel.getId(), startupid, true);
				if (startupFddModel != null) {
					clarificationDetailsDTO.setStatus(startupFddModel.getStatus());

					String clarification = "";
					if (startupFddModel.getClarification() != null
							&& startupFddModel.getClarification().contains("#")) {
						String[] splitComments = startupFddModel.getClarification().split("#");
						clarification = splitComments[0];
						clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
						clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
					} else {
						clarification = startupFddModel.getClarification();
					}
					clarificationDetailsDTO.setClarification(clarification);
					clarificationDetailsDTO.setResponse(startupFddModel.getResponse());

					if (startupFddModel.getDocumentName() != null && !startupFddModel.getDocumentName().isEmpty()) {
						String preSignedFileUrl = awsUtil.getpreSignedFile(5, startupFddModel.getDocumentName());
						if (!preSignedFileUrl.isEmpty()) {
							clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
						}
					}
				}

				StartupFddDetailsModel fddModel = fddRepository
						.findByStartupapplicationidAndActive(startupApplicationId, true);
				if (fddModel != null) {

					if (startupDocumentsModel != null) {
						if (fddConfigModel.getAttribute().equalsIgnoreCase("llpagreedoc")) {
							if (startupDocumentsModel.getLlpagreedoc() != null
									&& !startupDocumentsModel.getLlpagreedoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getLlpagreedoc());

								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("dpinofalldesigpartners")) {
							if (startupDocumentsModel.getDpinofalldesigpartners() != null
									&& !startupDocumentsModel.getDpinofalldesigpartners().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getDpinofalldesigpartners());

								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("fillipdoc")) {
							if (startupDocumentsModel.getFillipdoc() != null
									&& !startupDocumentsModel.getFillipdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getFillipdoc());

								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("runllpdoc")) {
							if (startupDocumentsModel.getRunllpdoc() != null
									&& !startupDocumentsModel.getRunllpdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getRunllpdoc());

								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("form3llpdoc")) {
							if (startupDocumentsModel.getForm3llpdoc() != null
									&& !startupDocumentsModel.getForm3llpdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getForm3llpdoc());

								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("form8sasdoc")) {
							if (startupDocumentsModel.getForm8sasdoc() != null
									&& !startupDocumentsModel.getForm8sasdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getForm8sasdoc());
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("form11llpdoc")) {
							if (startupDocumentsModel.getForm11llpdoc() != null
									&& !startupDocumentsModel.getForm11llpdoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getForm11llpdoc());

								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("employmentagreedoc")) {
							if (startupDocumentsModel.getEmploymentagreedoc() != null
									&& !startupDocumentsModel.getEmploymentagreedoc().isEmpty()) {
								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents",
										startupDocumentsModel.getEmploymentagreedoc());

								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}
					}

					StartupLddDetailsModel startupLddDetailsModel = startupLddDetailsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupLddDetailsModel != null) {
						if (fddConfigModel.getAttribute().equalsIgnoreCase("financialstatementdoc")) {
							if (startupLddDetailsModel.getFinancialstatementdoc() != null
									&& !startupLddDetailsModel.getFinancialstatementdoc().isEmpty()) {

								String fileName = startupLddDetailsModel.getFinancialstatementdoc();

								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("licensedsoftware")) {
							if (startupLddDetailsModel.getLicensedsoftware() != null) {
								clarificationDetailsDTO
										.setValue(startupLddDetailsModel.getLicensedsoftware() == true ? "Yes" : "No");
							} else {
								clarificationDetailsDTO.setValue("Not Provided");
							}
						}
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("bankfacilitydocname")) {
						if (fddModel.getBankfacilitydocname() != null && !fddModel.getBankfacilitydocname().isEmpty()) {
							String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
									fddModel.getBankfacilitydocname());
							if (!preSignedFileUrl.isEmpty()) {
								clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
							}
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("loandeclarationdocname")) {
						if (fddModel.getLoandeclarationdocname() != null
								&& !fddModel.getLoandeclarationdocname().isEmpty()) {
							String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments",
									fddModel.getLoandeclarationdocname());
							if (!preSignedFileUrl.isEmpty()) {
								clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
							}
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("branches")) {
						List<StartupBranchesModel> startupBranchesList = startupBranchesRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

						if (startupBranchesList != null && startupBranchesList.size() > 0) {
							List<StartupBranchesDTO> startupBranchesListDTOList = startupBranchesList.stream()
									.map(model -> StartupBranchesDTO.builder().id(model.getId())
											.address(model.getAddress()).district(model.getDistrict())
											.state(model.getState()).pincode(model.getPincode()).build())
									.collect(Collectors.toList());
							clarificationDetailsDTO.setBranches(startupBranchesListDTOList);
						}
					}
					if (startupLddDetailsModel != null) {

						if (fddConfigModel.getAttribute().equalsIgnoreCase("nonresidentshareholder")) {
							if (startupLddDetailsModel.getNonresidentshareholder() != null) {
								clarificationDetailsDTO.setValue(
										startupLddDetailsModel.getNonresidentshareholder() == true ? "Yes" : "No");
							} else {
								clarificationDetailsDTO.setValue("Not Provided");
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("femacompliances")) {
							if (startupLddDetailsModel.getFemacompliances() != null) {
								clarificationDetailsDTO
										.setValue(startupLddDetailsModel.getFemacompliances() == true ? "Yes" : "No");
							} else {
								clarificationDetailsDTO.setValue("Not Provided");
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("technologyusagefeesdoc")) {
							if (startupLddDetailsModel.getTechnologyusagefeesdoc() != null
									&& !startupLddDetailsModel.getTechnologyusagefeesdoc().isEmpty()) {

								String fileName = startupLddDetailsModel.getTechnologyusagefeesdoc();

								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("employeeStockOptionPlan")) {
							if (startupLddDetailsModel.getEmployeestockoptionplandoc() != null
									&& !startupLddDetailsModel.getEmployeestockoptionplandoc().isEmpty()) {

								String fileName = startupLddDetailsModel.getEmployeestockoptionplandoc();

								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}

						}

						if (fddConfigModel.getAttribute().equalsIgnoreCase("shareHolderAgreementdoc")) {
							if (startupLddDetailsModel.getShareholderagreementsdoc() != null
									&& !startupLddDetailsModel.getShareholderagreementsdoc().isEmpty()) {

								String fileName = startupLddDetailsModel.getShareholderagreementsdoc();

								String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
								if (!preSignedFileUrl.isEmpty()) {
									clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
								}
							}
						}
					}
					if (fddConfigModel.getAttribute().equalsIgnoreCase("immovableProperties")) {

						List<ImmovablePropertyModel> immovablePropertiesList = immovablePropertyRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

						if (intellectualPropertyList != null && intellectualPropertyList.size() > 0) {
							List<ImmovablePropertiesDTO> immovablePropertiesDTOList = immovablePropertiesList.stream()
									.map(model -> ImmovablePropertiesDTO.builder().id(model.getId())
											.address(model.getAddress()).lessor(model.getLessor())
											.lease(model.getLease()).leaseTerm(model.getLeaseterm()).build())
									.collect(Collectors.toList());

							clarificationDetailsDTO.setImmovableProperty(immovablePropertiesDTOList);
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("complaintsAndLigitation")) {
						List<ComplaintsAndLitigationModel> complaintsAndLitigationList = complaintsAndLitigationRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

						if (complaintsAndLitigationList != null && complaintsAndLitigationList.size() > 0) {
							List<ComplaintsAndLitigationDTO> complaintsAndLitigationDTOList = complaintsAndLitigationList
									.stream()
									.map(model -> ComplaintsAndLitigationDTO.builder().id(model.getId())
											.litigationNature(model.getLitigationnature()).party(model.getParty())
											.indicativeAmount(model.getIndicativeamount()).build())
									.collect(Collectors.toList());

							clarificationDetailsDTO.setComplaintsAndLitigation(complaintsAndLitigationDTOList);
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("startupLabourLaw")) {
						List<StartupLabourLawModel> startupLabourLawList = startupLabourLawRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

						if (startupLabourLawList != null && startupLabourLawList.size() > 0) {
							List<StartupLabourLawDTO> startupLabourLawDTOList = startupLabourLawList.stream()
									.map(model -> StartupLabourLawDTO.builder().id(model.getId()).act(model.getAct())
											.obtained(model.getObtained()).validity(model.getValidity())
											.status(model.getStatus()).build())
									.collect(Collectors.toList());

							clarificationDetailsDTO.setStartupLabourLaw(startupLabourLawDTOList);
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("insurancepolicydoc")) {
						if (startupLddDetailsModel != null && startupLddDetailsModel.getInsurancepolicydoc() != null
								&& !startupLddDetailsModel.getInsurancepolicydoc().isEmpty()) {

							String fileName = startupLddDetailsModel.getInsurancepolicydoc();

							String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
							if (!preSignedFileUrl.isEmpty()) {
								clarificationDetailsDTO.setFileUrl(preSignedFileUrl);
							}
						}
					}

					if (fddConfigModel.getAttribute().equalsIgnoreCase("materialAgreements")) {
						List<MaterialAgreementsModel> materialAgreementsList = materialAgreementsRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

						if (materialAgreementsList != null && materialAgreementsList.size() > 0) {
							List<MaterialAgreementsDTO> materialAgreementsDTOList = materialAgreementsList.stream()
									.map(model -> MaterialAgreementsDTO.builder().id(model.getId())
											.partyName(model.getPartyname()).contractType(model.getContracttype())
											.valuePerAnnum(model.getValueperannum())
											.validityPeriod(model.getValidityperiod()).build())
									.collect(Collectors.toList());

							clarificationDetailsDTO.setMaterialAgreements(materialAgreementsDTOList);
						}

					}

				}
				clarificationDetailsDTOList.add(clarificationDetailsDTO);
			}
		}
		clarificationDTO.setPrior4(clarificationDetailsDTOList);
		return clarificationDTO;
	}
}