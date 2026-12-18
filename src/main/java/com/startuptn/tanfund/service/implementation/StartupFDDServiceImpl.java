package com.startuptn.tanfund.service.implementation;

import java.io.ByteArrayInputStream;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.dto.ReportCommentDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupEvaluationStatusDTO;
import com.startuptn.tanfund.dto.StartupPatentsDTO;
import com.startuptn.tanfund.dto.StartupStatusDTO;
import com.startuptn.tanfund.dto.startup.fdd.FDDPriorityDocumentsDTO;
import com.startuptn.tanfund.dto.startup.fdd.StartupFddSection1DTO;
import com.startuptn.tanfund.dto.startup.fdd.StartupFddSection2DTO;
import com.startuptn.tanfund.entitymodel.AdditionalInfoHistoryModel;
import com.startuptn.tanfund.entitymodel.BddConfigModel;
import com.startuptn.tanfund.entitymodel.CPAdditionalInfoHistoryModel;
import com.startuptn.tanfund.entitymodel.DocumentsModel;
import com.startuptn.tanfund.entitymodel.FddConfigModel;
import com.startuptn.tanfund.entitymodel.LddConfigModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupBddModel;
import com.startuptn.tanfund.entitymodel.StartupDocumentsModel;
import com.startuptn.tanfund.entitymodel.StartupEvaluationStatusModel;
import com.startuptn.tanfund.entitymodel.StartupFddModel;
import com.startuptn.tanfund.entitymodel.StartupLddModel;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;
import com.startuptn.tanfund.entitymodel.StartupPatentsModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.fdd.StartupFddDetailsModel;
import com.startuptn.tanfund.entitymodel.fdd.StartupPriorityDocuments;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.AdditionalInforHistoryRepository;
import com.startuptn.tanfund.repository.BddConfigRepository;
import com.startuptn.tanfund.repository.CPAdditionalInforHistoryRepository;
import com.startuptn.tanfund.repository.DocumentsRepository;
import com.startuptn.tanfund.repository.FddConfigRepository;
import com.startuptn.tanfund.repository.LddConfigRepository;
import com.startuptn.tanfund.repository.StartupApplicationRepository;
import com.startuptn.tanfund.repository.StartupBddRepository;
import com.startuptn.tanfund.repository.StartupDocumentsRespository;
import com.startuptn.tanfund.repository.StartupEvaluationStatusRepository;
import com.startuptn.tanfund.repository.StartupFddDetailsRepository;
import com.startuptn.tanfund.repository.StartupFddRepository;
import com.startuptn.tanfund.repository.StartupLddRepository;
import com.startuptn.tanfund.repository.StartupPartnerRepository;
import com.startuptn.tanfund.repository.StartupPatentsRepository;
import com.startuptn.tanfund.repository.StartupPriorityDocumentsRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.service.StartupFDDService;
import com.startuptn.tanfund.util.AWSUtil;
import com.startuptn.tanfund.util.ActivityUtil;
import com.startuptn.tanfund.util.EmailUtil;

@Service
public class StartupFDDServiceImpl<startupScstAccountsDTO> implements StartupFDDService {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	ResponseDTO responseDTO = new ResponseDTO();

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private EmailUtil emailUtil;

	@Autowired
	private StartupBddRepository startupBddRepository;

	@Autowired
	private StartupLddRepository startupLddRepository;

//	@Autowired
//	private StartupFddDetailsRepository startupFddDetailsRepository;

	@Autowired
	private BddConfigRepository bddConfigRepository;

	@Autowired
	private StartupPartnerRepository startupPartnerRepository;

	@Autowired
	private DocumentsRepository documentsRepository;

	@Autowired
	private StartupFddRepository startupFddRepository;

	@Autowired
	private AdditionalInforHistoryRepository additionalInforHistoryRepository;

	@Autowired
	private CPAdditionalInforHistoryRepository cpAdditionalInforHistoryRepository;

	@Autowired
	private StartupApplicationRepository startupApplicationRepository;

	@Autowired
	private StartupPriorityDocumentsRepository fDDPriorityDocumentsRepository;

	@Autowired
	private StartupDocumentsRespository startupDocumentsRespository;

	@Autowired
	private StartupPatentsRepository startupPatentsRepository;

	@Autowired
	private StartupFddDetailsRepository fddRepository;

	@Autowired
	private LddConfigRepository lddConfigRepository;

	@Autowired
	private FddConfigRepository fddConfigRepository;

//	@Autowired
//	private DDCountService dDCountService;

	@Autowired
	private StartupEvaluationStatusRepository startupEvaluationStatusRepository;

	@Autowired
	private ActivityUtil activityUtil;

	public ResponseEntity<ResponseDTO> prioritydocumentssave(FDDPriorityDocumentsDTO fDDPriorityDocumentsDTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		StartupPriorityDocuments fDDPriorityDocumentsModel = fDDPriorityDocumentsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

		String accountingDataDoc = "";
		if (fDDPriorityDocumentsDTO.getAccountingDataDoc() != null
				&& fDDPriorityDocumentsDTO.getAccountingDataDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getAccountingDataDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						fDDPriorityDocumentsDTO.getAccountingDataDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getAccountingDataDocName() != null) {
					if (fDDPriorityDocumentsDTO.getAccountingDataDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getAccountingDataDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getAccountingDataDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					accountingDataDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (accountingDataDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getAccountingdatadocname() != null
								&& !fDDPriorityDocumentsModel.getAccountingdatadocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fDDPriorityDocumentsModel.getAccountingdatadocname(),
										fDDPriorityDocumentsDTO.getAccountingDataDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getAccountingdatadocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					accountingDataDoc = fDDPriorityDocumentsModel.getAccountingdatadocname();
				}

			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				accountingDataDoc = fDDPriorityDocumentsModel.getAccountingdatadocname();
			}

		}
		String provFinancialDoc = "";
		if (fDDPriorityDocumentsDTO.getProvFinancialDoc() != null
				&& fDDPriorityDocumentsDTO.getProvFinancialDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getProvFinancialDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						fDDPriorityDocumentsDTO.getProvFinancialDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getProvFinancialDocName() != null) {
					if (fDDPriorityDocumentsDTO.getProvFinancialDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getProvFinancialDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getProvFinancialDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					provFinancialDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (provFinancialDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getProvfinancialdocname() != null
								&& !fDDPriorityDocumentsModel.getProvfinancialdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fDDPriorityDocumentsModel.getProvfinancialdocname(),
										fDDPriorityDocumentsDTO.getProvFinancialDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getProvfinancialdocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					provFinancialDoc = fDDPriorityDocumentsModel.getProvfinancialdocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				provFinancialDoc = fDDPriorityDocumentsModel.getProvfinancialdocname();
			}

		}

		String misDoc = "";
		if (fDDPriorityDocumentsDTO.getMisDoc() != null && fDDPriorityDocumentsDTO.getMisDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getMisDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(fDDPriorityDocumentsDTO.getMisDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getMisDocName() != null) {
					if (fDDPriorityDocumentsDTO.getMisDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getMisDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getMisDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					misDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (misDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getMisdocname() != null
								&& !fDDPriorityDocumentsModel.getMisdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fDDPriorityDocumentsModel.getMisdocname(),
										fDDPriorityDocumentsDTO.getMisDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getMisdocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					misDoc = fDDPriorityDocumentsModel.getMisdocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				misDoc = fDDPriorityDocumentsModel.getMisdocname();
			}

		}

		String revenueDoc = "";
		if (fDDPriorityDocumentsDTO.getRevenueDoc() != null && fDDPriorityDocumentsDTO.getRevenueDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getRevenueDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(fDDPriorityDocumentsDTO.getRevenueDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getRevenueDocName() != null) {
					if (fDDPriorityDocumentsDTO.getRevenueDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getRevenueDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getRevenueDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					revenueDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (revenueDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getRevenuedocname() != null
								&& !fDDPriorityDocumentsModel.getRevenuedocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fDDPriorityDocumentsModel.getRevenuedocname(),
										fDDPriorityDocumentsDTO.getRevenueDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getRevenuedocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					revenueDoc = fDDPriorityDocumentsModel.getRevenuedocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				revenueDoc = fDDPriorityDocumentsModel.getRevenuedocname();
			}

		}

		String ecommerceStatementDoc = "";
		if (fDDPriorityDocumentsDTO.getEcommerceStatementDoc() != null
				&& fDDPriorityDocumentsDTO.getEcommerceStatementDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getEcommerceStatementDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						fDDPriorityDocumentsDTO.getEcommerceStatementDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getEcommerceStatementDocName() != null) {
					if (fDDPriorityDocumentsDTO.getEcommerceStatementDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getEcommerceStatementDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getEcommerceStatementDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					ecommerceStatementDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (ecommerceStatementDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getEcommercestatementdocname() != null
								&& !fDDPriorityDocumentsModel.getEcommercestatementdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(
										fDDPriorityDocumentsModel.getEcommercestatementdocname(),
										fDDPriorityDocumentsDTO.getEcommerceStatementDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getEcommercestatementdocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					ecommerceStatementDoc = fDDPriorityDocumentsModel.getEcommercestatementdocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				ecommerceStatementDoc = fDDPriorityDocumentsModel.getEcommercestatementdocname();
			}

		}

		String payrollDoc = "";
		if (fDDPriorityDocumentsDTO.getPayrollDoc() != null && fDDPriorityDocumentsDTO.getPayrollDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getPayrollDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(fDDPriorityDocumentsDTO.getPayrollDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getPayrollDocName() != null) {
					if (fDDPriorityDocumentsDTO.getPayrollDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getPayrollDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getPayrollDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					payrollDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (payrollDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getPayrolldocname() != null
								&& !fDDPriorityDocumentsModel.getPayrolldocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fDDPriorityDocumentsModel.getPayrolldocname(),
										fDDPriorityDocumentsDTO.getPayrollDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getPayrolldocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					payrollDoc = fDDPriorityDocumentsModel.getPayrolldocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				payrollDoc = fDDPriorityDocumentsModel.getPayrolldocname();
			}

		}

		String shareCapitalDoc = "";
		if (fDDPriorityDocumentsDTO.getShareCapitalDoc() != null
				&& fDDPriorityDocumentsDTO.getShareCapitalDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getShareCapitalDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						fDDPriorityDocumentsDTO.getShareCapitalDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getShareCapitalDocName() != null) {
					if (fDDPriorityDocumentsDTO.getShareCapitalDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getShareCapitalDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getShareCapitalDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					shareCapitalDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (shareCapitalDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getSharecapitaldocname() != null
								&& !fDDPriorityDocumentsModel.getSharecapitaldocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fDDPriorityDocumentsModel.getSharecapitaldocname(),
										fDDPriorityDocumentsDTO.getShareCapitalDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getSharecapitaldocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					shareCapitalDoc = fDDPriorityDocumentsModel.getSharecapitaldocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				shareCapitalDoc = fDDPriorityDocumentsModel.getSharecapitaldocname();
			}

		}

		String fixedAssetsDoc = "";
		if (fDDPriorityDocumentsDTO.getFixedAssetsDoc() != null
				&& fDDPriorityDocumentsDTO.getFixedAssetsDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getFixedAssetsDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						fDDPriorityDocumentsDTO.getFixedAssetsDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getFixedAssetsDocName() != null) {
					if (fDDPriorityDocumentsDTO.getFixedAssetsDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getFixedAssetsDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getFixedAssetsDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					fixedAssetsDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (fixedAssetsDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getFixedassetsdocname() != null
								&& !fDDPriorityDocumentsModel.getFixedassetsdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fDDPriorityDocumentsModel.getFixedassetsdocname(),
										fDDPriorityDocumentsDTO.getFixedAssetsDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getFixedassetsdocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					fixedAssetsDoc = fDDPriorityDocumentsModel.getFixedassetsdocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				fixedAssetsDoc = fDDPriorityDocumentsModel.getFixedassetsdocname();
			}

		}

		String bankBalanceConfrmDoc = "";
		if (fDDPriorityDocumentsDTO.getBankBalanceConfrmDoc() != null
				&& fDDPriorityDocumentsDTO.getBankBalanceConfrmDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getBankBalanceConfrmDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						fDDPriorityDocumentsDTO.getBankBalanceConfrmDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getBankBalanceConfrmDocName() != null) {
					if (fDDPriorityDocumentsDTO.getBankBalanceConfrmDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getBankBalanceConfrmDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getBankBalanceConfrmDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					bankBalanceConfrmDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (bankBalanceConfrmDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getBankbalanceconfrmdocname() != null
								&& !fDDPriorityDocumentsModel.getBankbalanceconfrmdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(
										fDDPriorityDocumentsModel.getBankbalanceconfrmdocname(),
										fDDPriorityDocumentsDTO.getBankBalanceConfrmDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getBankbalanceconfrmdocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					bankBalanceConfrmDoc = fDDPriorityDocumentsModel.getBankbalanceconfrmdocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				bankBalanceConfrmDoc = fDDPriorityDocumentsModel.getBankbalanceconfrmdocname();
			}
		}

		String receivablesDoc = "";
		if (fDDPriorityDocumentsDTO.getReceivablesDoc() != null
				&& fDDPriorityDocumentsDTO.getReceivablesDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getReceivablesDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						fDDPriorityDocumentsDTO.getReceivablesDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getReceivablesDocName() != null) {
					if (fDDPriorityDocumentsDTO.getReceivablesDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getReceivablesDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getReceivablesDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					receivablesDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (receivablesDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getReceivablesdocname() != null
								&& !fDDPriorityDocumentsModel.getReceivablesdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fDDPriorityDocumentsModel.getReceivablesdocname(),
										fDDPriorityDocumentsDTO.getReceivablesDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getReceivablesdocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					receivablesDoc = fDDPriorityDocumentsModel.getReceivablesdocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				receivablesDoc = fDDPriorityDocumentsModel.getReceivablesdocname();
			}
		}

		String payablesDoc = "";
		if (fDDPriorityDocumentsDTO.getPayablesDoc() != null && fDDPriorityDocumentsDTO.getPayablesDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getPayablesDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(fDDPriorityDocumentsDTO.getPayablesDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getPayablesDocName() != null) {
					if (fDDPriorityDocumentsDTO.getPayablesDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getPayablesDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getPayablesDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					payablesDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (payablesDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getPayablesdocname() != null
								&& !fDDPriorityDocumentsModel.getPayablesdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fDDPriorityDocumentsModel.getPayablesdocname(),
										fDDPriorityDocumentsDTO.getPayablesDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getPayablesdocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					payablesDoc = fDDPriorityDocumentsModel.getPayablesdocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				payablesDoc = fDDPriorityDocumentsModel.getPayablesdocname();
			}
		}

		String filingsDoc = "";
		if (fDDPriorityDocumentsDTO.getFilingsDoc() != null && fDDPriorityDocumentsDTO.getFilingsDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getFilingsDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(fDDPriorityDocumentsDTO.getFilingsDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getFilingsDocName() != null) {
					if (fDDPriorityDocumentsDTO.getFilingsDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getFilingsDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getFilingsDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					filingsDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (filingsDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getFilingsdocname() != null
								&& !fDDPriorityDocumentsModel.getFilingsdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fDDPriorityDocumentsModel.getFilingsdocname(),
										fDDPriorityDocumentsDTO.getFilingsDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getFilingsdocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					filingsDoc = fDDPriorityDocumentsModel.getFilingsdocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				filingsDoc = fDDPriorityDocumentsModel.getFilingsdocname();
			}
		}

		String secretarilaRecordsDoc = "";
		if (fDDPriorityDocumentsDTO.getSecretarilaRecordsDoc() != null
				&& fDDPriorityDocumentsDTO.getSecretarilaRecordsDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getSecretarilaRecordsDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						fDDPriorityDocumentsDTO.getSecretarilaRecordsDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getSecretarilaRecordsDocName() != null) {
					if (fDDPriorityDocumentsDTO.getSecretarilaRecordsDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getSecretarilaRecordsDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getSecretarilaRecordsDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					secretarilaRecordsDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (secretarilaRecordsDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getSecretarilarecordsdocname() != null
								&& !fDDPriorityDocumentsModel.getSecretarilarecordsdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(
										fDDPriorityDocumentsModel.getSecretarilarecordsdocname(),
										fDDPriorityDocumentsDTO.getSecretarilaRecordsDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getSecretarilarecordsdocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					secretarilaRecordsDoc = fDDPriorityDocumentsModel.getSecretarilarecordsdocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				secretarilaRecordsDoc = fDDPriorityDocumentsModel.getSecretarilarecordsdocname();
			}
		}

		String billsDoc = "";
		if (fDDPriorityDocumentsDTO.getBillsDoc() != null && fDDPriorityDocumentsDTO.getBillsDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getBillsDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(fDDPriorityDocumentsDTO.getBillsDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getBillsDocName() != null) {
					if (fDDPriorityDocumentsDTO.getBillsDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getBillsDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getBillsDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					billsDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (billsDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getBillsdocname() != null
								&& !fDDPriorityDocumentsModel.getBillsdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fDDPriorityDocumentsModel.getBillsdocname(),
										fDDPriorityDocumentsDTO.getBillsDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getBillsdocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					billsDoc = fDDPriorityDocumentsModel.getBillsdocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				billsDoc = fDDPriorityDocumentsModel.getBillsdocname();
			}

		}

		String auditFinancialDoc = "";
		if (fDDPriorityDocumentsDTO.getAuditFinancialDoc() != null
				&& fDDPriorityDocumentsDTO.getAuditFinancialDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getAuditFinancialDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						fDDPriorityDocumentsDTO.getAuditFinancialDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getAuditFinancialDocName() != null) {
					if (fDDPriorityDocumentsDTO.getAuditFinancialDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getAuditFinancialDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getAuditFinancialDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					auditFinancialDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (auditFinancialDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getAuditfinancialdocname() != null
								&& !fDDPriorityDocumentsModel.getAuditfinancialdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fDDPriorityDocumentsModel.getAuditfinancialdocname(),
										fDDPriorityDocumentsDTO.getAuditFinancialDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getAuditfinancialdocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					auditFinancialDoc = fDDPriorityDocumentsModel.getAuditfinancialdocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				auditFinancialDoc = fDDPriorityDocumentsModel.getAuditfinancialdocname();
			}

		}

		String auditFinancialExcel = "";
		if (fDDPriorityDocumentsDTO.getAuditFinancialExcel() != null
				&& fDDPriorityDocumentsDTO.getAuditFinancialExcel().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getAuditFinancialExcel(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						fDDPriorityDocumentsDTO.getAuditFinancialExcel());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getAuditFinancialExcelName() != null) {
					if (fDDPriorityDocumentsDTO.getAuditFinancialExcelName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getAuditFinancialExcelName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getAuditFinancialExcelName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					auditFinancialExcel = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (auditFinancialExcel.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getAuditfinancialexcelname() != null
								&& !fDDPriorityDocumentsModel.getAuditfinancialexcelname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fDDPriorityDocumentsModel.getAuditfinancialexcelname(),
										fDDPriorityDocumentsDTO.getAuditFinancialExcelName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getAuditfinancialexcelname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					auditFinancialExcel = fDDPriorityDocumentsModel.getAuditfinancialexcelname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				auditFinancialExcel = fDDPriorityDocumentsModel.getAuditfinancialexcelname();
			}

		}

		String bankStatementDoc = "";
		if (fDDPriorityDocumentsDTO.getBankStatementDoc() != null
				&& fDDPriorityDocumentsDTO.getBankStatementDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getBankStatementDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						fDDPriorityDocumentsDTO.getBankStatementDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getBankStatementDocName() != null) {
					if (fDDPriorityDocumentsDTO.getBankStatementDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getBankStatementDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getBankStatementDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					bankStatementDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (bankStatementDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getBankstatementdocname() != null
								&& !fDDPriorityDocumentsModel.getBankstatementdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fDDPriorityDocumentsModel.getBankstatementdocname(),
										fDDPriorityDocumentsDTO.getBankStatementDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getBankstatementdocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					bankStatementDoc = fDDPriorityDocumentsModel.getBankstatementdocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				bankStatementDoc = fDDPriorityDocumentsModel.getBankstatementdocname();
			}

		}

		String bankStatementExcel = "";
		if (fDDPriorityDocumentsDTO.getBankStatementExcel() != null
				&& fDDPriorityDocumentsDTO.getBankStatementExcel().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getBankStatementExcel(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						fDDPriorityDocumentsDTO.getBankStatementExcel());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getBankStatementExcelName() != null) {
					if (fDDPriorityDocumentsDTO.getBankStatementExcelName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getBankStatementExcelName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getBankStatementExcelName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					bankStatementExcel = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (bankStatementExcel.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getBankstatementexcelname() != null
								&& !fDDPriorityDocumentsModel.getBankstatementexcelname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fDDPriorityDocumentsModel.getBankstatementexcelname(),
										fDDPriorityDocumentsDTO.getBankStatementExcelName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getBankstatementexcelname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					bankStatementExcel = fDDPriorityDocumentsModel.getBankstatementexcelname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				bankStatementExcel = fDDPriorityDocumentsModel.getBankstatementexcelname();
			}

		}

		String statutoryComplianceDoc = "";
		if (fDDPriorityDocumentsDTO.getStatutoryComplianceDoc() != null
				&& fDDPriorityDocumentsDTO.getStatutoryComplianceDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getStatutoryComplianceDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						fDDPriorityDocumentsDTO.getStatutoryComplianceDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getStatutoryComplianceDocName() != null) {
					if (fDDPriorityDocumentsDTO.getStatutoryComplianceDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getStatutoryComplianceDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getStatutoryComplianceDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					statutoryComplianceDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (statutoryComplianceDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getStatutorycompliancedocname() != null
								&& !fDDPriorityDocumentsModel.getStatutorycompliancedocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(
										fDDPriorityDocumentsModel.getStatutorycompliancedocname(),
										fDDPriorityDocumentsDTO.getStatutoryComplianceDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getStatutorycompliancedocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					statutoryComplianceDoc = fDDPriorityDocumentsModel.getStatutorycompliancedocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				statutoryComplianceDoc = fDDPriorityDocumentsModel.getStatutorycompliancedocname();
			}

		}

		String businessCertificateDoc = "";
		if (fDDPriorityDocumentsDTO.getBusinessCertificateDoc() != null
				&& fDDPriorityDocumentsDTO.getBusinessCertificateDoc().length > 0) {

			if (!Arrays.equals(fDDPriorityDocumentsDTO.getBusinessCertificateDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						fDDPriorityDocumentsDTO.getBusinessCertificateDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (fDDPriorityDocumentsDTO.getBusinessCertificateDocName() != null) {
					if (fDDPriorityDocumentsDTO.getBusinessCertificateDocName().isEmpty()
							|| !fDDPriorityDocumentsDTO.getBusinessCertificateDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = fDDPriorityDocumentsDTO.getBusinessCertificateDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					businessCertificateDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (businessCertificateDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fDDPriorityDocumentsModel != null) {
						if (fDDPriorityDocumentsModel.getBusinesscertificatedocname() != null
								&& !fDDPriorityDocumentsModel.getBusinesscertificatedocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(
										fDDPriorityDocumentsModel.getBusinesscertificatedocname(),
										fDDPriorityDocumentsDTO.getBusinessCertificateDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fDDPriorityDocumentsModel.getBusinesscertificatedocname());
							}
						}
					}
				}
			} else {
				if (fDDPriorityDocumentsModel != null) {
					businessCertificateDoc = fDDPriorityDocumentsModel.getBusinesscertificatedocname();
				}
			}
		} else {
			if (fDDPriorityDocumentsModel != null) {
				businessCertificateDoc = fDDPriorityDocumentsModel.getBusinesscertificatedocname();
			}

		}
		if (fDDPriorityDocumentsModel == null) {
			fDDPriorityDocumentsModel = StartupPriorityDocuments.builder().id(0)
					.startupapplicationid(startupApplicationModel.getId()).createdby(userModel.getUsername())
					.provfinancialdocname(provFinancialDoc).misdocname(misDoc).revenuedocname(revenueDoc)
					.ecommercestatementdocname(ecommerceStatementDoc).payrolldocname(payrollDoc)
					.sharecapitaldocname(shareCapitalDoc).fixedassetsdocname(fixedAssetsDoc)
					.bankbalanceconfrmdocname(bankBalanceConfrmDoc).receivablesdocname(receivablesDoc)
					.payablesdocname(payablesDoc).filingsdocname(filingsDoc)
					.secretarilarecordsdocname(secretarilaRecordsDoc).billsdocname(billsDoc)
					.auditfinancialdocname(auditFinancialDoc).auditfinancialexcelname(auditFinancialExcel)
					.accountingdatadocname(accountingDataDoc).bankstatementdocname(bankStatementDoc)
					.bankstatementexcelname(bankStatementExcel).statutorycompliancedocname(statutoryComplianceDoc)
					.businesscertificatedocname(businessCertificateDoc).active(true).createdtime(ZonedDateTime.now())
					.modifiedby(null).modifiedtime(null).build();

		} else {

			fDDPriorityDocumentsModel.setProvfinancialdocname(provFinancialDoc);
			fDDPriorityDocumentsModel.setMisdocname(misDoc);

			fDDPriorityDocumentsModel.setRevenuedocname(revenueDoc);
			fDDPriorityDocumentsModel.setEcommercestatementdocname(ecommerceStatementDoc);
			fDDPriorityDocumentsModel.setPayrolldocname(payrollDoc);
			fDDPriorityDocumentsModel.setSharecapitaldocname(shareCapitalDoc);

			fDDPriorityDocumentsModel.setFixedassetsdocname(fixedAssetsDoc);
			fDDPriorityDocumentsModel.setBankbalanceconfrmdocname(bankBalanceConfrmDoc);
			fDDPriorityDocumentsModel.setReceivablesdocname(receivablesDoc);

			fDDPriorityDocumentsModel.setPayablesdocname(payablesDoc);
			fDDPriorityDocumentsModel.setFilingsdocname(filingsDoc);
			fDDPriorityDocumentsModel.setSecretarilarecordsdocname(secretarilaRecordsDoc);
			fDDPriorityDocumentsModel.setBillsdocname(billsDoc);
			fDDPriorityDocumentsModel.setAuditfinancialdocname(auditFinancialDoc);
			fDDPriorityDocumentsModel.setAuditfinancialexcelname(auditFinancialExcel);
			fDDPriorityDocumentsModel.setAccountingdatadocname(accountingDataDoc);
			fDDPriorityDocumentsModel.setBankstatementdocname(bankStatementDoc);
			fDDPriorityDocumentsModel.setBankstatementexcelname(bankStatementExcel);
			fDDPriorityDocumentsModel.setStatutorycompliancedocname(statutoryComplianceDoc);
			fDDPriorityDocumentsModel.setBusinesscertificatedocname(businessCertificateDoc);
			fDDPriorityDocumentsModel.setModifiedby(userModel.getUsername());
			fDDPriorityDocumentsModel.setModifiedtime(ZonedDateTime.now());
		}

		fDDPriorityDocumentsModel = fDDPriorityDocumentsRepository.save(fDDPriorityDocumentsModel);
		// mailsend
		emailUtil.sendStartupAppSubmitMail("", userModel.getId(), userModel.getName(), userModel.getEmail());

		responseDTO.setId(fDDPriorityDocumentsModel.getId());
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);

	}

	public ResponseEntity<FDDPriorityDocumentsDTO> prioritydocumentsGet() {
		ResponseDTO response = new ResponseDTO();
		FDDPriorityDocumentsDTO fDDPriorityDocumentsDTO = new FDDPriorityDocumentsDTO();
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {

			StartupPriorityDocuments fDDPriorityDocumentsModel = fDDPriorityDocumentsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			// AOA ,STARTUP INDIA
			StartupDocumentsModel documentsModel = startupDocumentsRespository
					.findByStartupidAndActive(startupApplicationModel.getId(), true);
			if (documentsModel != null) {
				if (documentsModel.getAoadoc() != null && !documentsModel.getAoadoc().isEmpty()) {

					String fileName = documentsModel.getAoadoc();
					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setAoaDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setAoaDocURL(preSignedFileUrl);
					} else {
						logger.warn("Get File URL Failed " + fileName);
					}
				}
				if (documentsModel.getStartupindiadoc() != null && !documentsModel.getStartupindiadoc().isEmpty()) {

					String fileName = documentsModel.getStartupindiadoc();
					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setStartupIndiaDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setStartupIndiaDocURL(preSignedFileUrl);
					} else {
						logger.warn("Get File URL Failed " + fileName);
					}
				}

			}

			// MOA
			if (startupApplicationModel.getMoadocname() != null && !startupApplicationModel.getMoadocname().isEmpty()) {

				String fileName = startupApplicationModel.getMoadocname();
				String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
				if (!preSignedFileUrl.isEmpty()) {
					fDDPriorityDocumentsDTO.setMoaDocName(null);
					fDDPriorityDocumentsDTO.setMoaDocURL(preSignedFileUrl);
				} else {
					logger.warn("Get File URL Failed " + fileName);
				}
			}

			if (fDDPriorityDocumentsModel != null) {
				fDDPriorityDocumentsDTO.setId(fDDPriorityDocumentsModel.getId());

				if (fDDPriorityDocumentsModel.getAccountingdatadocname() != null
						&& !fDDPriorityDocumentsModel.getAccountingdatadocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getAccountingdatadocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setAccountingDataDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setAccountingDataDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setAccountingDataDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed" + fileName);
					}
				}

				if (fDDPriorityDocumentsModel.getProvfinancialdocname() != null
						&& !fDDPriorityDocumentsModel.getProvfinancialdocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getProvfinancialdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setProvFinancialDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setProvFinancialDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setProvFinancialDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (fDDPriorityDocumentsModel.getMisdocname() != null
						&& !fDDPriorityDocumentsModel.getMisdocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getMisdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setMisDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setMisDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setMisDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (fDDPriorityDocumentsModel.getRevenuedocname() != null
						&& !fDDPriorityDocumentsModel.getRevenuedocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getRevenuedocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setRevenueDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setRevenueDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setRevenueDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (fDDPriorityDocumentsModel.getEcommercestatementdocname() != null
						&& !fDDPriorityDocumentsModel.getEcommercestatementdocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getEcommercestatementdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setEcommerceStatementDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setEcommerceStatementDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setEcommerceStatementDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (fDDPriorityDocumentsModel.getPayrolldocname() != null
						&& !fDDPriorityDocumentsModel.getPayrolldocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getPayrolldocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setPayrollDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setPayrollDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setPayrollDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (fDDPriorityDocumentsModel.getSharecapitaldocname() != null
						&& !fDDPriorityDocumentsModel.getSharecapitaldocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getSharecapitaldocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setShareCapitalDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setShareCapitalDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setShareCapitalDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (fDDPriorityDocumentsModel.getFixedassetsdocname() != null
						&& !fDDPriorityDocumentsModel.getFixedassetsdocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getFixedassetsdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setFixedAssetsDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setFixedAssetsDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setFixedAssetsDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (fDDPriorityDocumentsModel.getBankbalanceconfrmdocname() != null
						&& !fDDPriorityDocumentsModel.getBankbalanceconfrmdocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getBankbalanceconfrmdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setBankBalanceConfrmDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setBankBalanceConfrmDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setBankBalanceConfrmDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (fDDPriorityDocumentsModel.getReceivablesdocname() != null
						&& !fDDPriorityDocumentsModel.getReceivablesdocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getReceivablesdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setReceivablesDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setReceivablesDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setReceivablesDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (fDDPriorityDocumentsModel.getPayablesdocname() != null
						&& !fDDPriorityDocumentsModel.getPayablesdocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getPayablesdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setPayablesDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setPayablesDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setPayablesDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (fDDPriorityDocumentsModel.getFilingsdocname() != null
						&& !fDDPriorityDocumentsModel.getFilingsdocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getFilingsdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setFilingsDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setFilingsDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setFilingsDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (fDDPriorityDocumentsModel.getSecretarilarecordsdocname() != null
						&& !fDDPriorityDocumentsModel.getSecretarilarecordsdocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getSecretarilarecordsdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setSecretarilaRecordsDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setSecretarilaRecordsDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setSecretarilaRecordsDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (fDDPriorityDocumentsModel.getBillsdocname() != null
						&& !fDDPriorityDocumentsModel.getBillsdocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getBillsdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setBillsDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setBillsDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setBillsDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				// For auditfinancialdocname
				if (fDDPriorityDocumentsModel.getAuditfinancialdocname() != null
						&& !fDDPriorityDocumentsModel.getAuditfinancialdocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getAuditfinancialdocname();
					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);

					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setAuditFinancialDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setAuditFinancialDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setAuditFinancialDoc("something".getBytes());
					} else {
						logger.warn("Get File URL Failed " + fileName);
					}
				}

				// For auditfinancialexcelname
				if (fDDPriorityDocumentsModel.getAuditfinancialexcelname() != null
						&& !fDDPriorityDocumentsModel.getAuditfinancialexcelname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getAuditfinancialexcelname();
					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);

					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setAuditFinancialExcelName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setAuditFinancialExcelURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setAuditFinancialExcel("something".getBytes());
					} else {
						logger.warn("Get File URL Failed " + fileName);
					}
				}

				// For bankstatementdocname
				if (fDDPriorityDocumentsModel.getBankstatementdocname() != null
						&& !fDDPriorityDocumentsModel.getBankstatementdocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getBankstatementdocname();
					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);

					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setBankStatementDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setBankStatementDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setBankStatementDoc("something".getBytes());
					} else {
						logger.warn("Get File URL Failed " + fileName);
					}
				}

				// For bankstatementexcelname
				if (fDDPriorityDocumentsModel.getBankstatementexcelname() != null
						&& !fDDPriorityDocumentsModel.getBankstatementexcelname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getBankstatementexcelname();
					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);

					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setBankStatementExcelName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setBankStatementExcelURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setBankStatementExcel("something".getBytes());
					} else {
						logger.warn("Get File URL Failed " + fileName);
					}
				}

				// For statutorycompliancedocname
				if (fDDPriorityDocumentsModel.getStatutorycompliancedocname() != null
						&& !fDDPriorityDocumentsModel.getStatutorycompliancedocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getStatutorycompliancedocname();
					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);

					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setStatutoryComplianceDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setStatutoryComplianceDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setStatutoryComplianceDoc("something".getBytes());
					} else {
						logger.warn("Get File URL Failed " + fileName);
					}
				}

				// For businesscertificatedocname
				if (fDDPriorityDocumentsModel.getBusinesscertificatedocname() != null
						&& !fDDPriorityDocumentsModel.getBusinesscertificatedocname().isEmpty()) {

					String fileName = fDDPriorityDocumentsModel.getBusinesscertificatedocname();
					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);

					if (!preSignedFileUrl.isEmpty()) {
						fDDPriorityDocumentsDTO.setBusinessCertificateDocName(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setBusinessCertificateDocURL(preSignedFileUrl);
						fDDPriorityDocumentsDTO.setBusinessCertificateDoc("something".getBytes());
					} else {
						logger.warn("Get File URL Failed " + fileName);
					}
				}
			}

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if (startupPartnerModel.getSelected() < 17 || startupPartnerModel.getSelected() == 19
						|| startupPartnerModel.getSelected() == 23) {
					fDDPriorityDocumentsDTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				fDDPriorityDocumentsDTO.setEditForm(startupApplicationModel.isEdit());
			}
//			fDDPriorityDocumentsDTO.setEditForm(startupApplicationModel.isEdit());
			fDDPriorityDocumentsDTO.setSuperEdit(startupApplicationModel.isSuperedit());
		}
		response.setResponseStatus("Success");
		fDDPriorityDocumentsDTO.setResponse(response);
		return new ResponseEntity<FDDPriorityDocumentsDTO>(fDDPriorityDocumentsDTO, HttpStatus.OK);

	}

	public ResponseEntity<ResponseDTO> startupFddSection1Save(StartupFddSection1DTO startupFddSection1DTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		StartupFddDetailsModel fddModel = fddRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

		String alternateSoftwareDoc = "";
		if (startupFddSection1DTO.getAlternateSoftwareDoc() != null
				&& startupFddSection1DTO.getAlternateSoftwareDoc().length > 0) {

			if (!Arrays.equals(startupFddSection1DTO.getAlternateSoftwareDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection1DTO.getAlternateSoftwareDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection1DTO.getAlternateSoftwareDocName() != null) {
					if (startupFddSection1DTO.getAlternateSoftwareDocName().isEmpty()
							|| !startupFddSection1DTO.getAlternateSoftwareDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection1DTO.getAlternateSoftwareDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					alternateSoftwareDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (alternateSoftwareDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getAlternatesoftwaredocname() != null
								&& !fddModel.getAlternatesoftwaredocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getAlternatesoftwaredocname(),
										startupFddSection1DTO.getAlternateSoftwareDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fddModel.getAlternatesoftwaredocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					alternateSoftwareDoc = fddModel.getAlternatesoftwaredocname();
				}

			}
		} else {
			if (fddModel != null) {
				alternateSoftwareDoc = fddModel.getAlternatesoftwaredocname();
			}

		}

		String tieUpDoc = "";
		if (startupFddSection1DTO.getTieUpDoc() != null && startupFddSection1DTO.getTieUpDoc().length > 0) {

			if (!Arrays.equals(startupFddSection1DTO.getTieUpDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupFddSection1DTO.getTieUpDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection1DTO.getTieUpDocName() != null) {
					if (startupFddSection1DTO.getTieUpDocName().isEmpty()
							|| !startupFddSection1DTO.getTieUpDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection1DTO.getTieUpDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					tieUpDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (tieUpDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getTieupdocname() != null && !fddModel.getTieupdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getTieupdocname(),
										startupFddSection1DTO.getTieUpDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: " + fddModel.getTieupdocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					tieUpDoc = fddModel.getTieupdocname();
				}
			}
		} else {
			if (fddModel != null) {
				tieUpDoc = fddModel.getTieupdocname();
			}
		}

		String customerProfitDoc = "";
		if (startupFddSection1DTO.getCustomerProfitDoc() != null
				&& startupFddSection1DTO.getCustomerProfitDoc().length > 0) {

			if (!Arrays.equals(startupFddSection1DTO.getCustomerProfitDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection1DTO.getCustomerProfitDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection1DTO.getCustomerProfitDocName() != null) {
					if (startupFddSection1DTO.getCustomerProfitDocName().isEmpty()
							|| !startupFddSection1DTO.getCustomerProfitDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection1DTO.getCustomerProfitDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					customerProfitDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (customerProfitDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getCustomerprofitdocname() != null
								&& !fddModel.getCustomerprofitdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getCustomerprofitdocname(),
										startupFddSection1DTO.getCustomerProfitDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn(
										"File Not Found to remove from AWS :: " + fddModel.getCustomerprofitdocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					customerProfitDoc = fddModel.getCustomerprofitdocname();
				}
			}
		} else {
			if (fddModel != null) {
				customerProfitDoc = fddModel.getCustomerprofitdocname();
			}
		}

		String resignedDirectorsDoc = "";
		if (startupFddSection1DTO.getResignedDirectorsDoc() != null
				&& startupFddSection1DTO.getResignedDirectorsDoc().length > 0) {

			if (!Arrays.equals(startupFddSection1DTO.getResignedDirectorsDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection1DTO.getResignedDirectorsDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection1DTO.getResignedDirectorsDocName() != null) {
					if (startupFddSection1DTO.getResignedDirectorsDocName().isEmpty()
							|| !startupFddSection1DTO.getResignedDirectorsDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection1DTO.getResignedDirectorsDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					resignedDirectorsDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (resignedDirectorsDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getResigneddirectorsdocname() != null
								&& !fddModel.getResigneddirectorsdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getResigneddirectorsdocname(),
										startupFddSection1DTO.getResignedDirectorsDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fddModel.getResigneddirectorsdocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					resignedDirectorsDoc = fddModel.getResigneddirectorsdocname();
				}
			}
		} else {
			if (fddModel != null) {
				resignedDirectorsDoc = fddModel.getResigneddirectorsdocname();
			}
		}

		String businessPlanDoc = "";
		if (startupFddSection1DTO.getBusinessPlanDoc() != null
				&& startupFddSection1DTO.getBusinessPlanDoc().length > 0) {

			if (!Arrays.equals(startupFddSection1DTO.getBusinessPlanDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection1DTO.getBusinessPlanDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection1DTO.getBusinessPlanDocName() != null) {
					if (startupFddSection1DTO.getBusinessPlanDocName().isEmpty()
							|| !startupFddSection1DTO.getBusinessPlanDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection1DTO.getBusinessPlanDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					businessPlanDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (businessPlanDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getBusinessplandocname() != null && !fddModel.getBusinessplandocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getBusinessplandocname(),
										startupFddSection1DTO.getBusinessPlanDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn(
										"File Not Found to remove from AWS :: " + fddModel.getBusinessplandocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					businessPlanDoc = fddModel.getBusinessplandocname();
				}
			}
		} else {
			if (fddModel != null) {
				businessPlanDoc = fddModel.getBusinessplandocname();
			}
		}

		String cashFlowStatementDoc = "";
		if (startupFddSection1DTO.getCashFlowStatementDoc() != null
				&& startupFddSection1DTO.getCashFlowStatementDoc().length > 0) {

			if (!Arrays.equals(startupFddSection1DTO.getCashFlowStatementDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection1DTO.getCashFlowStatementDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection1DTO.getCashFlowStatementDocName() != null) {
					if (startupFddSection1DTO.getCashFlowStatementDocName().isEmpty()
							|| !startupFddSection1DTO.getCashFlowStatementDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection1DTO.getCashFlowStatementDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					cashFlowStatementDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (cashFlowStatementDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getCashflowstatementdocname() != null
								&& !fddModel.getCashflowstatementdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getCashflowstatementdocname(),
										startupFddSection1DTO.getCashFlowStatementDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fddModel.getCashflowstatementdocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					cashFlowStatementDoc = fddModel.getCashflowstatementdocname();
				}
			}
		} else {
			if (fddModel != null) {
				cashFlowStatementDoc = fddModel.getCashflowstatementdocname();
			}
		}
		String existingFddReportDoc = "";
		if (startupFddSection1DTO.getExistingFddReportDoc() != null
				&& startupFddSection1DTO.getExistingFddReportDoc().length > 0) {

			if (!Arrays.equals(startupFddSection1DTO.getExistingFddReportDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection1DTO.getExistingFddReportDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection1DTO.getExistingFddReportDocName() != null) {
					if (startupFddSection1DTO.getExistingFddReportDocName().isEmpty()
							|| !startupFddSection1DTO.getExistingFddReportDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection1DTO.getExistingFddReportDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					existingFddReportDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (existingFddReportDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getExistingfddreportdocname() != null
								&& !fddModel.getExistingfddreportdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getExistingfddreportdocname(),
										startupFddSection1DTO.getExistingFddReportDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fddModel.getExistingfddreportdocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					existingFddReportDoc = fddModel.getExistingfddreportdocname();
				}
			}
		} else {
			if (fddModel != null) {
				existingFddReportDoc = fddModel.getExistingfddreportdocname();
			}
		}

		String shaDoc = "";
		if (startupFddSection1DTO.getShaDoc() != null && startupFddSection1DTO.getShaDoc().length > 0) {

			if (!Arrays.equals(startupFddSection1DTO.getShaDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupFddSection1DTO.getShaDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection1DTO.getShaDocName() != null) {
					if (startupFddSection1DTO.getShaDocName().isEmpty()
							|| !startupFddSection1DTO.getShaDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection1DTO.getShaDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					shaDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (shaDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getShadocname() != null && !fddModel.getShadocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getShadocname(),
										startupFddSection1DTO.getShaDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: " + fddModel.getShadocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					shaDoc = fddModel.getShadocname();
				}
			}
		} else {
			if (fddModel != null) {
				shaDoc = fddModel.getShadocname();
			}
		}

		String valuationCertificateDoc = "";
		if (startupFddSection1DTO.getValuationCertificateDoc() != null
				&& startupFddSection1DTO.getValuationCertificateDoc().length > 0) {

			if (!Arrays.equals(startupFddSection1DTO.getValuationCertificateDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection1DTO.getValuationCertificateDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection1DTO.getValuationCertificateDocName() != null) {
					if (startupFddSection1DTO.getValuationCertificateDocName().isEmpty()
							|| !startupFddSection1DTO.getValuationCertificateDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection1DTO.getValuationCertificateDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					valuationCertificateDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (valuationCertificateDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getValuationcertificatedocname() != null
								&& !fddModel.getValuationcertificatedocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getValuationcertificatedocname(),
										startupFddSection1DTO.getValuationCertificateDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fddModel.getValuationcertificatedocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					valuationCertificateDoc = fddModel.getValuationcertificatedocname();
				}
			}
		} else {
			if (fddModel != null) {
				valuationCertificateDoc = fddModel.getValuationcertificatedocname();
			}
		}

		String physicalVerificationDoc = "";
		if (startupFddSection1DTO.getPhysicalVerificationDoc() != null
				&& startupFddSection1DTO.getPhysicalVerificationDoc().length > 0) {

			if (!Arrays.equals(startupFddSection1DTO.getPhysicalVerificationDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection1DTO.getPhysicalVerificationDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection1DTO.getPhysicalVerificationDocName() != null) {
					if (startupFddSection1DTO.getPhysicalVerificationDocName().isEmpty()
							|| !startupFddSection1DTO.getPhysicalVerificationDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection1DTO.getPhysicalVerificationDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					physicalVerificationDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (physicalVerificationDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getPhysicalverificationdocname() != null
								&& !fddModel.getPhysicalverificationdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getPhysicalverificationdocname(),
										startupFddSection1DTO.getPhysicalVerificationDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fddModel.getPhysicalverificationdocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					physicalVerificationDoc = fddModel.getPhysicalverificationdocname();
				}
			}
		} else {
			if (fddModel != null) {
				physicalVerificationDoc = fddModel.getPhysicalverificationdocname();
			}
		}

		if (fddModel == null) {
			fddModel = StartupFddDetailsModel.builder().id(0).startupapplicationid(startupApplicationModel.getId())
					.alternatesoftwaredocname(alternateSoftwareDoc).tieupdocname(tieUpDoc)
					.customerprofitdocname(customerProfitDoc).resigneddirectorsdocname(resignedDirectorsDoc)
					.businessplandocname(businessPlanDoc).cashflowstatementdocname(cashFlowStatementDoc)
					.existingfddreportdocname(existingFddReportDoc).shadocname(shaDoc)
					.valuationcertificatedocname(valuationCertificateDoc)
					.physicalverificationdocname(physicalVerificationDoc).createdby(userModel.getUsername())
					.active(true).createdtime(ZonedDateTime.now()).modifiedby(null).modifiedtime(null).build();
		} else {
			fddModel.setAlternatesoftwaredocname(alternateSoftwareDoc);
			fddModel.setTieupdocname(tieUpDoc);
			fddModel.setCustomerprofitdocname(customerProfitDoc);
			fddModel.setResigneddirectorsdocname(resignedDirectorsDoc);
			fddModel.setBusinessplandocname(businessPlanDoc);
			fddModel.setCashflowstatementdocname(cashFlowStatementDoc);
			fddModel.setExistingfddreportdocname(existingFddReportDoc);
			fddModel.setShadocname(shaDoc);
			fddModel.setValuationcertificatedocname(valuationCertificateDoc);
			fddModel.setPhysicalverificationdocname(physicalVerificationDoc);
			fddModel.setModifiedby(userModel.getUsername());
			fddModel.setModifiedtime(ZonedDateTime.now());
		}

		if (startupFddSection1DTO.getPriorOperations() != null) {
			fddModel.setPrioroperations(startupFddSection1DTO.getPriorOperations());
		}

		if (startupFddSection1DTO.getPriorEntity() != null) {
			fddModel.setPriorentity(startupFddSection1DTO.getPriorEntity());
		}

		if (fddModel.getPrioroperations() != null && fddModel.getPrioroperations() == false
				|| (fddModel.getPriorentity() != null && fddModel.getPriorentity() == false)) {
			if (fddModel.getPrioroperations() == false) {
				fddModel.setPriorentity(false);
			}
			if (fddModel.getOthernecessarydoc() != null && !fddModel.getOthernecessarydoc().isEmpty()) {
				try {
					awsUtil.copyAndTrashBucketObject(fddModel.getOthernecessarydoc(), "Trash", "fdddocuments");
					fddModel.setOthernecessarydoc(null);
				} catch (Exception e) {
					logger.warn("File Not Found to remove from AWS :: " + fddModel.getOthernecessarydoc());
				}
			}
		}

		if (fddModel.getPrioroperations() != null && fddModel.getPriorentity() != null
				&& fddModel.getPrioroperations() == true && fddModel.getPriorentity() == true) {
			String otherNecessary = "";
			if (startupFddSection1DTO.getOtherNecessaryDoc() != null
					&& startupFddSection1DTO.getOtherNecessaryDoc().length > 0) {

				if (!Arrays.equals(startupFddSection1DTO.getOtherNecessaryDoc(), "something".getBytes())) {
					ByteArrayInputStream targetStream = new ByteArrayInputStream(
							startupFddSection1DTO.getOtherNecessaryDoc());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (startupFddSection1DTO.getOtherNecessaryDocName() != null) {
						if (startupFddSection1DTO.getOtherNecessaryDocName().isEmpty()
								|| !startupFddSection1DTO.getOtherNecessaryDocName().contains(".")) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}
					} else {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}

					String fullFileName = startupFddSection1DTO.getOtherNecessaryDocName();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];
					String fileFormat = fileArray[1];

					try {
						otherNecessary = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
								"fdddocuments");
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}

					if (otherNecessary.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					} else {
						if (fddModel != null) {
							if (fddModel.getOthernecessarydoc() != null && !fddModel.getOthernecessarydoc().isEmpty()) {
								try {
									awsUtil.copyAndTrashBucketObject(fddModel.getOthernecessarydoc(),
											startupFddSection1DTO.getOtherNecessaryDocName(), "fdddocuments");
								} catch (Exception e) {
									logger.warn(
											"File Not Found to remove from AWS :: " + fddModel.getOthernecessarydoc());
								}
							}
						}
					}
				} else {
					if (fddModel != null) {
						otherNecessary = fddModel.getOthernecessarydoc();
					}
				}
			} else {
				if (fddModel != null) {
					otherNecessary = fddModel.getOthernecessarydoc();
				}
			}
			fddModel.setOthernecessarydoc(otherNecessary);
		}

		fddModel = fddRepository.save(fddModel);
		// mailsend
		emailUtil.sendStartupAppSubmitMail("", userModel.getId(), userModel.getName(), userModel.getEmail());

		responseDTO.setId(fddModel.getId());
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);

	}

	public ResponseEntity<StartupFddSection1DTO> startupFddSection1Get() {
		ResponseDTO response = new ResponseDTO();
		StartupFddSection1DTO startupFddSection1DTO = new StartupFddSection1DTO();
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {
			StartupFddDetailsModel fddModel = fddRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (fddModel != null) {
				startupFddSection1DTO = StartupFddSection1DTO.builder().id(fddModel.getId()).build();

				if (fddModel.getAlternatesoftwaredocname() != null
						&& !fddModel.getAlternatesoftwaredocname().isEmpty()) {

					String fileName = fddModel.getAlternatesoftwaredocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection1DTO.setAlternateSoftwareDocName(preSignedFileUrl);
						startupFddSection1DTO.setAlternateSoftwareDocURL(preSignedFileUrl);
						startupFddSection1DTO.setAlternateSoftwareDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed" + fileName);
					}
				}
				if (fddModel.getTieupdocname() != null && !fddModel.getTieupdocname().isEmpty()) {
					String fileName = fddModel.getTieupdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection1DTO.setTieUpDocName(preSignedFileUrl);
						startupFddSection1DTO.setTieUpDocURL(preSignedFileUrl);
						startupFddSection1DTO.setTieUpDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

				if (fddModel.getCustomerprofitdocname() != null && !fddModel.getCustomerprofitdocname().isEmpty()) {
					String fileName = fddModel.getCustomerprofitdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection1DTO.setCustomerProfitDocName(preSignedFileUrl);
						startupFddSection1DTO.setCustomerProfitDocURL(preSignedFileUrl);
						startupFddSection1DTO.setCustomerProfitDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

				if (fddModel.getResigneddirectorsdocname() != null
						&& !fddModel.getResigneddirectorsdocname().isEmpty()) {
					String fileName = fddModel.getResigneddirectorsdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection1DTO.setResignedDirectorsDocName(preSignedFileUrl);
						startupFddSection1DTO.setResignedDirectorsDocURL(preSignedFileUrl);
						startupFddSection1DTO.setResignedDirectorsDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

				if (fddModel.getBusinessplandocname() != null && !fddModel.getBusinessplandocname().isEmpty()) {
					String fileName = fddModel.getBusinessplandocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection1DTO.setBusinessPlanDocName(preSignedFileUrl);
						startupFddSection1DTO.setBusinessPlanDocURL(preSignedFileUrl);
						startupFddSection1DTO.setBusinessPlanDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

				if (fddModel.getCashflowstatementdocname() != null
						&& !fddModel.getCashflowstatementdocname().isEmpty()) {
					String fileName = fddModel.getCashflowstatementdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection1DTO.setCashFlowStatementDocName(preSignedFileUrl);
						startupFddSection1DTO.setCashFlowStatementDocURL(preSignedFileUrl);
						startupFddSection1DTO.setCashFlowStatementDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

				if (fddModel.getExistingfddreportdocname() != null
						&& !fddModel.getExistingfddreportdocname().isEmpty()) {
					String fileName = fddModel.getExistingfddreportdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection1DTO.setExistingFddReportDocName(preSignedFileUrl);
						startupFddSection1DTO.setExistingFddReportDocURL(preSignedFileUrl);
						startupFddSection1DTO.setExistingFddReportDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

				if (fddModel.getShadocname() != null && !fddModel.getShadocname().isEmpty()) {
					String fileName = fddModel.getShadocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection1DTO.setShaDocName(preSignedFileUrl);
						startupFddSection1DTO.setShaDocURL(preSignedFileUrl);
						startupFddSection1DTO.setShaDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}
				if (fddModel.getValuationcertificatedocname() != null
						&& !fddModel.getValuationcertificatedocname().isEmpty()) {
					String fileName = fddModel.getValuationcertificatedocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection1DTO.setValuationCertificateDocName(preSignedFileUrl);
						startupFddSection1DTO.setValuationCertificateDocURL(preSignedFileUrl);
						startupFddSection1DTO.setValuationCertificateDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}
				if (fddModel.getPhysicalverificationdocname() != null
						&& !fddModel.getPhysicalverificationdocname().isEmpty()) {
					String fileName = fddModel.getPhysicalverificationdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection1DTO.setPhysicalVerificationDocName(preSignedFileUrl);
						startupFddSection1DTO.setPhysicalVerificationDocURL(preSignedFileUrl);
						startupFddSection1DTO.setPhysicalVerificationDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

				if (fddModel.getPrioroperations() != null && fddModel.getPriorentity() != null
						&& (fddModel.getPrioroperations() == true && fddModel.getPriorentity() == true)) {
					if (fddModel.getOthernecessarydoc() != null && !fddModel.getOthernecessarydoc().isEmpty()) {
						String fileName = fddModel.getOthernecessarydoc();

						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupFddSection1DTO.setOtherNecessaryDocName(preSignedFileUrl);
							startupFddSection1DTO.setOtherNecessaryDocURL(preSignedFileUrl);
							startupFddSection1DTO.setOtherNecessaryDoc("something".getBytes());
						} else {
							logger.warn("Get Image File URL Failed: " + fileName);
						}
					}
				}
				if (fddModel.getPrioroperations() != null) {
					startupFddSection1DTO.setPriorOperations(fddModel.getPrioroperations());
				}
				if (fddModel.getPriorentity() != null) {
					startupFddSection1DTO.setPriorEntity(fddModel.getPriorentity());
				}
			}

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if (startupPartnerModel.getSelected() < 17 || startupPartnerModel.getSelected() == 19
						|| startupPartnerModel.getSelected() == 23) {
					startupFddSection1DTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				startupFddSection1DTO.setEditForm(startupApplicationModel.isEdit());
			}
//			startupFddSection1DTO.setEditForm(startupApplicationModel.isEdit());
			startupFddSection1DTO.setSuperEdit(startupApplicationModel.isSuperedit());
		}
		response.setResponseStatus("Success");
		startupFddSection1DTO.setResponse(response);
		return new ResponseEntity<StartupFddSection1DTO>(startupFddSection1DTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> startupFddSection2Save(StartupFddSection2DTO startupFddSection2DTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		StartupFddDetailsModel fddModel = fddRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

		String bankFacilityDoc = "";
		if (startupFddSection2DTO.getBankFacilityDoc() != null
				&& startupFddSection2DTO.getBankFacilityDoc().length > 0) {

			if (!Arrays.equals(startupFddSection2DTO.getBankFacilityDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection2DTO.getBankFacilityDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection2DTO.getBankFacilityDocName() != null) {
					if (startupFddSection2DTO.getBankFacilityDocName().isEmpty()
							|| !startupFddSection2DTO.getBankFacilityDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection2DTO.getBankFacilityDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					bankFacilityDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (bankFacilityDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getBankfacilitydocname() != null && !fddModel.getBankfacilitydocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getBankfacilitydocname(),
										startupFddSection2DTO.getBankFacilityDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn(
										"File Not Found to remove from AWS :: " + fddModel.getBankfacilitydocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					bankFacilityDoc = fddModel.getBankfacilitydocname();
				}
			}
		} else {
			if (fddModel != null) {
				bankFacilityDoc = fddModel.getBankfacilitydocname();
			}
		}

		String rentalAgreementDoc = "";
		if (startupFddSection2DTO.getRentalAgreementDoc() != null
				&& startupFddSection2DTO.getRentalAgreementDoc().length > 0) {

			if (!Arrays.equals(startupFddSection2DTO.getRentalAgreementDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection2DTO.getRentalAgreementDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection2DTO.getRentalAgreementDocName() != null) {
					if (startupFddSection2DTO.getRentalAgreementDocName().isEmpty()
							|| !startupFddSection2DTO.getRentalAgreementDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection2DTO.getRentalAgreementDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					rentalAgreementDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (rentalAgreementDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getRentalagreementdocname() != null
								&& !fddModel.getRentalagreementdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getRentalagreementdocname(),
										startupFddSection2DTO.getRentalAgreementDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn(
										"File Not Found to remove from AWS :: " + fddModel.getRentalagreementdocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					rentalAgreementDoc = fddModel.getRentalagreementdocname();
				}
			}
		} else {
			if (fddModel != null) {
				rentalAgreementDoc = fddModel.getRentalagreementdocname();
			}
		}
		String advancePolicyDoc = "";
		if (startupFddSection2DTO.getAdvancePolicyDoc() != null
				&& startupFddSection2DTO.getAdvancePolicyDoc().length > 0) {

			if (!Arrays.equals(startupFddSection2DTO.getAdvancePolicyDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection2DTO.getAdvancePolicyDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection2DTO.getAdvancePolicyDocName() != null) {
					if (startupFddSection2DTO.getAdvancePolicyDocName().isEmpty()
							|| !startupFddSection2DTO.getAdvancePolicyDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection2DTO.getAdvancePolicyDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					advancePolicyDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (advancePolicyDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getAdvancepolicydocname() != null
								&& !fddModel.getAdvancepolicydocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getAdvancepolicydocname(),
										startupFddSection2DTO.getAdvancePolicyDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn(
										"File Not Found to remove from AWS :: " + fddModel.getAdvancepolicydocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					advancePolicyDoc = fddModel.getAdvancepolicydocname();
				}
			}
		} else {
			if (fddModel != null) {
				advancePolicyDoc = fddModel.getAdvancepolicydocname();
			}
		}
		String esopDoc = "";
		if (startupFddSection2DTO.getEsopDoc() != null && startupFddSection2DTO.getEsopDoc().length > 0) {

			if (!Arrays.equals(startupFddSection2DTO.getEsopDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupFddSection2DTO.getEsopDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection2DTO.getEsopDocName() != null) {
					if (startupFddSection2DTO.getEsopDocName().isEmpty()
							|| !startupFddSection2DTO.getEsopDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection2DTO.getEsopDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					esopDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (esopDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getEsopdocname() != null && !fddModel.getEsopdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getEsopdocname(),
										startupFddSection2DTO.getEsopDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: " + fddModel.getEsopdocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					esopDoc = fddModel.getEsopdocname();
				}
			}
		} else {
			if (fddModel != null) {
				esopDoc = fddModel.getEsopdocname();
			}
		}

		String loanDeclarationDoc = "";
		if (startupFddSection2DTO.getLoanDeclarationDoc() != null
				&& startupFddSection2DTO.getLoanDeclarationDoc().length > 0) {

			if (!Arrays.equals(startupFddSection2DTO.getLoanDeclarationDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection2DTO.getLoanDeclarationDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection2DTO.getLoanDeclarationDocName() != null) {
					if (startupFddSection2DTO.getLoanDeclarationDocName().isEmpty()
							|| !startupFddSection2DTO.getLoanDeclarationDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection2DTO.getLoanDeclarationDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					loanDeclarationDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (loanDeclarationDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getLoandeclarationdocname() != null
								&& !fddModel.getLoandeclarationdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getLoandeclarationdocname(),
										startupFddSection2DTO.getLoanDeclarationDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn(
										"File Not Found to remove from AWS :: " + fddModel.getLoandeclarationdocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					loanDeclarationDoc = fddModel.getLoandeclarationdocname();
				}
			}
		} else {
			if (fddModel != null) {
				loanDeclarationDoc = fddModel.getLoandeclarationdocname();
			}
		}

		String liabilityClaimDoc = "";
		if (startupFddSection2DTO.getLiabilityClaimDoc() != null
				&& startupFddSection2DTO.getLiabilityClaimDoc().length > 0) {

			if (!Arrays.equals(startupFddSection2DTO.getLiabilityClaimDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection2DTO.getLiabilityClaimDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection2DTO.getLiabilityClaimDocName() != null) {
					if (startupFddSection2DTO.getLiabilityClaimDocName().isEmpty()
							|| !startupFddSection2DTO.getLiabilityClaimDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection2DTO.getLiabilityClaimDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					liabilityClaimDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (liabilityClaimDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getLiabilityclaimdocname() != null
								&& !fddModel.getLiabilityclaimdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getLiabilityclaimdocname(),
										startupFddSection2DTO.getLiabilityClaimDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn(
										"File Not Found to remove from AWS :: " + fddModel.getLiabilityclaimdocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					liabilityClaimDoc = fddModel.getLiabilityclaimdocname();
				}
			}
		} else {
			if (fddModel != null) {
				liabilityClaimDoc = fddModel.getLiabilityclaimdocname();
			}
		}
		String ongoingLitigationDoc = "";
		if (startupFddSection2DTO.getOngoingLitigationDoc() != null
				&& startupFddSection2DTO.getOngoingLitigationDoc().length > 0) {

			if (!Arrays.equals(startupFddSection2DTO.getOngoingLitigationDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection2DTO.getOngoingLitigationDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection2DTO.getOngoingLitigationDocName() != null) {
					if (startupFddSection2DTO.getOngoingLitigationDocName().isEmpty()
							|| !startupFddSection2DTO.getOngoingLitigationDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection2DTO.getOngoingLitigationDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					ongoingLitigationDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (ongoingLitigationDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getOngoinglitigationdocname() != null
								&& !fddModel.getOngoinglitigationdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getOngoinglitigationdocname(),
										startupFddSection2DTO.getOngoingLitigationDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fddModel.getOngoinglitigationdocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					ongoingLitigationDoc = fddModel.getOngoinglitigationdocname();
				}
			}
		} else {
			if (fddModel != null) {
				ongoingLitigationDoc = fddModel.getOngoinglitigationdocname();
			}
		}

		String pricingPolicyDoc = "";
		if (startupFddSection2DTO.getPricingPolicyDoc() != null
				&& startupFddSection2DTO.getPricingPolicyDoc().length > 0) {

			if (!Arrays.equals(startupFddSection2DTO.getPricingPolicyDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection2DTO.getPricingPolicyDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection2DTO.getPricingPolicyDocName() != null) {
					if (startupFddSection2DTO.getPricingPolicyDocName().isEmpty()
							|| !startupFddSection2DTO.getPricingPolicyDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection2DTO.getPricingPolicyDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					pricingPolicyDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (pricingPolicyDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getPricingpolicydocname() != null
								&& !fddModel.getPricingpolicydocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getPricingpolicydocname(),
										startupFddSection2DTO.getPricingPolicyDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn(
										"File Not Found to remove from AWS :: " + fddModel.getPricingpolicydocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					pricingPolicyDoc = fddModel.getPricingpolicydocname();
				}
			}
		} else {
			if (fddModel != null) {
				pricingPolicyDoc = fddModel.getPricingpolicydocname();
			}
		}

		String keyCustomerDoc = "";
		if (startupFddSection2DTO.getKeyCustomerDoc() != null && startupFddSection2DTO.getKeyCustomerDoc().length > 0) {

			if (!Arrays.equals(startupFddSection2DTO.getKeyCustomerDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupFddSection2DTO.getKeyCustomerDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection2DTO.getKeyCustomerDocName() != null) {
					if (startupFddSection2DTO.getKeyCustomerDocName().isEmpty()
							|| !startupFddSection2DTO.getKeyCustomerDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection2DTO.getKeyCustomerDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					keyCustomerDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (keyCustomerDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getKeycustomerdocname() != null && !fddModel.getKeycustomerdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getKeycustomerdocname(),
										startupFddSection2DTO.getKeyCustomerDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: " + fddModel.getKeycustomerdocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					keyCustomerDoc = fddModel.getKeycustomerdocname();
				}
			}
		} else {
			if (fddModel != null) {
				keyCustomerDoc = fddModel.getKeycustomerdocname();
			}
		}

		String internalControlSysDoc = "";
		if (startupFddSection2DTO.getInternalControlSysDoc() != null
				&& startupFddSection2DTO.getInternalControlSysDoc().length > 0) {

			if (!Arrays.equals(startupFddSection2DTO.getInternalControlSysDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection2DTO.getInternalControlSysDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection2DTO.getInternalControlSysDocName() != null) {
					if (startupFddSection2DTO.getInternalControlSysDocName().isEmpty()
							|| !startupFddSection2DTO.getInternalControlSysDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection2DTO.getInternalControlSysDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					internalControlSysDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (internalControlSysDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getInternalcontrolsysdocname() != null
								&& !fddModel.getInternalcontrolsysdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getInternalcontrolsysdocname(),
										startupFddSection2DTO.getInternalControlSysDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ fddModel.getInternalcontrolsysdocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					internalControlSysDoc = fddModel.getInternalcontrolsysdocname();
				}
			}
		} else {
			if (fddModel != null) {
				internalControlSysDoc = fddModel.getInternalcontrolsysdocname();
			}
		}

		String noticesDoc = "";
		if (startupFddSection2DTO.getNoticesDoc() != null && startupFddSection2DTO.getNoticesDoc().length > 0) {

			if (!Arrays.equals(startupFddSection2DTO.getNoticesDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupFddSection2DTO.getNoticesDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection2DTO.getNoticesDocName() != null) {
					if (startupFddSection2DTO.getNoticesDocName().isEmpty()
							|| !startupFddSection2DTO.getNoticesDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection2DTO.getNoticesDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					noticesDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (noticesDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getNoticesdocname() != null && !fddModel.getNoticesdocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getNoticesdocname(),
										startupFddSection2DTO.getNoticesDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: " + fddModel.getNoticesdocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					noticesDoc = fddModel.getNoticesdocname();
				}
			}
		} else {
			if (fddModel != null) {
				noticesDoc = fddModel.getNoticesdocname();
			}
		}
		String majorDisputeDoc = "";
		if (startupFddSection2DTO.getMajorDisputeDoc() != null
				&& startupFddSection2DTO.getMajorDisputeDoc().length > 0) {

			if (!Arrays.equals(startupFddSection2DTO.getMajorDisputeDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFddSection2DTO.getMajorDisputeDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupFddSection2DTO.getMajorDisputeDocName() != null) {
					if (startupFddSection2DTO.getMajorDisputeDocName().isEmpty()
							|| !startupFddSection2DTO.getMajorDisputeDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupFddSection2DTO.getMajorDisputeDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					majorDisputeDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"fdddocuments");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (majorDisputeDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (fddModel != null) {
						if (fddModel.getMajordisputedocname() != null && !fddModel.getMajordisputedocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(fddModel.getMajordisputedocname(),
										startupFddSection2DTO.getMajorDisputeDocName(), "fdddocuments");
							} catch (Exception e) {
								logger.warn(
										"File Not Found to remove from AWS :: " + fddModel.getMajordisputedocname());
							}
						}
					}
				}
			} else {
				if (fddModel != null) {
					majorDisputeDoc = fddModel.getMajordisputedocname();
				}
			}
		} else {
			if (fddModel != null) {
				majorDisputeDoc = fddModel.getMajordisputedocname();
			}
		}

		if (fddModel == null) {
			fddModel = StartupFddDetailsModel.builder().id(0).startupapplicationid(startupApplicationModel.getId())
					.createdby(userModel.getUsername()).bankfacilitydocname(bankFacilityDoc)
					.rentalagreementdocname(rentalAgreementDoc).advancepolicydocname(advancePolicyDoc)
					.esopdocname(esopDoc).loandeclarationdocname(loanDeclarationDoc)
					.liabilityclaimdocname(liabilityClaimDoc).ongoinglitigationdocname(ongoingLitigationDoc)
					.pricingpolicydocname(pricingPolicyDoc).keycustomerdocname(keyCustomerDoc)
					.internalcontrolsysdocname(internalControlSysDoc).noticesdocname(noticesDoc)
					.majordisputedocname(majorDisputeDoc).active(true).createdtime(ZonedDateTime.now()).modifiedby(null)
					.modifiedtime(null).build();
		} else {
			fddModel.setBankfacilitydocname(bankFacilityDoc);
			fddModel.setRentalagreementdocname(rentalAgreementDoc);
			fddModel.setAdvancepolicydocname(advancePolicyDoc);
			fddModel.setEsopdocname(esopDoc);
			fddModel.setLoandeclarationdocname(loanDeclarationDoc);
			fddModel.setLiabilityclaimdocname(liabilityClaimDoc);
			fddModel.setOngoinglitigationdocname(ongoingLitigationDoc);
			fddModel.setPricingpolicydocname(pricingPolicyDoc);
			fddModel.setKeycustomerdocname(keyCustomerDoc);
			fddModel.setInternalcontrolsysdocname(internalControlSysDoc);
			fddModel.setNoticesdocname(noticesDoc);
			fddModel.setMajordisputedocname(majorDisputeDoc);

			fddModel.setModifiedby(userModel.getUsername());
			fddModel.setModifiedtime(ZonedDateTime.now());
		}
		fddModel = fddRepository.save(fddModel);
		activityUtil.startupFddDetailsActivitySave(fddModel);
		// mailsend
		emailUtil.sendStartupAppSubmitMail("", userModel.getId(), userModel.getName(), userModel.getEmail());

		responseDTO.setId(fddModel.getId());
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);

	}

	public ResponseEntity<StartupFddSection2DTO> startupFddSection2Get() {

		ResponseDTO response = new ResponseDTO();
		StartupFddSection2DTO startupFddSection2DTO = new StartupFddSection2DTO();
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {
			StartupFddDetailsModel fddModel = fddRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (fddModel != null) {
				startupFddSection2DTO = StartupFddSection2DTO.builder().id(fddModel.getId()).build();

				if (fddModel.getBankfacilitydocname() != null && !fddModel.getBankfacilitydocname().isEmpty()) {
					String fileName = fddModel.getBankfacilitydocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection2DTO.setBankFacilityDocName(preSignedFileUrl);
						startupFddSection2DTO.setBankFacilityDocURL(preSignedFileUrl);
						startupFddSection2DTO.setBankFacilityDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

				if (fddModel.getRentalagreementdocname() != null && !fddModel.getRentalagreementdocname().isEmpty()) {
					String fileName = fddModel.getRentalagreementdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection2DTO.setRentalAgreementDocName(preSignedFileUrl);
						startupFddSection2DTO.setRentalAgreementDocURL(preSignedFileUrl);
						startupFddSection2DTO.setRentalAgreementDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

				if (fddModel.getAdvancepolicydocname() != null && !fddModel.getAdvancepolicydocname().isEmpty()) {
					String fileName = fddModel.getAdvancepolicydocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection2DTO.setAdvancePolicyDocName(preSignedFileUrl);
						startupFddSection2DTO.setAdvancePolicyDocURL(preSignedFileUrl);
						startupFddSection2DTO.setAdvancePolicyDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}
				if (fddModel.getEsopdocname() != null && !fddModel.getEsopdocname().isEmpty()) {
					String fileName = fddModel.getEsopdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection2DTO.setEsopDocName(preSignedFileUrl);
						startupFddSection2DTO.setEsopDocURL(preSignedFileUrl);
						startupFddSection2DTO.setEsopDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

				if (fddModel.getLoandeclarationdocname() != null && !fddModel.getLoandeclarationdocname().isEmpty()) {
					String fileName = fddModel.getLoandeclarationdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection2DTO.setLoanDeclarationDocName(preSignedFileUrl);
						startupFddSection2DTO.setLoanDeclarationDocURL(preSignedFileUrl);
						startupFddSection2DTO.setLoanDeclarationDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}
				if (fddModel.getLiabilityclaimdocname() != null && !fddModel.getLiabilityclaimdocname().isEmpty()) {
					String fileName = fddModel.getLiabilityclaimdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection2DTO.setLiabilityClaimDocName(preSignedFileUrl);
						startupFddSection2DTO.setLiabilityClaimDocURL(preSignedFileUrl);
						startupFddSection2DTO.setLiabilityClaimDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}
				if (fddModel.getOngoinglitigationdocname() != null
						&& !fddModel.getOngoinglitigationdocname().isEmpty()) {
					String fileName = fddModel.getOngoinglitigationdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection2DTO.setOngoingLitigationDocName(preSignedFileUrl);
						startupFddSection2DTO.setOngoingLitigationDocURL(preSignedFileUrl);
						startupFddSection2DTO.setOngoingLitigationDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

				if (fddModel.getPricingpolicydocname() != null && !fddModel.getPricingpolicydocname().isEmpty()) {
					String fileName = fddModel.getPricingpolicydocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection2DTO.setPricingPolicyDocName(preSignedFileUrl);
						startupFddSection2DTO.setPricingPolicyDocURL(preSignedFileUrl);
						startupFddSection2DTO.setPricingPolicyDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

				if (fddModel.getKeycustomerdocname() != null && !fddModel.getKeycustomerdocname().isEmpty()) {
					String fileName = fddModel.getKeycustomerdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection2DTO.setKeyCustomerDocName(preSignedFileUrl);
						startupFddSection2DTO.setKeyCustomerDocURL(preSignedFileUrl);
						startupFddSection2DTO.setKeyCustomerDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

				if (fddModel.getInternalcontrolsysdocname() != null
						&& !fddModel.getInternalcontrolsysdocname().isEmpty()) {
					String fileName = fddModel.getInternalcontrolsysdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection2DTO.setInternalControlSysDocName(preSignedFileUrl);
						startupFddSection2DTO.setInternalControlSysDocURL(preSignedFileUrl);
						startupFddSection2DTO.setInternalControlSysDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

				if (fddModel.getNoticesdocname() != null && !fddModel.getNoticesdocname().isEmpty()) {
					String fileName = fddModel.getNoticesdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection2DTO.setNoticesDocName(preSignedFileUrl);
						startupFddSection2DTO.setNoticesDocURL(preSignedFileUrl);
						startupFddSection2DTO.setNoticesDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

				if (fddModel.getMajordisputedocname() != null && !fddModel.getMajordisputedocname().isEmpty()) {
					String fileName = fddModel.getMajordisputedocname();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "fdddocuments", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupFddSection2DTO.setMajorDisputeDocName(preSignedFileUrl);
						startupFddSection2DTO.setMajorDisputeDocURL(preSignedFileUrl);
						startupFddSection2DTO.setMajorDisputeDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed: " + fileName);
					}
				}

			}

			List<StartupPatentsModel> startupPatentsModelList = startupPatentsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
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
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}
					return startupPatentsDTO;
				}).collect(Collectors.toList());

				startupFddSection2DTO.setPatents(startupPatentsDTOList);
			}

			StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
					.findByStartupidAndActive(startupApplicationModel.getId(), true);

			if (startupDocumentsModel != null && startupDocumentsModel.getCompanyloandoc() != null
					&& !startupDocumentsModel.getCompanyloandoc().isEmpty()) {

				String fileName = startupDocumentsModel.getCompanyloandoc();

				String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupFddSection2DTO.setCompanyLoanDocURL(preSignedFileUrl);
					startupFddSection2DTO.setCompanyLoanDocName(preSignedFileUrl);
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}
			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if (startupPartnerModel.getSelected() < 17 || startupPartnerModel.getSelected() == 19
						|| startupPartnerModel.getSelected() == 23) {
					startupFddSection2DTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				startupFddSection2DTO.setEditForm(startupApplicationModel.isEdit());
			}
//			startupFddSection2DTO.setEditForm(startupApplicationModel.isEdit());
			startupFddSection2DTO.setSuperEdit(startupApplicationModel.isSuperedit());
		}
		response.setResponseStatus("Success");
		startupFddSection2DTO.setResponse(response);
		return new ResponseEntity<StartupFddSection2DTO>(startupFddSection2DTO, HttpStatus.OK);

	}

	public ResponseEntity<StartupStatusDTO> startupClarificationStatusGet(Long id) {
		// TODO Auto-generated method stub
		StartupStatusDTO startupStatusDTO = new StartupStatusDTO();
		StartupPartnerModel startupPartnerModel = null;
		UserModel startupUserModel = null;
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(id, true);
		if (startupApplicationModel != null) {
			// For BDD
			startupPartnerModel = startupPartnerRepository.findByStartupidAndRoundAndFundContainsAndActive(id, 2,
					"scst", true);
			if (startupPartnerModel == null) {
				startupPartnerModel = startupPartnerRepository.findByStartupidAndRoundAndFundContainsAndActive(id, 1,
						"scst", true);
			}

			startupUserModel = userRepository.findByIdAndActive(id, true);
			if (startupPartnerModel != null) {

				List<AdditionalInfoHistoryModel> additionalInfoHistoryModelListScreening = additionalInforHistoryRepository
						.findByStatusAndUseridAndStartupidAndActive(1, userModel.getId(),
								startupPartnerModel.getStartupid(), true);
				if (additionalInfoHistoryModelListScreening != null
						&& additionalInfoHistoryModelListScreening.size() > 0) {
					startupStatusDTO.setAdditionalInfoRequested(true);
				}

				startupStatusDTO.setStatus(startupPartnerModel.getSelected());

				if (startupPartnerModel.getSelected() == 5) {
					List<StartupBddModel> starutpBDDList = startupBddRepository
							.findByStatusAndStartupidAndActiveAndRound(2, startupUserModel.getId(), true,
									"firstconnect");
					if (starutpBDDList != null && starutpBDDList.size() > 0) {
						startupStatusDTO.setBddSubmitButton(false);
					} else {
						starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(3,
								startupUserModel.getId(), true, "firstconnect");
						if (starutpBDDList != null && starutpBDDList.size() > 0) {
							startupStatusDTO.setBddSubmitButton(false);
						} else {
							List<BddConfigModel> bddConfigModelList = bddConfigRepository
									.findByActiveAndRoundAndTitleNotContains(true, "firstconnect", "Prior");
							starutpBDDList = startupBddRepository
									.findByStatusAndStartupidAndActiveAndRoundsAndBddconfigidNot(1,
											startupUserModel.getId(), true, "firstconnect", 300);

							if (bddConfigModelList != null && bddConfigModelList.size() > 0 && starutpBDDList != null
									&& starutpBDDList.size() == bddConfigModelList.size()) {
								startupStatusDTO.setBddSubmitButton(true);
							} else {
								startupStatusDTO.setBddSubmitButton(false);
							}
						}
					}

				} else if (startupPartnerModel.getSelected() == 28) {

					StartupEvaluationStatusModel startupEvaluationStatusModel = startupEvaluationStatusRepository
							.findByStartupidAndActive(startupUserModel.getId(), true);

					if (startupEvaluationStatusModel != null) {
						if (startupEvaluationStatusModel.getAdminapproved() == null) {
							startupStatusDTO.setScstadminBddApproveButton(true);
						} else if (startupEvaluationStatusModel.getAdminapproved() != null
								&& startupEvaluationStatusModel.getAdminapproved() == true) {
							startupStatusDTO.setScstadminBddRecommendedButton(true);
						} else if (startupEvaluationStatusModel.getAdminapproved() != null
								&& startupEvaluationStatusModel.getAdminapproved() == false) {
							startupStatusDTO.setScstadminBddRejectedButton(true);
						}

						if (startupEvaluationStatusModel.getHubapproved() == null) {
							startupStatusDTO.setHubadminBddApproveButton(true);
						} else if (startupEvaluationStatusModel.getHubapproved() != null
								&& startupEvaluationStatusModel.getHubapproved() == true) {
							startupStatusDTO.setHubadminBddRecommendedButton(true);
						} else if (startupEvaluationStatusModel.getHubapproved() != null
								&& startupEvaluationStatusModel.getHubapproved() == false) {
							startupStatusDTO.setHubadminBddRejectedButton(true);
						}
					} else {
						startupStatusDTO.setScstadminBddApproveButton(true);
						startupStatusDTO.setHubadminBddApproveButton(true);
					}
				} else if (startupPartnerModel.getSelected() == 4) {

					StartupEvaluationStatusModel startupEvaluationStatusModel = startupEvaluationStatusRepository
							.findByStartupidAndActive(startupUserModel.getId(), true);

					if (startupEvaluationStatusModel != null) {
						if (startupEvaluationStatusModel.getAdminapproved() != null) {
							if (startupEvaluationStatusModel.getAdminapproved() == false) {
								startupStatusDTO.setScstadminBddRejectedButton(true);
							} else {
								startupStatusDTO.setScstadminBddRecommendedButton(true);
							}
						}

						if (startupEvaluationStatusModel.getHubapproved() != null) {
							if (startupEvaluationStatusModel.getHubapproved() == false) {
								startupStatusDTO.setHubadminBddRejectedButton(true);
							} else {
								startupStatusDTO.setHubadminBddRecommendedButton(true);
							}
						}
					}
				} else if (startupPartnerModel.getSelected() == 8) {
					List<StartupBddModel> starutpBDDList = startupBddRepository
							.findByStatusAndStartupidAndActiveAndRound(2, startupUserModel.getId(), true, "deepdive");

					if (starutpBDDList != null && starutpBDDList.size() > 0) {
						startupStatusDTO.setBddDeepDiveSubmitButton(false);
					} else {
						int bddCount = 0;
//					int detailsCount = 0;
//					List<BddConfigModel> bddConfigModelList = bddConfigRepository.findByActiveAndTitleAndRound(true,
//							"Common", "deepdive");
//					detailsCount = bddConfigModelList.size();
//					bddConfigModelList = bddConfigRepository.findByActiveAndTitleAndRound(true,
//							startupApplicationModel.getEntitytype(), "deepdive");
//					if (bddConfigModelList != null) {
//						detailsCount = detailsCount + bddConfigModelList.size();
//					}
						starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(3,
								startupUserModel.getId(), true, "deepdive");
						if (starutpBDDList != null && starutpBDDList.size() > 0) {
							startupStatusDTO.setBddDeepDiveSubmitButton(false);
						} else {
							starutpBDDList = startupBddRepository
									.findByStatusAndStartupidAndActiveAndRoundAndBddconfigidNot(1,
											startupUserModel.getId(), true, "deepdive", 400);
							if (starutpBDDList != null && starutpBDDList.size() > 0) {
								List<BddConfigModel> bddConfigModelList = bddConfigRepository
										.findByActiveAndTitleAndRound(true, "Common", "deepdive");
								bddCount = bddConfigModelList.size();
								bddConfigModelList = bddConfigRepository.findByActiveAndTitleAndRound(true,
										startupApplicationModel.getEntitytype(), "deepdive");
								if (bddConfigModelList != null) {
									bddCount = bddCount + bddConfigModelList.size();
								}
//								if (startupApplicationModel != null) {
//									bddCount = dDCountService.getBddDeepDiveCount(startupApplicationModel);
//								}
								if (bddCount == starutpBDDList.size()) {
									startupStatusDTO.setBddDeepDiveSubmitButton(true);
								} else {
									startupStatusDTO.setBddDeepDiveSubmitButton(false);
								}
							}
						}
//					if (starutpBDDList != null && starutpBDDList.size() == bddCount) {
//						startupStatusDTO.setBddDeepDiveSubmitButton(true);
//					} else {
//						startupStatusDTO.setBddDeepDiveSubmitButton(false);
//					}
					}
				} else if (startupPartnerModel.getSelected() == 17) {

					List<StartupLddModel> starutpLDDList = startupLddRepository
							.findByStatusAndStartupidAndActiveAndRound(2, startupUserModel.getId(), true, "ldd");

					if (starutpLDDList != null && starutpLDDList.size() > 0) {
						startupStatusDTO.setLddSubmitButton(false);
					} else {
						starutpLDDList = startupLddRepository.findByStatusAndStartupidAndActiveAndRound(3,
								startupUserModel.getId(), true, "ldd");
						if (starutpLDDList != null && starutpLDDList.size() > 0) {
							startupStatusDTO.setLddSubmitButton(false);
						} else {
							List<LddConfigModel> lddConfigModelList = lddConfigRepository
									.findByActiveAndRoundAndTitleNotContains(true, "ldd", "prior");
							starutpLDDList = startupLddRepository.findByStatusAndStartupidAndActiveAndRounds(1,
									startupUserModel.getId(), true, "ldd");
							if (starutpLDDList != null && starutpLDDList.size() > 0) {
								if (lddConfigModelList != null && lddConfigModelList.size() == starutpLDDList.size()) {
									DocumentsModel lddDocumentsModel = documentsRepository
											.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "LDD-REPORT",
													true);
									if (lddDocumentsModel == null) {
										startupStatusDTO.setLddSubmitButton(true);
									} else {
										startupStatusDTO.setShowlddVerified(true);
									}
								} else {
									startupStatusDTO.setLddSubmitButton(false);
								}
							}
						}
					}

					List<StartupFddModel> starutpFDDList = startupFddRepository
							.findByStatusAndStartupidAndActiveAndRound(2, startupUserModel.getId(), true, "fdd");

					if (starutpFDDList != null && starutpFDDList.size() > 0) {
						startupStatusDTO.setFddSubmitButton(false);

					} else {
						starutpFDDList = startupFddRepository.findByStatusAndStartupidAndActiveAndRound(3,
								startupUserModel.getId(), true, "fdd");
						if (starutpFDDList != null && starutpFDDList.size() > 0) {
							startupStatusDTO.setFddSubmitButton(false);

						} else {
							starutpFDDList = startupFddRepository.findByStatusAndStartupidAndActiveAndRounds(1,
									startupUserModel.getId(), true, "fdd");

							if (starutpFDDList != null && starutpFDDList.size() > 0) {
//								if (startupApplicationModel != null) {
//									fddcount = dDCountService.getFddDetailsCount(startupApplicationModel);
//									prioritycount = dDCountService.getFddPriorityDocCount(startupApplicationModel);
//								}
//
//								fddcount = fddcount + prioritycount;

								List<FddConfigModel> fddConfigModelList = fddConfigRepository
										.findByActiveAndRoundAndTitleNotStartingWithPriorDigitsNative(true, "fdd");
								if (fddConfigModelList != null && fddConfigModelList.size() == starutpFDDList.size()) {
									DocumentsModel fddDocumentsModel = documentsRepository
											.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "FDD-REPORT",
													true);
									if (fddDocumentsModel == null) {
										startupStatusDTO.setFddSubmitButton(true);
									} else {
										startupStatusDTO.setShowfddVerified(true);
									}
								}
							} else {
								startupStatusDTO.setFddSubmitButton(false);
							}

						}
					}

				} else if (startupPartnerModel.getSelected() == 18) {
					DocumentsModel lddDocumentsModel = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "LDD-REPORT", true);
					DocumentsModel fddDocumentsModel = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "FDD-REPORT", true);
					if (lddDocumentsModel != null && fddDocumentsModel != null) {
						startupStatusDTO.setCpSubmitButton(true);
					} else {
						startupStatusDTO.setCpSubmitButton(false);
					}
				} else if (startupPartnerModel.getSelected() == 31) {
					DocumentsModel lddcpDocumentsModel = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "CP-LDD-REPORT", true);
					DocumentsModel fddcpDocumentsModel = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "CP-FDD-REPORT", true);

					if (lddcpDocumentsModel != null) {
						startupStatusDTO.setLddCpSubmitButton(false);
						startupStatusDTO.setLddCpCompleted(true);
					} else {
						startupStatusDTO.setLddCpSubmitButton(true);

						List<CPAdditionalInfoHistoryModel> additionalInfoHistoryModelList = cpAdditionalInforHistoryRepository
								.findByStatusAndStartupidAndTypeAndActive(1, startupPartnerModel.getStartupid(), "LDD",
										true);
						if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
							startupStatusDTO.setLddCpSubmitButton(false);
							startupStatusDTO.setAdditionalInfoLddCpRequested(true);
						} else {
							additionalInfoHistoryModelList = cpAdditionalInforHistoryRepository
									.findByStatusAndStartupidAndTypeAndActive(0, startupPartnerModel.getStartupid(),
											"LDD", true);
							if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
								startupStatusDTO.setLddCpSubmitButton(false);
							} else {
								additionalInfoHistoryModelList = cpAdditionalInforHistoryRepository
										.findByStatusAndStartupidAndTypeAndActive(4, startupPartnerModel.getStartupid(),
												"LDD", true);
								if (additionalInfoHistoryModelList != null
										&& additionalInfoHistoryModelList.size() > 0) {
									startupStatusDTO.setLddCpSubmitButton(false);
								}
							}
						}
					}
					if (fddcpDocumentsModel != null) {
						startupStatusDTO.setFddCpSubmitButton(false);
						startupStatusDTO.setFddCpCompleted(true);
					} else {
						startupStatusDTO.setFddCpSubmitButton(true);
						List<CPAdditionalInfoHistoryModel> additionalInfoHistoryModelList = cpAdditionalInforHistoryRepository
								.findByStatusAndStartupidAndTypeAndActive(1, startupPartnerModel.getStartupid(), "FDD",
										true);
						if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
							startupStatusDTO.setFddCpSubmitButton(false);
							startupStatusDTO.setAdditionalInfoFddCpRequested(true);
						} else {
							additionalInfoHistoryModelList = cpAdditionalInforHistoryRepository
									.findByStatusAndStartupidAndTypeAndActive(0, startupPartnerModel.getStartupid(),
											"FDD", true);
							if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
								startupStatusDTO.setFddCpSubmitButton(false);
							} else {
								additionalInfoHistoryModelList = cpAdditionalInforHistoryRepository
										.findByStatusAndStartupidAndTypeAndActive(4, startupPartnerModel.getStartupid(),
												"FDD", true);
								if (additionalInfoHistoryModelList != null
										&& additionalInfoHistoryModelList.size() > 0) {
									startupStatusDTO.setFddCpSubmitButton(false);
								}
							}
						}
					}

				} else if (startupPartnerModel.getSelected() == 24) {
					startupStatusDTO.setCsSubmitButton(true);
				} else if (startupPartnerModel.getSelected() == 32) {
					DocumentsModel lddcpDocumentsModel = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "CS-LDD-REPORT", true);
					DocumentsModel fddcpDocumentsModel = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "CS-FDD-REPORT", true);
					if (lddcpDocumentsModel != null) {
						startupStatusDTO.setLddCsSubmitButton(false);
					} else {
						startupStatusDTO.setLddCsSubmitButton(true);
					}
					if (fddcpDocumentsModel != null) {
						startupStatusDTO.setFddCsSubmitButton(false);
					} else {
						startupStatusDTO.setFddCsSubmitButton(true);
					}

				}

				if (startupPartnerModel.getSelected() > 5) {
					long roleid = 0;
					if (userModel != null) {
						roleid = userModel.getRoleid();
					}
					List<String> reportTypes = new ArrayList<>();
					if (roleid == 9 || roleid == 8 || roleid == 14 || roleid == 15 || roleid == 11) {
						reportTypes = Arrays.asList("FIRSTCONNECT-REPORT", "DEEPDIVE-REPORT", "IC-REPORT", "PSC-REPORT",
								"LDD-REPORT", "FDD-REPORT", "CP-FDD-REPORT", "CP-LDD-REPORT", "CS-LDD-REPORT",
								"CS-FDD-REPORT");
					} else if (roleid == 10) {
						reportTypes = Arrays.asList("FIRSTCONNECT-REPORT", "DEEPDIVE-REPORT");
					} else if (roleid == 12) {
						reportTypes = Arrays.asList("FIRSTCONNECT-REPORT", "DEEPDIVE-REPORT", "IC-REPORT");
					} else if (roleid == 13) {
						reportTypes = Arrays.asList("FIRSTCONNECT-REPORT", "DEEPDIVE-REPORT", "IC-REPORT",
								"PSC-REPORT");
					}
					List<ReportCommentDTO> reportCommentDTOList = new ArrayList<>();
					if (reportTypes != null && reportTypes.size() > 0) {
						for (String type : reportTypes) {
							ReportCommentDTO reportCommentDTO = new ReportCommentDTO();
							DocumentsModel documentsModel = documentsRepository
									.findByParentidAndTypeAndActive(startupPartnerModel.getId(), type, true);
							if (documentsModel != null) {
								if (documentsModel.getName() != null && !documentsModel.getName().isEmpty()) {

									String fileName = documentsModel.getName();

									String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
									if (!preSignedFileUrl.isEmpty()) {
										if (!preSignedFileUrl.isEmpty()) {
											if (type.equalsIgnoreCase("FIRSTCONNECT-REPORT")) {
												startupStatusDTO.setBddFirstConnectReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("BDD Team (First Connect)");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("DEEPDIVE-REPORT")) {
												startupStatusDTO.setBddDeepDiveReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("BDD Team (Deep Dive)");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("IC-REPORT")) {
												startupStatusDTO.setIcReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("IC Team");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("PSC-REPORT")) {
												startupStatusDTO.setPscReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("PSC Team");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("LDD-REPORT")) {
												startupStatusDTO.setLddReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("LDD Team");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("FDD-REPORT")) {
												startupStatusDTO.setFddReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("FDD Team");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("CP-FDD-REPORT")) {
												startupStatusDTO.setCpFddReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("FDD Team (CP)");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("CP-LDD-REPORT")) {
												startupStatusDTO.setCpLddReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("LDD Team (CP)");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("CS-FDD-REPORT")) {
												startupStatusDTO.setCsFddReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("FDD Team (CS)");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("CS-LDD-REPORT")) {
												startupStatusDTO.setCsLddReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("LDD Team (CS)");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											reportCommentDTOList.add(reportCommentDTO);
										}
									} else {
										logger.warn("Get Image File URL Failed " + fileName);
									}
								}
							}
						}
					}
					startupStatusDTO.setReportComments(reportCommentDTOList);
				}

				boolean enableValidation = true;
				List<AdditionalInfoHistoryModel> additionalInfoHistoryModelList = additionalInforHistoryRepository
						.findByStatusAndUseridAndStartupidAndActive(1, startupPartnerModel.getPartnerorinvestorid(),
								startupPartnerModel.getStartupid(), true);
				if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
					enableValidation = false;
				} else {
					additionalInfoHistoryModelList = additionalInforHistoryRepository
							.findByStatusAndUseridAndStartupidAndActive(0, startupPartnerModel.getPartnerorinvestorid(),
									startupPartnerModel.getStartupid(), true);
					if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
						enableValidation = false;
					}
				}
				startupStatusDTO.setEnableValidation(enableValidation);
//				List<Long> bddConfigIdList = Arrays.asList(300L, 400L);

				List<StartupBddModel> starutpBDDList = startupBddRepository
						.findByStatusAndStartupidAndActiveAndRoundAndBddconfigidNot(3, startupUserModel.getId(), true,
								"firstconnect", 300);
				if (starutpBDDList != null && starutpBDDList.size() > 0) {
					startupStatusDTO.setBddClarificationRequested(true);
				}
				starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndBddconfigid(3,
						startupUserModel.getId(), true, 300);
				if (starutpBDDList != null && starutpBDDList.size() > 0) {
					startupStatusDTO.setGeneralBddadditionalInfoRequested(true);
				}

				starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndBddconfigid(3,
						startupUserModel.getId(), true, 400);
				if (starutpBDDList != null && starutpBDDList.size() > 0) {
					startupStatusDTO.setGeneralBddDDadditionalInfoRequested(true);
				}

				starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRoundAndBddconfigidNot(3,
						startupUserModel.getId(), true, "deepdive", 400);
				if (starutpBDDList != null && starutpBDDList.size() > 0) {
					startupStatusDTO.setBddDDClarificationRequested(true);
				}
//
//				List<StartupBddModel> starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(3,
//						id, true, "firstconnect");
//				if (starutpBDDList != null && starutpBDDList.size() > 0) {
//					startupStatusDTO.setBddClarificationRequested(true);
//				}
//
//				starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(3, id, true,
//						"deepdive");
//				if (starutpBDDList != null && starutpBDDList.size() > 0) {
//					startupStatusDTO.setBddDDClarificationRequested(true);
//				}

				List<StartupLddModel> starutpLDDList = startupLddRepository.findByStatusAndStartupidAndActiveAndRound(3,
						id, true, "ldd");
				if (starutpLDDList != null && starutpLDDList.size() > 0) {
					startupStatusDTO.setLddClarificationRequested(true);
				}

				List<StartupFddModel> starutpfDDList = startupFddRepository.findByStatusAndStartupidAndActiveAndRound(3,
						id, true, "fdd");
				if (starutpfDDList != null && starutpfDDList.size() > 0) {
					startupStatusDTO.setFddClarificationRequested(true);
				}
				startupStatusDTO.setManuallyUpdated(startupPartnerModel.isManuallyupdated());
			}
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		startupStatusDTO.setResponse(response);
		return new ResponseEntity<StartupStatusDTO>(startupStatusDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupStatusDTO> startupClarificationStatusGetV2(Long id) {
		// TODO Auto-generated method stub
		StartupStatusDTO startupStatusDTO = new StartupStatusDTO();
		StartupPartnerModel startupPartnerModel = null;
		UserModel startupUserModel = null;
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(id, true);
		if (startupApplicationModel != null) {
			// For BDD
			startupPartnerModel = startupPartnerRepository.findByStartupidAndRoundAndFundContainsAndActive(id, 2,
					"scst", true);
			if (startupPartnerModel == null) {
				startupPartnerModel = startupPartnerRepository.findByStartupidAndRoundAndFundContainsAndActive(id, 1,
						"scst", true);
			}

			startupUserModel = userRepository.findByIdAndActive(id, true);
			if (startupPartnerModel != null) {

				List<AdditionalInfoHistoryModel> additionalInfoHistoryModelListScreening = additionalInforHistoryRepository
						.findByStatusAndUseridAndStartupidAndActive(1, userModel.getId(),
								startupPartnerModel.getStartupid(), true);
				if (additionalInfoHistoryModelListScreening != null
						&& additionalInfoHistoryModelListScreening.size() > 0) {
					startupStatusDTO.setAdditionalInfoRequested(true);
				}

				startupStatusDTO.setStatus(startupPartnerModel.getSelected());

				if (startupPartnerModel.getSelected() == 5) {
					List<StartupBddModel> starutpBDDList = startupBddRepository
							.findByStatusAndStartupidAndActiveAndRound(2, startupUserModel.getId(), true,
									"firstconnect");
					if (starutpBDDList != null && starutpBDDList.size() > 0) {
						startupStatusDTO.setBddSubmitButton(false);
					} else {
						starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(3,
								startupUserModel.getId(), true, "firstconnect");
						if (starutpBDDList != null && starutpBDDList.size() > 0) {
							startupStatusDTO.setBddSubmitButton(false);
						} else {
							List<BddConfigModel> bddConfigModelList = bddConfigRepository
									.findByActiveAndRoundAndTitleNotContains(true, "firstconnect", "Prior");
							starutpBDDList = startupBddRepository
									.findByStatusAndStartupidAndActiveAndRoundsAndBddconfigidNot(1,
											startupUserModel.getId(), true, "firstconnect", 300);

							if (bddConfigModelList != null && bddConfigModelList.size() > 0 && starutpBDDList != null
									&& starutpBDDList.size() == bddConfigModelList.size()) {
								startupStatusDTO.setBddSubmitButton(true);
							} else {
								startupStatusDTO.setBddSubmitButton(false);
							}
						}
					}

				} else if (startupPartnerModel.getSelected() == 28) {

					StartupEvaluationStatusModel startupEvaluationStatusModel = startupEvaluationStatusRepository
							.findByStartupidAndActive(startupUserModel.getId(), true);

					if (startupEvaluationStatusModel != null) {
						if (startupEvaluationStatusModel.getAdminapproved() == null) {
							startupStatusDTO.setScstadminBddApproveButton(true);
						} else if (startupEvaluationStatusModel.getAdminapproved() != null
								&& startupEvaluationStatusModel.getAdminapproved() == true) {
							startupStatusDTO.setScstadminBddRecommendedButton(true);
						} else if (startupEvaluationStatusModel.getAdminapproved() != null
								&& startupEvaluationStatusModel.getAdminapproved() == false) {
							startupStatusDTO.setScstadminBddRejectedButton(true);
						}

						if (startupEvaluationStatusModel.getHubapproved() == null) {
							startupStatusDTO.setHubadminBddApproveButton(true);
						} else if (startupEvaluationStatusModel.getHubapproved() != null
								&& startupEvaluationStatusModel.getHubapproved() == true) {
							startupStatusDTO.setHubadminBddRecommendedButton(true);
						} else if (startupEvaluationStatusModel.getHubapproved() != null
								&& startupEvaluationStatusModel.getHubapproved() == false) {
							startupStatusDTO.setHubadminBddRejectedButton(true);
						}
					} else {
						startupStatusDTO.setScstadminBddApproveButton(true);
						startupStatusDTO.setHubadminBddApproveButton(true);
					}
				} else if (startupPartnerModel.getSelected() == 4) {

					StartupEvaluationStatusModel startupEvaluationStatusModel = startupEvaluationStatusRepository
							.findByStartupidAndActive(startupUserModel.getId(), true);

					if (startupEvaluationStatusModel != null) {
						if (startupEvaluationStatusModel.getAdminapproved() != null) {
							if (startupEvaluationStatusModel.getAdminapproved() == false) {
								startupStatusDTO.setScstadminBddRejectedButton(true);
							} else {
								startupStatusDTO.setScstadminBddRecommendedButton(true);
							}
						}

						if (startupEvaluationStatusModel.getHubapproved() != null) {
							if (startupEvaluationStatusModel.getHubapproved() == false) {
								startupStatusDTO.setHubadminBddRejectedButton(true);
							} else {
								startupStatusDTO.setHubadminBddRecommendedButton(true);
							}
						}
					}
				} else if (startupPartnerModel.getSelected() == 8) {
					List<StartupBddModel> starutpBDDList = startupBddRepository
							.findByStatusAndStartupidAndActiveAndRound(2, startupUserModel.getId(), true, "deepdive");

					if (starutpBDDList != null && starutpBDDList.size() > 0) {
						startupStatusDTO.setBddDeepDiveSubmitButton(false);
					} else {
						int bddCount = 0;
//					int detailsCount = 0;
//					List<BddConfigModel> bddConfigModelList = bddConfigRepository.findByActiveAndTitleAndRound(true,
//							"Common", "deepdive");
//					detailsCount = bddConfigModelList.size();
//					bddConfigModelList = bddConfigRepository.findByActiveAndTitleAndRound(true,
//							startupApplicationModel.getEntitytype(), "deepdive");
//					if (bddConfigModelList != null) {
//						detailsCount = detailsCount + bddConfigModelList.size();
//					}
						starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(3,
								startupUserModel.getId(), true, "deepdive");
						if (starutpBDDList != null && starutpBDDList.size() > 0) {
							startupStatusDTO.setBddDeepDiveSubmitButton(false);
						} else {
							starutpBDDList = startupBddRepository
									.findByStatusAndStartupidAndActiveAndRoundAndBddconfigidNot(1,
											startupUserModel.getId(), true, "deepdive", 400);
							if (starutpBDDList != null && starutpBDDList.size() > 0) {
								List<BddConfigModel> bddConfigModelList = bddConfigRepository
										.findByActiveAndTitleAndRound(true, "Common", "deepdive");
								bddCount = bddConfigModelList.size();
								bddConfigModelList = bddConfigRepository.findByActiveAndTitleAndRound(true,
										startupApplicationModel.getEntitytype(), "deepdive");
								if (bddConfigModelList != null) {
									bddCount = bddCount + bddConfigModelList.size();
								}
//								if (startupApplicationModel != null) {
//									bddCount = dDCountService.getBddDeepDiveCount(startupApplicationModel);
//								}
								if (bddCount == starutpBDDList.size()) {
									startupStatusDTO.setBddDeepDiveSubmitButton(true);
								} else {
									startupStatusDTO.setBddDeepDiveSubmitButton(false);
								}
							}
						}
//					if (starutpBDDList != null && starutpBDDList.size() == bddCount) {
//						startupStatusDTO.setBddDeepDiveSubmitButton(true);
//					} else {
//						startupStatusDTO.setBddDeepDiveSubmitButton(false);
//					}
					}
				} else if (startupPartnerModel.getSelected() == 17) {

					List<StartupLddModel> starutpLDDList = startupLddRepository
							.findByStatusAndStartupidAndActiveAndRound(2, startupUserModel.getId(), true, "ldd");

					if (starutpLDDList != null && starutpLDDList.size() > 0) {
						startupStatusDTO.setLddSubmitButton(false);
					} else {
						starutpLDDList = startupLddRepository.findByStatusAndStartupidAndActiveAndRound(3,
								startupUserModel.getId(), true, "ldd");
						if (starutpLDDList != null && starutpLDDList.size() > 0) {
							startupStatusDTO.setLddSubmitButton(false);
						} else {
							long lddCount = 0;
							List<LddConfigModel> lddConfigModelList = lddConfigRepository
									.findByActiveAndRoundAndEntitytypeAndTitleNotContains(true, "ldd", "Common",
											"prior");
							if (lddConfigModelList != null && lddConfigModelList.size() > 0) {
								lddCount = lddCount + lddConfigModelList.size();
							}
							if (startupApplicationModel != null
									&& startupApplicationModel.getEntitytype().equalsIgnoreCase("Private Limited")) {
								lddConfigModelList = lddConfigRepository
										.findByActiveAndRoundAndEntitytypeAndTitleNotContains(true, "ldd",
												"PrivateLimited", "prior");
								if (lddConfigModelList != null && lddConfigModelList.size() > 0) {
									lddCount = lddCount + lddConfigModelList.size();
								}
							}
							if (startupApplicationModel != null
									&& startupApplicationModel.getEntitytype().equalsIgnoreCase("LLP")) {
								lddConfigModelList = lddConfigRepository
										.findByActiveAndRoundAndEntitytypeAndTitleNotContains(true, "ldd", "LLP",
												"prior");
								if (lddConfigModelList != null && lddConfigModelList.size() > 0) {
									lddCount = lddCount + lddConfigModelList.size();
								}
							}
							starutpLDDList = startupLddRepository.findByStatusAndStartupidAndActiveAndRounds(1,
									startupUserModel.getId(), true, "ldd");
							if (starutpLDDList != null && starutpLDDList.size() > 0) {
								if (lddCount == starutpLDDList.size()) {
									DocumentsModel lddDocumentsModel = documentsRepository
											.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "LDD-REPORT",
													true);
									if (lddDocumentsModel == null) {
										startupStatusDTO.setLddSubmitButton(true);
									} else {
										startupStatusDTO.setShowlddVerified(true);
									}
								} else {
									startupStatusDTO.setLddSubmitButton(false);
								}
							}
						}
					}

					List<StartupFddModel> starutpFDDList = startupFddRepository
							.findByStatusAndStartupidAndActiveAndRound(2, startupUserModel.getId(), true, "fdd");

					if (starutpFDDList != null && starutpFDDList.size() > 0) {
						startupStatusDTO.setFddSubmitButton(false);

					} else {
						starutpFDDList = startupFddRepository.findByStatusAndStartupidAndActiveAndRound(3,
								startupUserModel.getId(), true, "fdd");
						if (starutpFDDList != null && starutpFDDList.size() > 0) {
							startupStatusDTO.setFddSubmitButton(false);

						} else {
							starutpFDDList = startupFddRepository.findByStatusAndStartupidAndActiveAndRounds(1,
									startupUserModel.getId(), true, "fdd");

							if (starutpFDDList != null && starutpFDDList.size() > 0) {
//								if (startupApplicationModel != null) {
//									fddcount = dDCountService.getFddDetailsCount(startupApplicationModel);
//									prioritycount = dDCountService.getFddPriorityDocCount(startupApplicationModel);
//								}
//
//								fddcount = fddcount + prioritycount;

								List<FddConfigModel> fddConfigModelList = fddConfigRepository
										.findByActiveAndRoundAndTitleNotStartingWithPriorDigitsNative(true, "fdd");
								if (fddConfigModelList != null && fddConfigModelList.size() == starutpFDDList.size()) {
									DocumentsModel fddDocumentsModel = documentsRepository
											.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "FDD-REPORT",
													true);
									if (fddDocumentsModel == null) {
										startupStatusDTO.setFddSubmitButton(true);
									} else {
										startupStatusDTO.setShowfddVerified(true);
									}
								}
							} else {
								startupStatusDTO.setFddSubmitButton(false);
							}

						}
					}

				} else if (startupPartnerModel.getSelected() == 18) {
					DocumentsModel lddDocumentsModel = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "LDD-REPORT", true);
					DocumentsModel fddDocumentsModel = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "FDD-REPORT", true);
					if (lddDocumentsModel != null && fddDocumentsModel != null) {
						startupStatusDTO.setCpSubmitButton(true);
					} else {
						startupStatusDTO.setCpSubmitButton(false);
					}
				} else if (startupPartnerModel.getSelected() == 31) {
					DocumentsModel lddcpDocumentsModel = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "CP-LDD-REPORT", true);
					DocumentsModel fddcpDocumentsModel = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "CP-FDD-REPORT", true);

					if (lddcpDocumentsModel != null) {
						startupStatusDTO.setLddCpSubmitButton(false);
						startupStatusDTO.setLddCpCompleted(true);
					} else {
						startupStatusDTO.setLddCpSubmitButton(true);

						List<CPAdditionalInfoHistoryModel> additionalInfoHistoryModelList = cpAdditionalInforHistoryRepository
								.findByStatusAndStartupidAndTypeAndActive(1, startupPartnerModel.getStartupid(), "LDD",
										true);
						if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
							startupStatusDTO.setLddCpSubmitButton(false);
							startupStatusDTO.setAdditionalInfoLddCpRequested(true);
						} else {
							additionalInfoHistoryModelList = cpAdditionalInforHistoryRepository
									.findByStatusAndStartupidAndTypeAndActive(0, startupPartnerModel.getStartupid(),
											"LDD", true);
							if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
								startupStatusDTO.setLddCpSubmitButton(false);
							} else {
								additionalInfoHistoryModelList = cpAdditionalInforHistoryRepository
										.findByStatusAndStartupidAndTypeAndActive(4, startupPartnerModel.getStartupid(),
												"LDD", true);
								if (additionalInfoHistoryModelList != null
										&& additionalInfoHistoryModelList.size() > 0) {
									startupStatusDTO.setLddCpSubmitButton(false);
								}
							}
						}
					}
					if (fddcpDocumentsModel != null) {
						startupStatusDTO.setFddCpSubmitButton(false);
						startupStatusDTO.setFddCpCompleted(true);
					} else {
						startupStatusDTO.setFddCpSubmitButton(true);
						List<CPAdditionalInfoHistoryModel> additionalInfoHistoryModelList = cpAdditionalInforHistoryRepository
								.findByStatusAndStartupidAndTypeAndActive(1, startupPartnerModel.getStartupid(), "FDD",
										true);
						if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
							startupStatusDTO.setFddCpSubmitButton(false);
							startupStatusDTO.setAdditionalInfoFddCpRequested(true);
						} else {
							additionalInfoHistoryModelList = cpAdditionalInforHistoryRepository
									.findByStatusAndStartupidAndTypeAndActive(0, startupPartnerModel.getStartupid(),
											"FDD", true);
							if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
								startupStatusDTO.setFddCpSubmitButton(false);
							} else {
								additionalInfoHistoryModelList = cpAdditionalInforHistoryRepository
										.findByStatusAndStartupidAndTypeAndActive(4, startupPartnerModel.getStartupid(),
												"FDD", true);
								if (additionalInfoHistoryModelList != null
										&& additionalInfoHistoryModelList.size() > 0) {
									startupStatusDTO.setFddCpSubmitButton(false);
								}
							}
						}
					}

				} else if (startupPartnerModel.getSelected() == 24) {
					startupStatusDTO.setCsSubmitButton(true);
				} else if (startupPartnerModel.getSelected() == 32) {
					DocumentsModel lddcpDocumentsModel = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "CS-LDD-REPORT", true);
					DocumentsModel fddcpDocumentsModel = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "CS-FDD-REPORT", true);
					if (lddcpDocumentsModel != null) {
						startupStatusDTO.setLddCsSubmitButton(false);
					} else {
						startupStatusDTO.setLddCsSubmitButton(true);
					}
					if (fddcpDocumentsModel != null) {
						startupStatusDTO.setFddCsSubmitButton(false);
					} else {
						startupStatusDTO.setFddCsSubmitButton(true);
					}

				}

				if (startupPartnerModel.getSelected() > 5) {
					long roleid = 0;
					if (userModel != null) {
						roleid = userModel.getRoleid();
					}
					List<String> reportTypes = new ArrayList<>();
					if (roleid == 9 || roleid == 8 || roleid == 14 || roleid == 15 || roleid == 11) {
						reportTypes = Arrays.asList("FIRSTCONNECT-REPORT", "DEEPDIVE-REPORT", "IC-REPORT", "PSC-REPORT",
								"LDD-REPORT", "FDD-REPORT", "CP-FDD-REPORT", "CP-LDD-REPORT", "CS-LDD-REPORT",
								"CS-FDD-REPORT");
					} else if (roleid == 10) {
						reportTypes = Arrays.asList("FIRSTCONNECT-REPORT", "DEEPDIVE-REPORT");
					} else if (roleid == 12) {
						reportTypes = Arrays.asList("FIRSTCONNECT-REPORT", "DEEPDIVE-REPORT", "IC-REPORT");
					} else if (roleid == 13) {
						reportTypes = Arrays.asList("FIRSTCONNECT-REPORT", "DEEPDIVE-REPORT", "IC-REPORT",
								"PSC-REPORT");
					}
					List<ReportCommentDTO> reportCommentDTOList = new ArrayList<>();
					if (reportTypes != null && reportTypes.size() > 0) {
						for (String type : reportTypes) {
							ReportCommentDTO reportCommentDTO = new ReportCommentDTO();
							DocumentsModel documentsModel = documentsRepository
									.findByParentidAndTypeAndActive(startupPartnerModel.getId(), type, true);
							if (documentsModel != null) {
								if (documentsModel.getName() != null && !documentsModel.getName().isEmpty()) {

									String fileName = documentsModel.getName();

									String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
									if (!preSignedFileUrl.isEmpty()) {
										if (!preSignedFileUrl.isEmpty()) {
											if (type.equalsIgnoreCase("FIRSTCONNECT-REPORT")) {
												startupStatusDTO.setBddFirstConnectReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("BDD Team (First Connect)");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("DEEPDIVE-REPORT")) {
												startupStatusDTO.setBddDeepDiveReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("BDD Team (Deep Dive)");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("IC-REPORT")) {
												startupStatusDTO.setIcReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("IC Team");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("PSC-REPORT")) {
												startupStatusDTO.setPscReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("PSC Team");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("LDD-REPORT")) {
												startupStatusDTO.setLddReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("LDD Team");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("FDD-REPORT")) {
												startupStatusDTO.setFddReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("FDD Team");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("CP-FDD-REPORT")) {
												startupStatusDTO.setCpFddReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("FDD Team (CP)");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("CP-LDD-REPORT")) {
												startupStatusDTO.setCpLddReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("LDD Team (CP)");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("CS-FDD-REPORT")) {
												startupStatusDTO.setCsFddReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("FDD Team (CS)");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											if (type.equalsIgnoreCase("CS-LDD-REPORT")) {
												startupStatusDTO.setCsLddReportDoc(preSignedFileUrl);
												reportCommentDTO.setReportType("LDD Team (CS)");
												reportCommentDTO.setComment(documentsModel.getComments());
											}
											reportCommentDTOList.add(reportCommentDTO);
										}
									} else {
										logger.warn("Get Image File URL Failed " + fileName);
									}
								}
							}
						}
					}
					startupStatusDTO.setReportComments(reportCommentDTOList);
				}

				boolean enableValidation = true;
				List<AdditionalInfoHistoryModel> additionalInfoHistoryModelList = additionalInforHistoryRepository
						.findByStatusAndUseridAndStartupidAndActive(1, startupPartnerModel.getPartnerorinvestorid(),
								startupPartnerModel.getStartupid(), true);
				if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
					enableValidation = false;
				} else {
					additionalInfoHistoryModelList = additionalInforHistoryRepository
							.findByStatusAndUseridAndStartupidAndActive(0, startupPartnerModel.getPartnerorinvestorid(),
									startupPartnerModel.getStartupid(), true);
					if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
						enableValidation = false;
					}
				}
				startupStatusDTO.setEnableValidation(enableValidation);
//				List<Long> bddConfigIdList = Arrays.asList(300L, 400L);

				List<StartupBddModel> starutpBDDList = startupBddRepository
						.findByStatusAndStartupidAndActiveAndRoundAndBddconfigidNot(3, startupUserModel.getId(), true,
								"firstconnect", 300);
				if (starutpBDDList != null && starutpBDDList.size() > 0) {
					startupStatusDTO.setBddClarificationRequested(true);
				}
				starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndBddconfigid(3,
						startupUserModel.getId(), true, 300);
				if (starutpBDDList != null && starutpBDDList.size() > 0) {
					startupStatusDTO.setGeneralBddadditionalInfoRequested(true);
				}

				starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndBddconfigid(3,
						startupUserModel.getId(), true, 400);
				if (starutpBDDList != null && starutpBDDList.size() > 0) {
					startupStatusDTO.setGeneralBddDDadditionalInfoRequested(true);
				}

				starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRoundAndBddconfigidNot(3,
						startupUserModel.getId(), true, "deepdive", 400);
				if (starutpBDDList != null && starutpBDDList.size() > 0) {
					startupStatusDTO.setBddDDClarificationRequested(true);
				}
//
//				List<StartupBddModel> starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(3,
//						id, true, "firstconnect");
//				if (starutpBDDList != null && starutpBDDList.size() > 0) {
//					startupStatusDTO.setBddClarificationRequested(true);
//				}
//
//				starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(3, id, true,
//						"deepdive");
//				if (starutpBDDList != null && starutpBDDList.size() > 0) {
//					startupStatusDTO.setBddDDClarificationRequested(true);
//				}

				List<StartupLddModel> starutpLDDList = startupLddRepository.findByStatusAndStartupidAndActiveAndRound(3,
						id, true, "ldd");
				if (starutpLDDList != null && starutpLDDList.size() > 0) {
					startupStatusDTO.setLddClarificationRequested(true);
				}

				List<StartupFddModel> starutpfDDList = startupFddRepository.findByStatusAndStartupidAndActiveAndRound(3,
						id, true, "fdd");
				if (starutpfDDList != null && starutpfDDList.size() > 0) {
					startupStatusDTO.setFddClarificationRequested(true);
				}
				startupStatusDTO.setManuallyUpdated(startupPartnerModel.isManuallyupdated());
			}
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		startupStatusDTO.setResponse(response);
		return new ResponseEntity<StartupStatusDTO>(startupStatusDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupEvaluationStatusDTO> startupClarificationEvaluationStatusGet(
			StartupEvaluationStatusDTO startupEvaluationStatusDTO) {
		boolean enableEvaluation = true;
		List<AdditionalInfoHistoryModel> additionalInfoHistoryModelList = additionalInforHistoryRepository
				.findByStatusAndUseridAndStartupidAndActive(1, startupEvaluationStatusDTO.getUserId(),
						startupEvaluationStatusDTO.getStartupId(), true);
		if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
			enableEvaluation = false;
		} else {
			additionalInfoHistoryModelList = additionalInforHistoryRepository
					.findByStatusAndUseridAndStartupidAndActive(0, startupEvaluationStatusDTO.getUserId(),
							startupEvaluationStatusDTO.getStartupId(), true);

			if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
				enableEvaluation = false;
			}
		}
		startupEvaluationStatusDTO.setEnableEvaluation(enableEvaluation);
		return new ResponseEntity<StartupEvaluationStatusDTO>(startupEvaluationStatusDTO, HttpStatus.OK);
	}

}