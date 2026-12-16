package com.startuptn.tanfund.service.implementation;

import java.io.ByteArrayInputStream;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.dto.InvestmentCPDocumentsDTO;
import com.startuptn.tanfund.dto.InvestmentCSDocumentsDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.entitymodel.InvestmentCPDocumentsModel;
import com.startuptn.tanfund.entitymodel.InvestmentCSDocumentsModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.InvestmentCPDocumentsRepository;
import com.startuptn.tanfund.repository.InvestmentCSDocumentsRepository;
import com.startuptn.tanfund.repository.StartupApplicationRepository;
import com.startuptn.tanfund.repository.StartupPartnerRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.service.InvestmentDocumentsService;
import com.startuptn.tanfund.util.AWSUtil;

@Service
public class InvestmentDocumentsServiceImpl implements InvestmentDocumentsService {

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private InvestmentCPDocumentsRepository investmentCPDocumentsRepository;

	@Autowired
	private InvestmentCSDocumentsRepository investmentCSDocumentsRepository;

	@Autowired
	private StartupApplicationRepository startupApplicationRepository;

	@Autowired
	private StartupPartnerRepository startupPartnerRepository;

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public ResponseEntity<ResponseDTO> cpSave(InvestmentCPDocumentsDTO investmentCPDocumentsDTO) {

		try {
			UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

			InvestmentCPDocumentsModel investmentCPDocumentsModel = investmentCPDocumentsRepository
					.findByIdAndActive(investmentCPDocumentsDTO.getId(), true);

			String bankAccountDetailsDoc = "";
			if (investmentCPDocumentsDTO.getBankAccountDetailsDoc() != null
					&& investmentCPDocumentsDTO.getBankAccountDetailsDoc().length > 0) {

				if (!Arrays.equals(investmentCPDocumentsDTO.getBankAccountDetailsDoc(), "something".getBytes())) {
					ByteArrayInputStream targetStream = new ByteArrayInputStream(
							investmentCPDocumentsDTO.getBankAccountDetailsDoc());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (investmentCPDocumentsDTO.getBankAccountDetailsDocName() != null) {
						if (investmentCPDocumentsDTO.getBankAccountDetailsDocName().isEmpty()
								|| !investmentCPDocumentsDTO.getBankAccountDetailsDocName().contains(".")) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}
					} else {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}

					String fullFileName = investmentCPDocumentsDTO.getBankAccountDetailsDocName();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];
					String fileFormat = fileArray[1];

					try {
						bankAccountDetailsDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
								"documents");
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}

					if (bankAccountDetailsDoc.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					} else {
						if (investmentCPDocumentsModel != null) {
							if (investmentCPDocumentsModel.getBankaccountdetailsdoc() != null
									&& !investmentCPDocumentsModel.getBankaccountdetailsdoc().isEmpty()) {
								try {
									awsUtil.copyAndTrashBucketObject(
											investmentCPDocumentsModel.getBankaccountdetailsdoc(),
											investmentCPDocumentsDTO.getBankAccountDetailsDocName(), "documents");
								} catch (Exception e) {
									logger.warn("File Not Found to remove from AWS :: "
											+ investmentCPDocumentsModel.getBankaccountdetailsdoc());
								}
							}
						}
					}
				} else {
					if (investmentCPDocumentsModel != null) {
						bankAccountDetailsDoc = investmentCPDocumentsModel.getBankaccountdetailsdoc();
					}
				}
			} else {
				if (investmentCPDocumentsModel != null) {
					bankAccountDetailsDoc = investmentCPDocumentsModel.getBankaccountdetailsdoc();
				}
			}

			String fundSanctionLetterDoc = "";
			if (investmentCPDocumentsDTO.getFundSanctionLetterDoc() != null
					&& investmentCPDocumentsDTO.getFundSanctionLetterDoc().length > 0) {

				if (!Arrays.equals(investmentCPDocumentsDTO.getFundSanctionLetterDoc(), "something".getBytes())) {
					ByteArrayInputStream targetStream = new ByteArrayInputStream(
							investmentCPDocumentsDTO.getFundSanctionLetterDoc());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (investmentCPDocumentsDTO.getFundSanctionLetterDocName() != null) {
						if (investmentCPDocumentsDTO.getFundSanctionLetterDocName().isEmpty()
								|| !investmentCPDocumentsDTO.getFundSanctionLetterDocName().contains(".")) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}
					} else {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}

					String fullFileName = investmentCPDocumentsDTO.getFundSanctionLetterDocName();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];
					String fileFormat = fileArray[1];

					try {
						fundSanctionLetterDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
								"documents");
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}

					if (fundSanctionLetterDoc.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					} else {
						if (investmentCPDocumentsModel != null) {
							if (investmentCPDocumentsModel.getFundsanctionletterdoc() != null
									&& !investmentCPDocumentsModel.getFundsanctionletterdoc().isEmpty()) {
								try {
									awsUtil.copyAndTrashBucketObject(
											investmentCPDocumentsModel.getFundsanctionletterdoc(),
											investmentCPDocumentsDTO.getFundSanctionLetterDocName(), "documents");
								} catch (Exception e) {
									logger.warn("File Not Found to remove from AWS :: "
											+ investmentCPDocumentsModel.getFundsanctionletterdoc());
								}
							}
						}
					}
				} else {
					if (investmentCPDocumentsModel != null) {
						fundSanctionLetterDoc = investmentCPDocumentsModel.getFundsanctionletterdoc();
					}
				}
			} else {
				if (investmentCPDocumentsModel != null) {
					fundSanctionLetterDoc = investmentCPDocumentsModel.getFundsanctionletterdoc();
				}
			}

			String fundSanctionLetterAccDoc = "";
			if (investmentCPDocumentsDTO.getFundSanctionAccLetterDoc() != null
					&& investmentCPDocumentsDTO.getFundSanctionAccLetterDoc().length > 0) {

				if (!Arrays.equals(investmentCPDocumentsDTO.getFundSanctionAccLetterDoc(), "something".getBytes())) {
					ByteArrayInputStream targetStream = new ByteArrayInputStream(
							investmentCPDocumentsDTO.getFundSanctionAccLetterDoc());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (investmentCPDocumentsDTO.getFundSanctionAccLetterDocName() != null) {
						if (investmentCPDocumentsDTO.getFundSanctionAccLetterDocName().isEmpty()
								|| !investmentCPDocumentsDTO.getFundSanctionAccLetterDocName().contains(".")) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}
					} else {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}

					String fullFileName = investmentCPDocumentsDTO.getFundSanctionAccLetterDocName();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];
					String fileFormat = fileArray[1];

					try {
						fundSanctionLetterAccDoc = awsUtil.saveFile(targetStream, fileName, fileFormat,
								userModel.getId(), "documents");
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}

					if (fundSanctionLetterAccDoc.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					} else {
						if (investmentCPDocumentsModel != null) {
							if (investmentCPDocumentsModel.getFundsanctionaccletterdoc() != null
									&& !investmentCPDocumentsModel.getFundsanctionaccletterdoc().isEmpty()) {
								try {
									awsUtil.copyAndTrashBucketObject(
											investmentCPDocumentsModel.getFundsanctionaccletterdoc(),
											investmentCPDocumentsDTO.getFundSanctionAccLetterDocName(), "documents");
								} catch (Exception e) {
									logger.warn("File Not Found to remove from AWS :: "
											+ investmentCPDocumentsModel.getFundsanctionaccletterdoc());
								}
							}
						}
					}
				} else {
					if (investmentCPDocumentsModel != null) {
						fundSanctionLetterAccDoc = investmentCPDocumentsModel.getFundsanctionaccletterdoc();
					}
				}
			} else {
				if (investmentCPDocumentsModel != null) {
					fundSanctionLetterAccDoc = investmentCPDocumentsModel.getFundsanctionaccletterdoc();
				}
			}

			String pas4AndPas5CpDoc = "";
			if (investmentCPDocumentsDTO.getPas4AndPas5CpDoc() != null
					&& investmentCPDocumentsDTO.getPas4AndPas5CpDoc().length > 0) {

				if (!Arrays.equals(investmentCPDocumentsDTO.getPas4AndPas5CpDoc(), "something".getBytes())) {
					ByteArrayInputStream targetStream = new ByteArrayInputStream(
							investmentCPDocumentsDTO.getPas4AndPas5CpDoc());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (investmentCPDocumentsDTO.getPas4AndPas5CpDocName() != null) {
						if (investmentCPDocumentsDTO.getPas4AndPas5CpDocName().isEmpty()
								|| !investmentCPDocumentsDTO.getPas4AndPas5CpDocName().contains(".")) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}
					} else {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}

					String fullFileName = investmentCPDocumentsDTO.getPas4AndPas5CpDocName();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];
					String fileFormat = fileArray[1];

					try {
						pas4AndPas5CpDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
								"documents");
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}

					if (pas4AndPas5CpDoc.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					} else {
						if (investmentCPDocumentsModel != null) {
							if (investmentCPDocumentsModel.getPas4andpas5cpdoc() != null
									&& !investmentCPDocumentsModel.getPas4andpas5cpdoc().isEmpty()) {
								try {
									awsUtil.copyAndTrashBucketObject(investmentCPDocumentsModel.getPas4andpas5cpdoc(),
											investmentCPDocumentsDTO.getPas4AndPas5CpDocName(), "documents");
								} catch (Exception e) {
									logger.warn("File Not Found to remove from AWS :: "
											+ investmentCPDocumentsModel.getPas4andpas5cpdoc());
								}
							}
						}
					}
				} else {
					if (investmentCPDocumentsModel != null) {
						pas4AndPas5CpDoc = investmentCPDocumentsModel.getPas4andpas5cpdoc();
					}
				}
			} else {
				if (investmentCPDocumentsModel != null) {
					pas4AndPas5CpDoc = investmentCPDocumentsModel.getPas4andpas5cpdoc();
				}
			}

			String mgt14FiledDoc = "";
			if (investmentCPDocumentsDTO.getMgt14FiledDoc() != null
					&& investmentCPDocumentsDTO.getMgt14FiledDoc().length > 0) {

				if (!Arrays.equals(investmentCPDocumentsDTO.getMgt14FiledDoc(), "something".getBytes())) {
					ByteArrayInputStream targetStream = new ByteArrayInputStream(
							investmentCPDocumentsDTO.getMgt14FiledDoc());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (investmentCPDocumentsDTO.getMgt14FiledDocName() != null) {
						if (investmentCPDocumentsDTO.getMgt14FiledDocName().isEmpty()
								|| !investmentCPDocumentsDTO.getMgt14FiledDocName().contains(".")) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}
					} else {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}

					String fullFileName = investmentCPDocumentsDTO.getMgt14FiledDocName();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];
					String fileFormat = fileArray[1];

					try {
						mgt14FiledDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
								"documents");
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}

					if (mgt14FiledDoc.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					} else {
						if (investmentCPDocumentsModel != null) {
							if (investmentCPDocumentsModel.getMgt14fileddoc() != null
									&& !investmentCPDocumentsModel.getMgt14fileddoc().isEmpty()) {
								try {
									awsUtil.copyAndTrashBucketObject(investmentCPDocumentsModel.getMgt14fileddoc(),
											investmentCPDocumentsDTO.getMgt14FiledDocName(), "documents");
								} catch (Exception e) {
									logger.warn("File Not Found to remove from AWS :: "
											+ investmentCPDocumentsModel.getMgt14fileddoc());
								}
							}
						}
					}
				} else {
					if (investmentCPDocumentsModel != null) {
						mgt14FiledDoc = investmentCPDocumentsModel.getMgt14fileddoc();
					}
				}
			} else {
				if (investmentCPDocumentsModel != null) {
					mgt14FiledDoc = investmentCPDocumentsModel.getMgt14fileddoc();
				}
			}

			String indemnityBondsDoc = "";
			if (investmentCPDocumentsDTO.getIndemnityBondsDoc() != null
					&& investmentCPDocumentsDTO.getIndemnityBondsDoc().length > 0) {

				if (!Arrays.equals(investmentCPDocumentsDTO.getIndemnityBondsDoc(), "something".getBytes())) {
					ByteArrayInputStream targetStream = new ByteArrayInputStream(
							investmentCPDocumentsDTO.getIndemnityBondsDoc());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (investmentCPDocumentsDTO.getIndemnityBondsDocName() != null) {
						if (investmentCPDocumentsDTO.getIndemnityBondsDocName().isEmpty()
								|| !investmentCPDocumentsDTO.getIndemnityBondsDocName().contains(".")) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}
					} else {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}

					String fullFileName = investmentCPDocumentsDTO.getIndemnityBondsDocName();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];
					String fileFormat = fileArray[1];

					try {
						indemnityBondsDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
								"documents");
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}

					if (indemnityBondsDoc.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					} else {
						if (investmentCPDocumentsModel != null) {
							if (investmentCPDocumentsModel.getIndemnitybondsdoc() != null
									&& !investmentCPDocumentsModel.getIndemnitybondsdoc().isEmpty()) {
								try {
									awsUtil.copyAndTrashBucketObject(investmentCPDocumentsModel.getIndemnitybondsdoc(),
											investmentCPDocumentsDTO.getIndemnityBondsDocName(), "documents");
								} catch (Exception e) {
									logger.warn("File Not Found to remove from AWS :: "
											+ investmentCPDocumentsModel.getIndemnitybondsdoc());
								}
							}
						}
					}
				} else {
					if (investmentCPDocumentsModel != null) {
						indemnityBondsDoc = investmentCPDocumentsModel.getIndemnitybondsdoc();
					}
				}
			} else {
				if (investmentCPDocumentsModel != null) {
					indemnityBondsDoc = investmentCPDocumentsModel.getIndemnitybondsdoc();
				}
			}

			investmentCPDocumentsModel = InvestmentCPDocumentsModel.builder()
					.id(investmentCPDocumentsModel != null ? investmentCPDocumentsModel.getId() : 0)
					.startupid(userModel.getId()).bankaccountdetailsdoc(bankAccountDetailsDoc)
					.fundsanctionletterdoc(fundSanctionLetterDoc).fundsanctionaccletterdoc(fundSanctionLetterAccDoc)
					.pas4andpas5cpdoc(pas4AndPas5CpDoc).mgt14fileddoc(mgt14FiledDoc)
					.indemnitybondsdoc(indemnityBondsDoc).active(true)
					.createdby(investmentCPDocumentsModel != null ? investmentCPDocumentsModel.getCreatedby()
							: userModel.getUsername())
					.createdtimestamp(
							investmentCPDocumentsModel != null ? investmentCPDocumentsModel.getCreatedtimestamp()
									: ZonedDateTime.now())
					.modifiedby(investmentCPDocumentsModel != null ? userModel.getUsername() : null)
					.modifiedtimestamp(investmentCPDocumentsModel != null ? ZonedDateTime.now() : null).build();

			investmentCPDocumentsRepository.save(investmentCPDocumentsModel);

		} catch (Exception e) {
			e.printStackTrace();
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.CREATED);
	}

	public ResponseEntity<InvestmentCPDocumentsDTO> cpGet() {

		InvestmentCPDocumentsDTO investmentCPDocumentsDTO = new InvestmentCPDocumentsDTO();
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		InvestmentCPDocumentsModel investmentCPDocumentsModel = investmentCPDocumentsRepository
				.findByStartupidAndActive(userModel.getId(), true);
		if (investmentCPDocumentsModel != null) {
			investmentCPDocumentsDTO.setId(investmentCPDocumentsModel.getId());
			investmentCPDocumentsDTO.setStartupId(investmentCPDocumentsModel.getStartupid());

			Map<String, String> fileNameMap = Stream
					.of(Map.entry("BankAccountDetails", investmentCPDocumentsModel.getBankaccountdetailsdoc()),
							Map.entry("FundSanctionLetter", investmentCPDocumentsModel.getFundsanctionletterdoc()),
							Map.entry("FundSanctionAccLetter",
									investmentCPDocumentsModel.getFundsanctionaccletterdoc()),
							Map.entry("Pas4AndPas5CPDoc", investmentCPDocumentsModel.getPas4andpas5cpdoc()),
							Map.entry("MGT14FiledDoc", investmentCPDocumentsModel.getMgt14fileddoc()),
							Map.entry("IndemnityBondsDoc", investmentCPDocumentsModel.getIndemnitybondsdoc()))
					.filter(entry -> Objects.nonNull(entry.getValue()) && !entry.getValue().isEmpty())
					.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

			Map<String, String> fileNameAndLink = awsUtil.getPreSignedFilesUsingBucket(5, "documents", fileNameMap);

			byte[] staticByteArray = "something".getBytes();

			String bankAccountDetails = fileNameAndLink.get("BankAccountDetails") != null
					? fileNameAndLink.get("BankAccountDetails")
					: null;
			if (bankAccountDetails != null) {
				investmentCPDocumentsDTO.setBankAccountDetailsDocName(bankAccountDetails);
				investmentCPDocumentsDTO.setBankAccountDetailsDocURL(bankAccountDetails);
				investmentCPDocumentsDTO.setBankAccountDetailsDoc(staticByteArray);
			}

			String fundSanctionLetter = fileNameAndLink.get("FundSanctionLetter") != null
					? fileNameAndLink.get("FundSanctionLetter")
					: null;
			if (fundSanctionLetter != null) {
				investmentCPDocumentsDTO.setFundSanctionLetterDocName(fundSanctionLetter);
				investmentCPDocumentsDTO.setFundSanctionLetterDocURL(fundSanctionLetter);
				investmentCPDocumentsDTO.setFundSanctionLetterDoc(staticByteArray);
			}

			String fundSanctionAccLetter = fileNameAndLink.get("FundSanctionAccLetter") != null
					? fileNameAndLink.get("FundSanctionAccLetter")
					: null;
			if (fundSanctionAccLetter != null) {
				investmentCPDocumentsDTO.setFundSanctionAccLetterDocName(fundSanctionAccLetter);
				investmentCPDocumentsDTO.setFundSanctionAccLetterDocURL(fundSanctionAccLetter);
				investmentCPDocumentsDTO.setFundSanctionAccLetterDoc(staticByteArray);
			}

			String pas4AndPas5CPDoc = fileNameAndLink.get("Pas4AndPas5CPDoc") != null
					? fileNameAndLink.get("Pas4AndPas5CPDoc")
					: null;
			if (pas4AndPas5CPDoc != null) {
				investmentCPDocumentsDTO.setPas4AndPas5CpDocName(pas4AndPas5CPDoc);
				investmentCPDocumentsDTO.setPas4AndPas5CpDocURL(pas4AndPas5CPDoc);
				investmentCPDocumentsDTO.setPas4AndPas5CpDoc(staticByteArray);
			}

			String mgt14FiledDoc = fileNameAndLink.get("MGT14FiledDoc") != null ? fileNameAndLink.get("MGT14FiledDoc")
					: null;
			if (mgt14FiledDoc != null) {
				investmentCPDocumentsDTO.setMgt14FiledDocName(mgt14FiledDoc);
				investmentCPDocumentsDTO.setMgt14FiledDocURL(mgt14FiledDoc);
				investmentCPDocumentsDTO.setMgt14FiledDoc(staticByteArray);
			}

			String indemnityBondsDoc = fileNameAndLink.get("IndemnityBondsDoc") != null
					? fileNameAndLink.get("IndemnityBondsDoc")
					: null;
			if (indemnityBondsDoc != null) {
				investmentCPDocumentsDTO.setIndemnityBondsDocName(indemnityBondsDoc);
				investmentCPDocumentsDTO.setIndemnityBondsDocURL(indemnityBondsDoc);
				investmentCPDocumentsDTO.setIndemnityBondsDoc(staticByteArray);
			}
		}
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationModel != null) {
			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if (startupPartnerModel.getSelected() == 20 || startupPartnerModel.getSelected() == 23) {
					investmentCPDocumentsDTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				investmentCPDocumentsDTO.setEditForm(startupApplicationModel.isEdit());
			}
			investmentCPDocumentsDTO.setSuperEdit(startupApplicationModel.isSuperedit());
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		investmentCPDocumentsDTO.setResponse(response);

		return new ResponseEntity<InvestmentCPDocumentsDTO>(investmentCPDocumentsDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> csSave(InvestmentCSDocumentsDTO investmentCSDocumentsDTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		InvestmentCSDocumentsModel investmentCSDocumentsModel = investmentCSDocumentsRepository
				.findByIdAndActive(investmentCSDocumentsDTO.getId(), true);

		String ccdStampingTran1Doc = "";
		if (investmentCSDocumentsDTO.getCcdStampingTran1Doc() != null
				&& investmentCSDocumentsDTO.getCcdStampingTran1Doc().length > 0) {

			if (!Arrays.equals(investmentCSDocumentsDTO.getCcdStampingTran1Doc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						investmentCSDocumentsDTO.getCcdStampingTran1Doc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (investmentCSDocumentsDTO.getCcdStampingTran1DocName() != null) {
					if (investmentCSDocumentsDTO.getCcdStampingTran1DocName().isEmpty()
							|| !investmentCSDocumentsDTO.getCcdStampingTran1DocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = investmentCSDocumentsDTO.getCcdStampingTran1DocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					ccdStampingTran1Doc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"documents");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (ccdStampingTran1Doc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (investmentCSDocumentsModel != null) {
						if (investmentCSDocumentsModel.getCcdstampingtran1doc() != null
								&& !investmentCSDocumentsModel.getCcdstampingtran1doc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(investmentCSDocumentsModel.getCcdstampingtran1doc(),
										investmentCSDocumentsDTO.getCcdStampingTran1DocName(), "documents");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ investmentCSDocumentsModel.getCcdstampingtran1doc());
							}
						}
					}
				}
			} else {
				if (investmentCSDocumentsModel != null) {
					ccdStampingTran1Doc = investmentCSDocumentsModel.getCcdstampingtran1doc();
				}
			}
		} else {
			if (investmentCSDocumentsModel != null) {
				ccdStampingTran1Doc = investmentCSDocumentsModel.getCcdstampingtran1doc();
			}
		}

		String debentureCertificateTran1Doc = "";
		if (investmentCSDocumentsDTO.getDebentureCertificateTran1Doc() != null
				&& investmentCSDocumentsDTO.getDebentureCertificateTran1Doc().length > 0) {

			if (!Arrays.equals(investmentCSDocumentsDTO.getDebentureCertificateTran1Doc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						investmentCSDocumentsDTO.getDebentureCertificateTran1Doc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (investmentCSDocumentsDTO.getDebentureCertificateTran1DocName() != null) {
					if (investmentCSDocumentsDTO.getDebentureCertificateTran1DocName().isEmpty()
							|| !investmentCSDocumentsDTO.getDebentureCertificateTran1DocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = investmentCSDocumentsDTO.getDebentureCertificateTran1DocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					debentureCertificateTran1Doc = awsUtil.saveFile(targetStream, fileName, fileFormat,
							userModel.getId(), "documents");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (debentureCertificateTran1Doc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (investmentCSDocumentsModel != null) {
						if (investmentCSDocumentsModel.getDebenturecertificatetran1doc() != null
								&& !investmentCSDocumentsModel.getDebenturecertificatetran1doc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(
										investmentCSDocumentsModel.getDebenturecertificatetran1doc(),
										investmentCSDocumentsDTO.getDebentureCertificateTran1DocName(), "documents");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ investmentCSDocumentsModel.getDebenturecertificatetran1doc());
							}
						}
					}
				}
			} else {
				if (investmentCSDocumentsModel != null) {
					debentureCertificateTran1Doc = investmentCSDocumentsModel.getDebenturecertificatetran1doc();
				}
			}
		} else {
			if (investmentCSDocumentsModel != null) {
				debentureCertificateTran1Doc = investmentCSDocumentsModel.getDebenturecertificatetran1doc();
			}
		}

		String amendedAOAAndROCCopyDoc = "";
		if (investmentCSDocumentsDTO.getAmendedAOAAndROCCopyDoc() != null
				&& investmentCSDocumentsDTO.getAmendedAOAAndROCCopyDoc().length > 0) {

			if (!Arrays.equals(investmentCSDocumentsDTO.getAmendedAOAAndROCCopyDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						investmentCSDocumentsDTO.getAmendedAOAAndROCCopyDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (investmentCSDocumentsDTO.getAmendedAOAAndROCCopyDocName() != null) {
					if (investmentCSDocumentsDTO.getAmendedAOAAndROCCopyDocName().isEmpty()
							|| !investmentCSDocumentsDTO.getAmendedAOAAndROCCopyDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = investmentCSDocumentsDTO.getAmendedAOAAndROCCopyDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					amendedAOAAndROCCopyDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"documents");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (amendedAOAAndROCCopyDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (investmentCSDocumentsModel != null) {
						if (investmentCSDocumentsModel.getAmendedaoaandroccopydoc() != null
								&& !investmentCSDocumentsModel.getAmendedaoaandroccopydoc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(
										investmentCSDocumentsModel.getAmendedaoaandroccopydoc(),
										investmentCSDocumentsDTO.getAmendedAOAAndROCCopyDocName(), "documents");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ investmentCSDocumentsModel.getAmendedaoaandroccopydoc());
							}
						}
					}
				}
			} else {
				if (investmentCSDocumentsModel != null) {
					amendedAOAAndROCCopyDoc = investmentCSDocumentsModel.getAmendedaoaandroccopydoc();
				}
			}
		} else {
			if (investmentCSDocumentsModel != null) {
				amendedAOAAndROCCopyDoc = investmentCSDocumentsModel.getAmendedaoaandroccopydoc();
			}
		}

		String mgt14FilingCopyDoc = "";
		if (investmentCSDocumentsDTO.getMgt14FilingCopyDoc() != null
				&& investmentCSDocumentsDTO.getMgt14FilingCopyDoc().length > 0) {

			if (!Arrays.equals(investmentCSDocumentsDTO.getMgt14FilingCopyDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						investmentCSDocumentsDTO.getMgt14FilingCopyDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (investmentCSDocumentsDTO.getMgt14FilingCopyDocName() != null) {
					if (investmentCSDocumentsDTO.getMgt14FilingCopyDocName().isEmpty()
							|| !investmentCSDocumentsDTO.getMgt14FilingCopyDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = investmentCSDocumentsDTO.getMgt14FilingCopyDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					mgt14FilingCopyDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"documents");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (mgt14FilingCopyDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (investmentCSDocumentsModel != null) {
						if (investmentCSDocumentsModel.getMgt14filingcopydoc() != null
								&& !investmentCSDocumentsModel.getMgt14filingcopydoc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(investmentCSDocumentsModel.getMgt14filingcopydoc(),
										investmentCSDocumentsDTO.getMgt14FilingCopyDocName(), "documents");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ investmentCSDocumentsModel.getMgt14filingcopydoc());
							}
						}
					}
				}
			} else {
				if (investmentCSDocumentsModel != null) {
					mgt14FilingCopyDoc = investmentCSDocumentsModel.getMgt14filingcopydoc();
				}
			}
		} else {
			if (investmentCSDocumentsModel != null) {
				mgt14FilingCopyDoc = investmentCSDocumentsModel.getMgt14filingcopydoc();
			}
		}

		String angelTaxExemptionDoc = "";
		if (investmentCSDocumentsDTO.getAngelTaxExemptionDoc() != null
				&& investmentCSDocumentsDTO.getAngelTaxExemptionDoc().length > 0) {

			if (!Arrays.equals(investmentCSDocumentsDTO.getAngelTaxExemptionDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						investmentCSDocumentsDTO.getAngelTaxExemptionDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (investmentCSDocumentsDTO.getAngelTaxExemptionDocName() != null) {
					if (investmentCSDocumentsDTO.getAngelTaxExemptionDocName().isEmpty()
							|| !investmentCSDocumentsDTO.getAngelTaxExemptionDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = investmentCSDocumentsDTO.getAngelTaxExemptionDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					angelTaxExemptionDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"documents");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (angelTaxExemptionDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (investmentCSDocumentsModel != null) {
						if (investmentCSDocumentsModel.getAngeltaxexemptiondoc() != null
								&& !investmentCSDocumentsModel.getAngeltaxexemptiondoc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(investmentCSDocumentsModel.getAngeltaxexemptiondoc(),
										investmentCSDocumentsDTO.getAngelTaxExemptionDocName(), "documents");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ investmentCSDocumentsModel.getAngeltaxexemptiondoc());
							}
						}
					}
				}
			} else {
				if (investmentCSDocumentsModel != null) {
					angelTaxExemptionDoc = investmentCSDocumentsModel.getAngeltaxexemptiondoc();
				}
			}
		} else {
			if (investmentCSDocumentsModel != null) {
				angelTaxExemptionDoc = investmentCSDocumentsModel.getAngeltaxexemptiondoc();
			}
		}

		String milestoneCompletionDoc = "";
		if (investmentCSDocumentsDTO.getMilestoneCompletionDoc() != null
				&& investmentCSDocumentsDTO.getMilestoneCompletionDoc().length > 0) {

			if (!Arrays.equals(investmentCSDocumentsDTO.getMilestoneCompletionDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						investmentCSDocumentsDTO.getMilestoneCompletionDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (investmentCSDocumentsDTO.getMilestoneCompletionDocName() != null) {
					if (investmentCSDocumentsDTO.getMilestoneCompletionDocName().isEmpty()
							|| !investmentCSDocumentsDTO.getMilestoneCompletionDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = investmentCSDocumentsDTO.getMilestoneCompletionDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					milestoneCompletionDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"documents");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (milestoneCompletionDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (investmentCSDocumentsModel != null) {
						if (investmentCSDocumentsModel.getMilestonecompletiondoc() != null
								&& !investmentCSDocumentsModel.getMilestonecompletiondoc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(investmentCSDocumentsModel.getMilestonecompletiondoc(),
										investmentCSDocumentsDTO.getMilestoneCompletionDocName(), "documents");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ investmentCSDocumentsModel.getMilestonecompletiondoc());
							}
						}
					}
				}
			} else {
				if (investmentCSDocumentsModel != null) {
					milestoneCompletionDoc = investmentCSDocumentsModel.getMilestonecompletiondoc();
				}
			}
		} else {
			if (investmentCSDocumentsModel != null) {
				milestoneCompletionDoc = investmentCSDocumentsModel.getMilestonecompletiondoc();
			}
		}

		String pas4AndPas5CsDoc = "";
		if (investmentCSDocumentsDTO.getPas4AndPas5CsDoc() != null
				&& investmentCSDocumentsDTO.getPas4AndPas5CsDoc().length > 0) {

			if (!Arrays.equals(investmentCSDocumentsDTO.getPas4AndPas5CsDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						investmentCSDocumentsDTO.getPas4AndPas5CsDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (investmentCSDocumentsDTO.getPas4AndPas5CsDocName() != null) {
					if (investmentCSDocumentsDTO.getPas4AndPas5CsDocName().isEmpty()
							|| !investmentCSDocumentsDTO.getPas4AndPas5CsDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = investmentCSDocumentsDTO.getPas4AndPas5CsDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					pas4AndPas5CsDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"documents");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (pas4AndPas5CsDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (investmentCSDocumentsModel != null) {
						if (investmentCSDocumentsModel.getPas4andpas5csdoc() != null
								&& !investmentCSDocumentsModel.getPas4andpas5csdoc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(investmentCSDocumentsModel.getPas4andpas5csdoc(),
										investmentCSDocumentsDTO.getPas4AndPas5CsDocName(), "documents");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ investmentCSDocumentsModel.getPas4andpas5csdoc());
							}
						}
					}
				}
			} else {
				if (investmentCSDocumentsModel != null) {
					pas4AndPas5CsDoc = investmentCSDocumentsModel.getPas4andpas5csdoc();
				}
			}
		} else {
			if (investmentCSDocumentsModel != null) {
				pas4AndPas5CsDoc = investmentCSDocumentsModel.getPas4andpas5csdoc();
			}
		}

		String mgt14FilingAndPaymentRecDoc = "";
		if (investmentCSDocumentsDTO.getMgt14FilingAndPaymentRecDoc() != null
				&& investmentCSDocumentsDTO.getMgt14FilingAndPaymentRecDoc().length > 0) {

			if (!Arrays.equals(investmentCSDocumentsDTO.getMgt14FilingAndPaymentRecDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						investmentCSDocumentsDTO.getMgt14FilingAndPaymentRecDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (investmentCSDocumentsDTO.getMgt14FilingAndPaymentRecDocName() != null) {
					if (investmentCSDocumentsDTO.getMgt14FilingAndPaymentRecDocName().isEmpty()
							|| !investmentCSDocumentsDTO.getMgt14FilingAndPaymentRecDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = investmentCSDocumentsDTO.getMgt14FilingAndPaymentRecDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					mgt14FilingAndPaymentRecDoc = awsUtil.saveFile(targetStream, fileName, fileFormat,
							userModel.getId(), "documents");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (mgt14FilingAndPaymentRecDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (investmentCSDocumentsModel != null) {
						if (investmentCSDocumentsModel.getMgt14filingandpaymentrecdoc() != null
								&& !investmentCSDocumentsModel.getMgt14filingandpaymentrecdoc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(
										investmentCSDocumentsModel.getMgt14filingandpaymentrecdoc(),
										investmentCSDocumentsDTO.getMgt14FilingAndPaymentRecDocName(), "documents");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ investmentCSDocumentsModel.getMgt14filingandpaymentrecdoc());
							}
						}
					}
				}
			} else {
				if (investmentCSDocumentsModel != null) {
					mgt14FilingAndPaymentRecDoc = investmentCSDocumentsModel.getMgt14filingandpaymentrecdoc();
				}
			}
		} else {
			if (investmentCSDocumentsModel != null) {
				mgt14FilingAndPaymentRecDoc = investmentCSDocumentsModel.getMgt14filingandpaymentrecdoc();
			}
		}

		String ccdStampingTran2Doc = "";
		if (investmentCSDocumentsDTO.getCcdStampingTran2Doc() != null
				&& investmentCSDocumentsDTO.getCcdStampingTran2Doc().length > 0) {

			if (!Arrays.equals(investmentCSDocumentsDTO.getCcdStampingTran2Doc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						investmentCSDocumentsDTO.getCcdStampingTran2Doc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (investmentCSDocumentsDTO.getCcdStampingTran2DocName() != null) {
					if (investmentCSDocumentsDTO.getCcdStampingTran2DocName().isEmpty()
							|| !investmentCSDocumentsDTO.getCcdStampingTran2DocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = investmentCSDocumentsDTO.getCcdStampingTran2DocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					ccdStampingTran2Doc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"documents");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (ccdStampingTran2Doc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (investmentCSDocumentsModel != null) {
						if (investmentCSDocumentsModel.getCcdstampingtran2doc() != null
								&& !investmentCSDocumentsModel.getCcdstampingtran2doc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(investmentCSDocumentsModel.getCcdstampingtran2doc(),
										investmentCSDocumentsDTO.getCcdStampingTran2DocName(), "documents");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ investmentCSDocumentsModel.getCcdstampingtran2doc());
							}
						}
					}
				}
			} else {
				if (investmentCSDocumentsModel != null) {
					ccdStampingTran2Doc = investmentCSDocumentsModel.getCcdstampingtran2doc();
				}
			}
		} else {
			if (investmentCSDocumentsModel != null) {
				ccdStampingTran2Doc = investmentCSDocumentsModel.getCcdstampingtran2doc();
			}
		}

		String debentureCertificateTran2Doc = "";
		if (investmentCSDocumentsDTO.getDebentureCertificateTran2Doc() != null
				&& investmentCSDocumentsDTO.getDebentureCertificateTran2Doc().length > 0) {

			if (!Arrays.equals(investmentCSDocumentsDTO.getDebentureCertificateTran2Doc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						investmentCSDocumentsDTO.getDebentureCertificateTran2Doc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (investmentCSDocumentsDTO.getDebentureCertificateTran2DocName() != null) {
					if (investmentCSDocumentsDTO.getDebentureCertificateTran2DocName().isEmpty()
							|| !investmentCSDocumentsDTO.getDebentureCertificateTran2DocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = investmentCSDocumentsDTO.getDebentureCertificateTran2DocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					debentureCertificateTran2Doc = awsUtil.saveFile(targetStream, fileName, fileFormat,
							userModel.getId(), "documents");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (debentureCertificateTran2Doc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (investmentCSDocumentsModel != null) {
						if (investmentCSDocumentsModel.getDebenturecertificatetran2doc() != null
								&& !investmentCSDocumentsModel.getDebenturecertificatetran2doc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(
										investmentCSDocumentsModel.getDebenturecertificatetran2doc(),
										investmentCSDocumentsDTO.getDebentureCertificateTran2DocName(), "documents");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ investmentCSDocumentsModel.getDebenturecertificatetran2doc());
							}
						}
					}
				}
			} else {
				if (investmentCSDocumentsModel != null) {
					debentureCertificateTran2Doc = investmentCSDocumentsModel.getDebenturecertificatetran2doc();
				}
			}
		} else {
			if (investmentCSDocumentsModel != null) {
				debentureCertificateTran2Doc = investmentCSDocumentsModel.getDebenturecertificatetran2doc();
			}
		}

		investmentCSDocumentsModel = InvestmentCSDocumentsModel.builder()
				.id(investmentCSDocumentsModel != null ? investmentCSDocumentsModel.getId() : 0)
				.startupid(userModel.getId())

				.ccdstampingtran1doc(ccdStampingTran1Doc).debenturecertificatetran1doc(debentureCertificateTran1Doc)
				.amendedaoaandroccopydoc(amendedAOAAndROCCopyDoc).mgt14filingcopydoc(mgt14FilingCopyDoc)
				.angeltaxexemptiondoc(angelTaxExemptionDoc).milestonecompletiondoc(milestoneCompletionDoc)
				.pas4andpas5csdoc(pas4AndPas5CsDoc).mgt14filingandpaymentrecdoc(mgt14FilingAndPaymentRecDoc)
				.ccdstampingtran2doc(ccdStampingTran2Doc).debenturecertificatetran2doc(debentureCertificateTran2Doc)

				.createdby(investmentCSDocumentsModel != null ? investmentCSDocumentsModel.getCreatedby()
						: userModel.getUsername())
				.active(true)
				.createdtimestamp(investmentCSDocumentsModel != null ? investmentCSDocumentsModel.getCreatedtimestamp()
						: ZonedDateTime.now())
				.modifiedby(investmentCSDocumentsModel != null ? userModel.getUsername() : null)
				.modifiedtimestamp(investmentCSDocumentsModel != null ? ZonedDateTime.now() : null).build();

		investmentCSDocumentsRepository.save(investmentCSDocumentsModel);

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.CREATED);
	}

	public ResponseEntity<InvestmentCSDocumentsDTO> csGet() {

		InvestmentCSDocumentsDTO investmentCSDocumentsDTO = new InvestmentCSDocumentsDTO();
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		if (userModel != null) {
			InvestmentCSDocumentsModel investmentCSDocumentsModel = investmentCSDocumentsRepository
					.findByStartupidAndActive(userModel.getId(), true);

			if (investmentCSDocumentsModel != null) {
				investmentCSDocumentsDTO.setId(investmentCSDocumentsModel.getId());
				investmentCSDocumentsDTO.setStartupId(investmentCSDocumentsModel.getStartupid());

				Map<String, String> fileNameMap = Stream
						.of(Map.entry("Ccdstampingtran1doc", investmentCSDocumentsModel.getCcdstampingtran1doc()),
								Map.entry(
										"Debenturecertificatetran1doc",
										investmentCSDocumentsModel.getDebenturecertificatetran1doc()),
								Map.entry("Amendedaoaandroccopydoc",
										investmentCSDocumentsModel.getAmendedaoaandroccopydoc()),
								Map.entry("Mgt14filingcopydoc", investmentCSDocumentsModel.getMgt14filingcopydoc()),
								Map.entry("Angeltaxexemptiondoc", investmentCSDocumentsModel.getAngeltaxexemptiondoc()),
								Map.entry("Milestonecompletiondoc",
										investmentCSDocumentsModel.getMilestonecompletiondoc()),
								Map.entry("Pas4andpas5csdoc", investmentCSDocumentsModel.getPas4andpas5csdoc()),
								Map.entry("Mgt14filingandpaymentrecdoc",
										investmentCSDocumentsModel.getMgt14filingandpaymentrecdoc()),
								Map.entry("Ccdstampingtran2doc", investmentCSDocumentsModel.getCcdstampingtran2doc()),
								Map.entry("Debenturecertificatetran2doc",
										investmentCSDocumentsModel.getDebenturecertificatetran2doc()))
						.filter(entry -> Objects.nonNull(entry.getValue()) && !entry.getValue().isEmpty())
						.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

				Map<String, String> fileNameAndLink = awsUtil.getPreSignedFilesUsingBucket(5, "documents", fileNameMap);

				byte[] staticByteArray = "something".getBytes();

				String ccdstampingtran1doc = fileNameAndLink.get("Ccdstampingtran1doc") != null
						? fileNameAndLink.get("Ccdstampingtran1doc")
						: null;
				if (ccdstampingtran1doc != null) {
					investmentCSDocumentsDTO.setCcdStampingTran1DocName(ccdstampingtran1doc);
					investmentCSDocumentsDTO.setCcdStampingTran1DocURL(ccdstampingtran1doc);
					investmentCSDocumentsDTO.setCcdStampingTran1Doc(staticByteArray);
				}

				String debenturecertificatetran1doc = fileNameAndLink.get("Debenturecertificatetran1doc") != null
						? fileNameAndLink.get("Debenturecertificatetran1doc")
						: null;
				if (debenturecertificatetran1doc != null) {
					investmentCSDocumentsDTO.setDebentureCertificateTran1DocName(debenturecertificatetran1doc);
					investmentCSDocumentsDTO.setDebentureCertificateTran1DocURL(debenturecertificatetran1doc);
					investmentCSDocumentsDTO.setDebentureCertificateTran1Doc(staticByteArray);
				}

				String amendedaoaandroccopydoc = fileNameAndLink.get("Amendedaoaandroccopydoc") != null
						? fileNameAndLink.get("Amendedaoaandroccopydoc")
						: null;
				if (amendedaoaandroccopydoc != null) {
					investmentCSDocumentsDTO.setAmendedAOAAndROCCopyDocName(amendedaoaandroccopydoc);
					investmentCSDocumentsDTO.setAmendedAOAAndROCCopyDocURL(amendedaoaandroccopydoc);
					investmentCSDocumentsDTO.setAmendedAOAAndROCCopyDoc(staticByteArray);
				}

				String mgt14filingcopydoc = fileNameAndLink.get("Mgt14filingcopydoc") != null
						? fileNameAndLink.get("Mgt14filingcopydoc")
						: null;
				if (mgt14filingcopydoc != null) {
					investmentCSDocumentsDTO.setMgt14FilingCopyDocName(mgt14filingcopydoc);
					investmentCSDocumentsDTO.setMgt14FilingCopyDocURL(mgt14filingcopydoc);
					investmentCSDocumentsDTO.setMgt14FilingCopyDoc(staticByteArray);
				}

				String angeltaxexemptiondoc = fileNameAndLink.get("Angeltaxexemptiondoc") != null
						? fileNameAndLink.get("Angeltaxexemptiondoc")
						: null;
				if (angeltaxexemptiondoc != null) {
					investmentCSDocumentsDTO.setAngelTaxExemptionDocName(angeltaxexemptiondoc);
					investmentCSDocumentsDTO.setAngelTaxExemptionDocURL(angeltaxexemptiondoc);
					investmentCSDocumentsDTO.setAngelTaxExemptionDoc(staticByteArray);
				}

				String milestonecompletiondoc = fileNameAndLink.get("Milestonecompletiondoc") != null
						? fileNameAndLink.get("Milestonecompletiondoc")
						: null;
				if (milestonecompletiondoc != null) {
					investmentCSDocumentsDTO.setMilestoneCompletionDocName(milestonecompletiondoc);
					investmentCSDocumentsDTO.setMilestoneCompletionDocURL(milestonecompletiondoc);
					investmentCSDocumentsDTO.setMilestoneCompletionDoc(staticByteArray);
				}

				String pas4andpas5csdoc = fileNameAndLink.get("Pas4andpas5csdoc") != null
						? fileNameAndLink.get("Pas4andpas5csdoc")
						: null;
				if (pas4andpas5csdoc != null) {
					investmentCSDocumentsDTO.setPas4AndPas5CsDocName(pas4andpas5csdoc);
					investmentCSDocumentsDTO.setPas4AndPas5CsDocURL(pas4andpas5csdoc);
					investmentCSDocumentsDTO.setPas4AndPas5CsDoc(staticByteArray);
				}

				String mgt14filingandpaymentrecdoc = fileNameAndLink.get("Mgt14filingandpaymentrecdoc") != null
						? fileNameAndLink.get("Mgt14filingandpaymentrecdoc")
						: null;
				if (mgt14filingandpaymentrecdoc != null) {
					investmentCSDocumentsDTO.setMgt14FilingAndPaymentRecDocName(mgt14filingandpaymentrecdoc);
					investmentCSDocumentsDTO.setMgt14FilingAndPaymentRecDocURL(mgt14filingandpaymentrecdoc);
					investmentCSDocumentsDTO.setMgt14FilingAndPaymentRecDoc(staticByteArray);
				}

				String ccdstampingtran2doc = fileNameAndLink.get("Ccdstampingtran2doc") != null
						? fileNameAndLink.get("Ccdstampingtran2doc")
						: null;
				if (ccdstampingtran2doc != null) {
					investmentCSDocumentsDTO.setCcdStampingTran2DocName(ccdstampingtran2doc);
					investmentCSDocumentsDTO.setCcdStampingTran2DocURL(ccdstampingtran2doc);
					investmentCSDocumentsDTO.setCcdStampingTran2Doc(staticByteArray);
				}

				String debenturecertificatetran2doc = fileNameAndLink.get("Debenturecertificatetran2doc") != null
						? fileNameAndLink.get("Debenturecertificatetran2doc")
						: null;
				if (debenturecertificatetran2doc != null) {
					investmentCSDocumentsDTO.setDebentureCertificateTran2DocName(debenturecertificatetran2doc);
					investmentCSDocumentsDTO.setDebentureCertificateTran2DocURL(debenturecertificatetran2doc);
					investmentCSDocumentsDTO.setDebentureCertificateTran2Doc(staticByteArray);
				}
			}
			StartupApplicationModel startupApplicationModel = startupApplicationRepository
					.findByUseridAndActive(userModel.getId(), true);
			if (startupApplicationModel != null) {
				StartupPartnerModel startupPartnerModel = startupPartnerRepository
						.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
								true);
				if (startupPartnerModel != null) {
					if (startupPartnerModel.getSelected() == 26) {
						investmentCSDocumentsDTO.setEditForm(startupApplicationModel.isEdit());
					}
				} else {
					investmentCSDocumentsDTO.setEditForm(startupApplicationModel.isEdit());
				}
				investmentCSDocumentsDTO.setSuperEdit(startupApplicationModel.isSuperedit());
			}
		}
		
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		investmentCSDocumentsDTO.setResponse(response);

		return new ResponseEntity<InvestmentCSDocumentsDTO>(investmentCSDocumentsDTO, HttpStatus.OK);
	}
}
