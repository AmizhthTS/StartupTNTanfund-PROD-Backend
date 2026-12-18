package com.startuptn.tanfund.service.implementation;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import com.amazonaws.util.IOUtils;
import com.startuptn.tanfund.entitymodel.RolesModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupFoundersModel;
import com.startuptn.tanfund.entitymodel.StartupMarketCompetitorsModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.UsersImportLogModel;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.RolesRepository;
import com.startuptn.tanfund.repository.StartupApplicationRepository;
import com.startuptn.tanfund.repository.StartupFoundersRepository;
import com.startuptn.tanfund.repository.StartupMarketCompetitorsRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.repository.UsersImportLogRepository;
import com.startuptn.tanfund.util.AWSUtil;
import com.startuptn.tanfund.util.EmailUtil;
import com.startuptn.tanfund.util.StartupPartnerUtil;

@EnableAsync
@Service
public class ScstUserImportServiceImpl {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private EmailUtil emailUtil;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private RolesRepository rolesRepository;

	@Autowired
	private StartupPartnerUtil startupPartnerUtil;

	@Autowired
	private StartupFoundersRepository startupFoundersRepository;

	@Autowired
	private StartupApplicationRepository startupApplicationRepository;

	@Autowired
	private UsersImportLogRepository usersImportLogRepository;

	@Autowired
	private StartupMarketCompetitorsRepository startupMarketCompetitorsRepository;

	@Async
	public void userManualImport(String fileName, String userName, List<String> ccAdmin) {
		UsersImportLogModel usersImportLog = null;
		Workbook workbook = null;
		try {
			File file = new File(fileName);
			workbook = new XSSFWorkbook(new FileInputStream(file));
			String status = "";
			Sheet sheet = workbook.getSheetAt(0);

			// Remove First Row for headers
			sheet.removeRow(sheet.getRow(0));
			if (sheet.getPhysicalNumberOfRows() == 0)
				throw new TanfundException("Empty Records");

			List<String> origEmailList = new ArrayList<>();
			for (Row row : sheet) {
				Cell cell = row.getCell(3);
				if (cell != null) {
					String email = getCellValueAsString(cell);
					if (email != null && !email.isEmpty())
						origEmailList.add(email);
				}
			}
			if (origEmailList.size() == 0)
				throw new TanfundException("Unable to Read Email Ids");

			int totalEmailCount = origEmailList.size();
			List<String> newEmailList = new ArrayList<>();
			newEmailList.addAll(origEmailList);

			String existingEmails = null;
			String newEmails = null;
			List<String> existingEmailList = userRepository.getEmailListUsingActive(true, origEmailList);
			if (existingEmailList != null && existingEmailList.size() > 0) {
				newEmailList.removeAll(existingEmailList);
				existingEmails = String.join(", ", existingEmailList);
			} else {
				existingEmails = "None";
			}
			if (newEmailList.size() > 0) {
				newEmails = String.join(", ", newEmailList);
			} else {
				newEmails = "None";
			}

			int existingEmailCount = existingEmailList.size();
			int newEmailCount = newEmailList.size();
			usersImportLog = UsersImportLogModel.builder().newemails(newEmails).existingemails(existingEmails)
					.newusers(newEmailCount).existingusers(existingEmailCount).totalusers(totalEmailCount)
					.createdtimestamp(ZonedDateTime.now()).build();
			usersImportLog = usersImportLogRepository.save(usersImportLog);

			RolesModel rolesModel = rolesRepository.findByIdAndActive(4, true);
			long num = rolesModel.getUniqueid() + 1;
			int uniqueId = rolesModel.getUniqueid() + newEmailCount;
			rolesModel.setUniqueid(uniqueId);
			rolesRepository.save(rolesModel);

			HashMap<String, String> emailErrorMap = new HashMap<>();
			for (Row row : sheet) {
				List<String> errorList = new ArrayList<>();
				String email = "";
				UserModel userModel = null;
				try {
					long userid = 0;
					if (row.getCell(3) != null) {
						email = getCellValueAsString(row.getCell(3));
					}
					if (email != null && !email.isEmpty()) {
						userModel = userRepository.findByEmailIgnoreCaseAndActive(email, true);

						if (userModel == null) {
							userModel = new UserModel();
							userModel.setEmail(email);
							userModel.setRoleid(4);
							userModel.setEnabled(true);
							userModel.setPassword("$2a$10$KZeOw22fKMfYF.BRzgMCVeXIMZhso8ezXCPc62m5hFARg/zVJKfA.");
							userModel.setForcechangepassword(true);
							userModel.setUsername("TANFUNDS" + num);
							userModel.setCreatedby(userName);
							userModel.setCreatedtimestamp(ZonedDateTime.now());
							userModel.setActive(true);
							num = num + 1;
						} else {
							userModel.setModifiedby(userName);
							userModel.setModifiedtimestamp(ZonedDateTime.now());
						}
						userModel = userRepository.save(userModel);
						userid = userModel.getId();

						StartupApplicationModel startupApplicationModel = startupApplicationRepository
								.findByUseridAndActive(userid, true);
						if (startupApplicationModel == null) {
							startupApplicationModel = new StartupApplicationModel();
							startupApplicationModel.setEdit(true);
							startupApplicationModel.setAcceptscstterms(false);
							startupApplicationModel.setActive(true);
							startupApplicationModel.setCreatedby(userName);
							startupApplicationModel.setCreatedtimestamp(ZonedDateTime.now());
						} else {
							startupApplicationModel.setModifiedby(userName);
							startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
						}
						startupApplicationModel.setState("Tamil Nadu");
						StartupFoundersModel startupFoundersModel = new StartupFoundersModel();
						StartupMarketCompetitorsModel startupMarketCompetitorsModel = null;
						if (startupApplicationModel.getId() > 0) {
							startupMarketCompetitorsModel = startupMarketCompetitorsRepository
									.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
						}
						if (startupMarketCompetitorsModel == null) {
							startupMarketCompetitorsModel = new StartupMarketCompetitorsModel();
							startupMarketCompetitorsModel.setActive(true);
							startupMarketCompetitorsModel.setCreatedby(userName);
						} else {
							startupMarketCompetitorsModel.setModifiedby(userName);
							startupMarketCompetitorsModel.setModifiedtimestamp(ZonedDateTime.now());
						}

						for (Cell cell : row) {
							String cellValue2 = getCellValueAsString(cell);
							if (cell.getColumnIndex() == 0) {
								if (cellValue2 != null && !cellValue2.isEmpty()) {
									try {
										LocalDateTime dateTime = LocalDateTime.parse(cellValue2);
										userModel.setCreatedtimestamp(dateTime.atZone(ZoneId.of("Asia/Kolkata")));
										startupApplicationModel
												.setCreatedtimestamp(dateTime.atZone(ZoneId.of("Asia/Kolkata")));
										startupFoundersModel
												.setCreatedtimestamp(dateTime.atZone(ZoneId.of("Asia/Kolkata")));
										startupMarketCompetitorsModel
												.setCreatedtimestamp(dateTime.atZone(ZoneId.of("Asia/Kolkata")));

									} catch (Exception e) {
										errorList.add("Invalid TimeStamp");
									}
								} else {
									errorList.add("Invalid TimeStamp");
								}
							} else if (cell.getColumnIndex() == 1) {
								startupFoundersModel.setName(cellValue2);
							} else if (cell.getColumnIndex() == 2) {
								if (cellValue2 != null && !cellValue2.isEmpty()) {
									startupFoundersModel.setPhone(cellValue2);
									userModel.setPhone(cellValue2);
								} else {
									errorList.add("Invalid Mobile Number");
								}
							} else if (cell.getColumnIndex() == 3) {
								startupFoundersModel.setEmail(cellValue2);
								userModel.setEmail(cellValue2);
							} else if (cell.getColumnIndex() == 4) {
								startupFoundersModel.setCommunity(cellValue2);
							} else if (cell.getColumnIndex() == 5) {
								startupFoundersModel.setCaste(cellValue2);
							} else if (cell.getColumnIndex() == 6) {
								String communitycertificate = "";
								if (cellValue2 != null && !cellValue2.isEmpty()) {
									cellValue2 = cellValue2.replace("https://drive.google.com/open?id=",
											"https://drive.usercontent.google.com/u/0/uc?id=");
									cellValue2 = cellValue2 + "&export=download";
									URL url = new URL(cellValue2);
									URLConnection connection = url.openConnection();
									String fileType = "pdf";
									String contentDisposition = connection.getHeaderField("Content-Disposition");
									if (contentDisposition != null && contentDisposition.contains("filename=")) {
										fileName = contentDisposition.split("filename=")[1].replaceAll("\"", "").trim();
										fileType = fileName.substring(fileName.lastIndexOf('.') + 1);
										try (InputStream inputStream = connection.getInputStream();
												ByteArrayInputStream targetStream = new ByteArrayInputStream(
														IOUtils.toByteArray(inputStream));) {
											communitycertificate = awsUtil.saveFile(targetStream, "communityCertf",
													fileType, userModel.getId(), "profile");
											if (communitycertificate.isEmpty()) {
												errorList.add("Community Certificate");
											} else {
												startupFoundersModel.setCommunitycertificate(communitycertificate);
											}
										} catch (Exception e) {
											errorList.add("Community Certificate");
										}
									} else {
										logger.error(
												"contentDisposition is null skipping file upload for communit cert");
										errorList.add("Community Certificate");
									}
								}
							} else if (cell.getColumnIndex() == 7) {
								userModel.setName(cellValue2);
							} else if (cell.getColumnIndex() == 8) {
								startupApplicationModel.setEntitytype(cellValue2);
								if (cellValue2 != null && cellValue2.equalsIgnoreCase("Other"))
									startupApplicationModel.setEntitytypeother(cellValue2);
							} else if (cell.getColumnIndex() == 9) {
								startupApplicationModel.setSector(cellValue2);
							} else if (cell.getColumnIndex() == 10) {
								if (cellValue2 != null && !cellValue2.isEmpty()) {
									try {
										LocalDateTime dateTime = LocalDateTime.parse(cellValue2);
										startupApplicationModel.setIncorporateddate(
												dateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

									} catch (Exception e) {
										errorList.add("Invalid Date of Incorporation");
									}
								}
							} else if (cell.getColumnIndex() == 11) {
								startupApplicationModel.setCertificatenumber(cellValue2);
							} else if (cell.getColumnIndex() == 12) {
								String incorporationcertificate = "";
								if (cellValue2 != null && !cellValue2.isEmpty()) {
									cellValue2 = cellValue2.replace("https://drive.google.com/open?id=",
											"https://drive.usercontent.google.com/u/0/uc?id=");
									cellValue2 = cellValue2 + "&export=download";
									URL url = new URL(cellValue2);
									URLConnection connection = url.openConnection();
									String fileType = "pdf";
									String contentDisposition = connection.getHeaderField("Content-Disposition");
									if (contentDisposition != null && contentDisposition.contains("filename=")) {
										fileName = contentDisposition.split("filename=")[1].replaceAll("\"", "").trim();
										fileType = fileName.substring(fileName.lastIndexOf('.') + 1);
										try (InputStream inputStream = connection.getInputStream();
												ByteArrayInputStream targetStream = new ByteArrayInputStream(
														IOUtils.toByteArray(inputStream));) {
											incorporationcertificate = awsUtil.saveFile(targetStream, "incorpcertf",
													fileType, userModel.getId(), "profile");
											if (incorporationcertificate.isEmpty()) {
												errorList.add("Company Incorporation Certificate");
											} else {
												startupApplicationModel
														.setIncorpcertificatename(incorporationcertificate);
											}
										} catch (Exception e) {
											errorList.add("Company Incorporation Certificate");
										}
									} else {
										logger.error("contentDisposition is null skipping file upload for CIN");
										errorList.add("Company Incorporation Certificate");
									}
								}
							} else if (cell.getColumnIndex() == 13) {
								String udhyamregistrationcertificate = "";
								if (cellValue2 != null && !cellValue2.isEmpty()) {
									cellValue2 = cellValue2.replace("https://drive.google.com/open?id=",
											"https://drive.usercontent.google.com/u/0/uc?id=");
									cellValue2 = cellValue2 + "&export=download";
									URL url = new URL(cellValue2);
									URLConnection connection = url.openConnection();
									String fileType = "pdf";
									String contentDisposition = connection.getHeaderField("Content-Disposition");
									if (contentDisposition != null && contentDisposition.contains("filename=")) {
										fileName = contentDisposition.split("filename=")[1].replaceAll("\"", "").trim();
										fileType = fileName.substring(fileName.lastIndexOf('.') + 1);
										try (InputStream inputStream = connection.getInputStream();
												ByteArrayInputStream targetStream = new ByteArrayInputStream(
														IOUtils.toByteArray(inputStream));) {
											udhyamregistrationcertificate = awsUtil.saveFile(targetStream, "udyam",
													fileType, userModel.getId(), "profile");
											if (udhyamregistrationcertificate.isEmpty()) {
												errorList.add("Udyam Registration Certificate");
											} else {
												startupApplicationModel
														.setUdayamcertificatename(udhyamregistrationcertificate);
											}
										} catch (Exception e) {
											errorList.add("Udyam Registration Certificate");
										}
									} else {
										logger.error("contentDisposition is null skipping file upload for Udyam");
										errorList.add("Udyam Registration Certificate");
									}
								}
							} else if (cell.getColumnIndex() == 14) {
								String moacert = "";
								if (cellValue2 != null && !cellValue2.isEmpty()) {
									cellValue2 = cellValue2.replace("https://drive.google.com/open?id=",
											"https://drive.usercontent.google.com/u/0/uc?id=");
									cellValue2 = cellValue2 + "&export=download";
									URL url = new URL(cellValue2);
									URLConnection connection = url.openConnection();
									String fileType = "pdf";
									String contentDisposition = connection.getHeaderField("Content-Disposition");
									if (contentDisposition != null && contentDisposition.contains("filename=")) {
										fileName = contentDisposition.split("filename=")[1].replaceAll("\"", "").trim();
										fileType = fileName.substring(fileName.lastIndexOf('.') + 1);
										try (InputStream inputStream = connection.getInputStream();
												ByteArrayInputStream targetStream = new ByteArrayInputStream(
														IOUtils.toByteArray(inputStream));) {
											moacert = awsUtil.saveFile(targetStream, "MOA", fileType, userModel.getId(),
													"profile");
											if (moacert.isEmpty()) {
												errorList.add("MOA Certificate");
											} else {
												startupApplicationModel.setMoadocname(moacert);
											}
										} catch (Exception e) {
											errorList.add("MOA Certificate");
										}
									} else {
										logger.error("contentDisposition is null skipping file upload MOA");
										errorList.add("MOA Certificate");
									}
								}
							} else if (cell.getColumnIndex() == 15) {
								String partcert = "";
								if (cellValue2 != null && !cellValue2.isEmpty()) {
									cellValue2 = cellValue2.replace("https://drive.google.com/open?id=",
											"https://drive.usercontent.google.com/u/0/uc?id=");
									cellValue2 = cellValue2 + "&export=download";
									URL url = new URL(cellValue2);
									URLConnection connection = url.openConnection();
									String fileType = "pdf";
									String contentDisposition = connection.getHeaderField("Content-Disposition");
									if (contentDisposition != null && contentDisposition.contains("filename=")) {
										fileName = contentDisposition.split("filename=")[1].replaceAll("\"", "").trim();
										fileType = fileName.substring(fileName.lastIndexOf('.') + 1);
										try (InputStream inputStream = connection.getInputStream();
												ByteArrayInputStream targetStream = new ByteArrayInputStream(
														IOUtils.toByteArray(inputStream));) {
											partcert = awsUtil.saveFile(targetStream, "Partnershipdeed", fileType,
													userModel.getId(), "profile");
											if (partcert.isEmpty()) {
												errorList.add("Partnership Deed Certificate");
											} else {
												startupApplicationModel.setPartnershipdeedname(partcert);
											}
										} catch (Exception e) {
											errorList.add("Partnership Deed Certificate");
										}
									} else {
										logger.error("contentDisposition is null skipping file upload PartnerDeed");
										errorList.add("Partnership Deed Certificate");
									}
								}
							} else if (cell.getColumnIndex() == 16) {
								if (cellValue2.trim().equals("Yes")) {
									startupApplicationModel.setDpiitregistered(true);
								}
							} else if (cell.getColumnIndex() == 17) {
								startupApplicationModel.setDpiitregnumber(cellValue2);
							} else if (cell.getColumnIndex() == 18) {
								String dpiitcertificate = "";
								if (cellValue2 != null && !cellValue2.isEmpty()) {
									cellValue2 = cellValue2.replace("https://drive.google.com/open?id=",
											"https://drive.usercontent.google.com/u/0/uc?id=");
									cellValue2 = cellValue2 + "&export=download";
									URL url = new URL(cellValue2);
									URLConnection connection = url.openConnection();
									String fileType = "pdf";
									String contentDisposition = connection.getHeaderField("Content-Disposition");
									if (contentDisposition != null && contentDisposition.contains("filename=")) {
										fileName = contentDisposition.split("filename=")[1].replaceAll("\"", "").trim();
										fileType = fileName.substring(fileName.lastIndexOf('.') + 1);
										try (InputStream inputStream = connection.getInputStream();
												ByteArrayInputStream targetStream = new ByteArrayInputStream(
														IOUtils.toByteArray(inputStream));) {
											dpiitcertificate = awsUtil.saveFile(targetStream, "DPIIT", fileType,
													userModel.getId(), "profile");
											if (dpiitcertificate.isEmpty()) {
												errorList.add("DPIIT Certificate");
											} else {
												startupApplicationModel.setDpiitcertificatename(dpiitcertificate);
											}
										} catch (Exception e) {
											errorList.add("DPIIT Certificate");
										}
									} else {
										logger.error("contentDisposition is null skipping file upload DPIIT");
										errorList.add("DPIIT Certificate");
									}
								}
							} else if (cell.getColumnIndex() == 19) {
								startupApplicationModel.setAddress(cellValue2);
							} else if (cell.getColumnIndex() == 20) {
								startupApplicationModel.setCity(cellValue2);
							} else if (cell.getColumnIndex() == 21) {
								if (cellValue2 != null && !cellValue2.isEmpty()) {
									startupApplicationModel.setPincode(Long.valueOf(cellValue2));
								} else {
									errorList.add("Invalid Pincode");
								}
							} else if (cell.getColumnIndex() == 22) {
								startupApplicationModel.setBriefstartupdescription(cellValue2);
							} else if (cell.getColumnIndex() == 23) {
								startupApplicationModel.setWebsite(cellValue2);
							} else if (cell.getColumnIndex() == 24) {
								startupApplicationModel.setBriefproblemstatement(cellValue2);
							} else if (cell.getColumnIndex() == 25) {
								startupApplicationModel.setBriefproposedsolution(cellValue2);
							} else if (cell.getColumnIndex() == 26) {
								startupApplicationModel.setUniquedesc(cellValue2);
								startupApplicationModel.setUniqueness(cellValue2);
							} else if (cell.getColumnIndex() == 27) {
								if (cellValue2 != null && !cellValue2.isEmpty()) {
									startupApplicationModel.setAnnualrevenue(cellValue2);
								} else {
									errorList.add("Invalid Annual Revenue");
								}
							} else if (cell.getColumnIndex() == 28) {
								startupMarketCompetitorsModel.setTargetcustomers(cellValue2);
							} else if (cell.getColumnIndex() == 29) {
								if (cellValue2 != null && !cellValue2.isEmpty()) {
									startupApplicationModel.setNoofcustomers(cellValue2);
								} else {
									errorList.add("No of Customers");
								}
							} else if (cell.getColumnIndex() == 30) {
								startupApplicationModel.setExpectedfunding(cellValue2);
							} else if (cell.getColumnIndex() == 31) {
								startupApplicationModel.setUtilizationdesc(cellValue2);
							} else if (cell.getColumnIndex() == 32) {
								String pitchDeck = "";
								if (cellValue2 != null && !cellValue2.isEmpty()) {
									cellValue2 = cellValue2.replace("https://drive.google.com/open?id=",
											"https://drive.usercontent.google.com/u/0/uc?id=");
									cellValue2 = cellValue2 + "&export=download";
									URL url = new URL(cellValue2);
									URLConnection connection = url.openConnection();
									String fileType = "pdf";
									String contentDisposition = connection.getHeaderField("Content-Disposition");
									if (contentDisposition != null && contentDisposition.contains("filename=")) {
										fileName = contentDisposition.split("filename=")[1].replaceAll("\"", "").trim();
										fileType = fileName.substring(fileName.lastIndexOf('.') + 1);
										try (InputStream inputStream = connection.getInputStream();
												ByteArrayInputStream targetStream = new ByteArrayInputStream(
														IOUtils.toByteArray(inputStream));) {
											pitchDeck = awsUtil.saveFile(targetStream, "DPIIT", fileType,
													userModel.getId(), "profile");
											if (pitchDeck.isEmpty()) {
												errorList.add("Pitch Deck");
											} else {
												startupApplicationModel.setPitchdeckname(pitchDeck);
											}
										} catch (Exception e) {
											errorList.add("Pitch Deck");
										}
									} else {
										logger.error("contentDisposition is null skipping file upload for Pitch Deck");
										errorList.add("Pitch Deck");
									}
								}
							} else if (cell.getColumnIndex() == 33) {
								startupApplicationModel.setCurrentgrowthstage(cellValue2);
							}
						}
						if (errorList.size() > 0) {
							emailErrorMap.put(email, errorList.stream().collect(Collectors.joining(", ")));
						} else {
							userRepository.save(userModel);
							startupApplicationModel.setUserid(userid);
							startupApplicationModel = startupApplicationRepository.save(startupApplicationModel);

							if (startupApplicationModel.getApplicationno() != null
									&& !startupApplicationModel.getApplicationno().isEmpty()) {
								startupApplicationModel.setApplicationno(startupApplicationModel.getApplicationno());
							} else {
								startupApplicationModel.setApplicationno("STNFAPNO" + startupApplicationModel.getId());
								startupApplicationRepository.save(startupApplicationModel);
							}

							startupMarketCompetitorsModel.setStartupapplicationid(startupApplicationModel.getId());
							startupMarketCompetitorsRepository.save(startupMarketCompetitorsModel);
							StartupFoundersModel existingStartupFounders = startupFoundersRepository
									.findByStartupapplicationidAndEmailAndActive(startupApplicationModel.getId(),
											startupFoundersModel.getEmail(), true);

							if (existingStartupFounders != null) {
								startupFoundersModel.setId(existingStartupFounders.getId());
								startupFoundersModel.setStartupapplicationid(startupApplicationModel.getId());
								startupFoundersModel.setActive(true);
								startupFoundersModel.setCreatedby(userName);
								startupFoundersModel.setModifiedby(userName);
								startupFoundersModel.setModifiedtimestamp(ZonedDateTime.now());
							} else {
								startupFoundersModel.setStartupapplicationid(startupApplicationModel.getId());
								startupFoundersModel.setActive(true);
								startupFoundersModel.setCreatedby(userName);
							}
							startupFoundersRepository.save(startupFoundersModel);
							startupPartnerUtil.assignScstHubToStartupManual(startupApplicationModel);
						}
					} else {
						// TODO
					}
				} catch (Exception ex) {
					logger.error("Exception :: " + ex.getMessage());
					emailErrorMap.put(email, "Unable to read row data");
				}
			}

			if (emailErrorMap.size() > 0) {
				String errorList = "";
				for (String key : emailErrorMap.keySet()) {
					String value = emailErrorMap.get(key);
					errorList = errorList + key + "(" + value + "),";
					newEmailList.remove(key);
					existingEmailList.remove(key);
				}
				usersImportLog.setFailedemails(errorList);
				usersImportLog.setFailedusers(emailErrorMap.size());
			} else {
				usersImportLog.setFailedemails("None");
				usersImportLog.setFailedusers(0);
			}

			if (newEmailList.size() > 0) {
				newEmails = String.join(", ", newEmailList);
			} else {
				newEmails = "None";
			}

			if (existingEmailList.size() > 0) {
				existingEmails = String.join(", ", existingEmailList);
			} else {
				existingEmails = "None";
			}

			int successEmailCount = totalEmailCount - emailErrorMap.size();
			usersImportLog.setExistingemails(existingEmails);
			usersImportLog.setExistingusers(existingEmailList.size());
			usersImportLog.setNewemails(newEmails);
			usersImportLog.setNewusers(newEmailList.size());

			emailUtil.userManualImportCompleteMail(totalEmailCount, successEmailCount, newEmailCount,
					usersImportLog.getExistingusers(), usersImportLog.getFailedusers(), usersImportLog.getNewemails(),
					usersImportLog.getExistingemails(), usersImportLog.getFailedemails(), userName, ccAdmin);

			status = "success";
			usersImportLog.setStatus(true);
			usersImportLog.setMessage(status);
			usersImportLogRepository.save(usersImportLog);
		} catch (TanfundException ex) {
			if (usersImportLog != null) {
				usersImportLog.setMessage("Tanfund Exception :: " + ex.getMessage());
				usersImportLogRepository.save(usersImportLog);
			}
			logger.error("Tanfund Exception :: " + ex.getMessage());
			emailUtil.userManualImportFailedMail(ex.getMessage(), userName, ccAdmin);
		} catch (Exception ex) {
			if (usersImportLog != null) {
				usersImportLog.setMessage("General Exception :: " + ex.getMessage());
				usersImportLogRepository.save(usersImportLog);
			}
			logger.error("General Exception :: " + ex.getMessage());
			ex.printStackTrace();
			emailUtil.userManualImportFailedMail("Unable to process the import, please contact the administrator",
					userName, ccAdmin);
		} finally {
			if (workbook != null) {
				try {
					workbook.close();
				} catch (Exception e) {
					logger.error("Workbook Not Closed");
				}
			}
		}
	}

	private static String getCellValueAsString(Cell cell) {
		switch (cell.getCellType()) {
		case STRING:
			return cell.getStringCellValue().trim();
		case BOOLEAN:
			return Boolean.toString(cell.getBooleanCellValue());
		case NUMERIC:
			try {
				if (DateUtil.isCellDateFormatted(cell)) {
					Date date = cell.getDateCellValue();
					Instant instant = date.toInstant();
					return instant.atZone(java.time.ZoneOffset.UTC).toLocalDateTime().toString();
				} else {
					DataFormatter formatter = new DataFormatter();
					return formatter.formatCellValue(cell);
				}
			} catch (Exception e) {
				e.printStackTrace();
				return null;
			}
		case FORMULA:
			return cell.getCellFormula();
		case BLANK:
		default:
			return "";
		}
	}
}
