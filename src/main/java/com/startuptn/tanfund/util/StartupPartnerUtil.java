package com.startuptn.tanfund.util;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.entitymodel.ErrorLogModel;
import com.startuptn.tanfund.entitymodel.PanelRoundJuryModel;
import com.startuptn.tanfund.entitymodel.PanelRoundQuestionsModel;
import com.startuptn.tanfund.entitymodel.PanelRoundsModel;
import com.startuptn.tanfund.entitymodel.PartnerHubMappingModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundJuryModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsModel;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;
import com.startuptn.tanfund.entitymodel.StartupStatusHistoryModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.UserProfileModel;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.ErrorLogRepository;
import com.startuptn.tanfund.repository.PanelRoundJuryRepository;
import com.startuptn.tanfund.repository.PanelRoundQuestionsRepository;
import com.startuptn.tanfund.repository.PanelRoundsRepository;
import com.startuptn.tanfund.repository.PartnerHubMappingRespository;
import com.startuptn.tanfund.repository.StartupApplicationRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundJuryRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundQuestionsRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundRepository;
import com.startuptn.tanfund.repository.StartupPartnerRepository;
import com.startuptn.tanfund.repository.StartupStatusHistoryRepository;
import com.startuptn.tanfund.repository.UserProfileRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.service.implementation.StartupApplicationPDFServiceImpl;

@Service
@EnableAsync
public class StartupPartnerUtil {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final String className = "StartupPartnerUtil";

	@Autowired
	private UserProfileRepository userProfileRepository;

	@Autowired
	private StartupStatusHistoryRepository startupStatusHistoryRepository;

	@Autowired
	private StartupPartnerRepository startupPartnerRepository;

	@Autowired
	private StartupApplicationRepository startupApplicationRepository;

	@Autowired
	private ErrorLogRepository errorLogRepository;

	@Autowired
	private EmailUtil emailUtil;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private StartupPanelRoundJuryRepository startupPanelRoundJuryRepository;

	@Autowired
	private GeneralConfigUtil generalConfigUtil;

	@Autowired
	private PartnerHubMappingRespository partnerHubMappingRespository;

	@Autowired
	private PanelRoundsRepository panelRoundsRepository;

	@Autowired
	private PanelRoundJuryRepository panelRoundJuryRepository;

	@Autowired
	private StartupPanelRoundRepository startupPanelRoundRepository;

	@Autowired
	private StartupPanelRoundQuestionsRepository startupPanelRoundQuestionsRepository;

	@Autowired
	private PanelRoundQuestionsRepository panelRoundQuestionsRepository;

	@Autowired
	private StartupApplicationPDFServiceImpl applicationPDF;

	@Autowired
	private EmailUtilV2 emailUtilV2;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Async
	public void assignPartnerToStartup(UserModel userModel) {
		final String methodName = "assignPartnerToStartup";
		String username = userModel.getName();
		try {
			// Associate Startup to respective partners
			List<HashMap> partnerMapList = new ArrayList<>();
			HashMap partnerMap = new HashMap<>();

			StartupApplicationModel startupApplicationModel = startupApplicationRepository
					.findByUseridAndActive(userModel.getId(), true);

			if (startupApplicationModel != null) {
				logger.info("assignPartnerToStartup for Startup " + userModel.getName());
				// Check fundingstatus
				if (startupApplicationModel.getPreviousfundingrounds() != null) {
					List<UserProfileModel> partnerList = userProfileRepository.findByFundingstatusesContainsIgnoreCase(
							startupApplicationModel.getPreviousfundingrounds());
					if (partnerList != null) {
						for (UserProfileModel partners : partnerList) {
							boolean addedInExisting = false;
							for (HashMap partner : partnerMapList) {
								if (partner.get("id").equals(partners.getUserid())) {
									if (partner.get("fundingstatus") != null) {
										addedInExisting = true;
										break;
									} else {
										partner.put("fundingstatus", true);
										addedInExisting = true;
										break;
									}
								}
							}
							if (!addedInExisting) {
								partnerMap = new HashMap();
								partnerMap.put("id", partners.getUserid());
								partnerMap.put("roleid", partners.getRoleid());
								partnerMap.put("fundprogramversionid", partners.getFundingprogramversionconfigid());
								partnerMap.put("fundingstatus", true);
								partnerMapList.add(partnerMap);
							}
						}
					}
				}

				// Check Sector
				if (startupApplicationModel.getSector() != null) {
					List<UserProfileModel> partnerList = userProfileRepository
							.findByPreferredsectorsContainsIgnoreCase(startupApplicationModel.getSector());
					if (partnerList != null) {
						for (UserProfileModel partners : partnerList) {
							boolean addedInExisting = false;
							for (HashMap partner : partnerMapList) {
								if (partner.get("id").equals(partners.getUserid())) {
									if (partner.get("sector") != null) {
										addedInExisting = true;
										break;
									} else {
										partner.put("sector", true);
										addedInExisting = true;
										break;
									}
								}
							}
							if (!addedInExisting) {
								partnerMap = new HashMap();
								partnerMap.put("id", partners.getUserid());
								partnerMap.put("roleid", partners.getRoleid());
								partnerMap.put("fundprogramversionid", partners.getFundingprogramversionconfigid());
								partnerMap.put("sector", true);
								partnerMapList.add(partnerMap);
							}
						}
					}
				}

				// Check investticketsize
				if (startupApplicationModel.getInvestticketsize() != null) {
					List<UserProfileModel> partnerList = userProfileRepository
							.findByInvestticketsizeContainsIgnoreCase(startupApplicationModel.getInvestticketsize());
					if (partnerList != null) {
						for (UserProfileModel partners : partnerList) {
							boolean addedInExisting = false;
							for (HashMap partner : partnerMapList) {
								if (partner.get("id").equals(partners.getUserid())) {
									if (partner.get("investticketsize") != null) {
										addedInExisting = true;
										break;
									} else {
										partner.put("investticketsize", true);
										addedInExisting = true;
										break;
									}
								}
							}
							if (!addedInExisting) {
								partnerMap = new HashMap();
								partnerMap.put("id", partners.getUserid());
								partnerMap.put("roleid", partners.getRoleid());
								partnerMap.put("fundprogramversionid", partners.getFundingprogramversionconfigid());
								partnerMap.put("investticketsize", true);
								partnerMapList.add(partnerMap);
							}
						}
					}
				}

				// Check startupstage
				if (startupApplicationModel.getStartupstage() != null) {
					List<UserProfileModel> partnerList = userProfileRepository
							.findByStartupstagesContainsIgnoreCase(startupApplicationModel.getStartupstage());
					if (partnerList != null) {
						for (UserProfileModel partners : partnerList) {
							boolean addedInExisting = false;
							for (HashMap partner : partnerMapList) {
								if (partner.get("id").equals(partners.getUserid())) {
									if (partner.get("startupstage") != null) {
										addedInExisting = true;
										break;
									} else {
										partner.put("startupstage", true);
										addedInExisting = true;
										break;
									}
								}
							}
							if (!addedInExisting) {
								partnerMap = new HashMap();
								partnerMap.put("id", partners.getUserid());
								partnerMap.put("roleid", partners.getRoleid());
								partnerMap.put("fundprogramversionid", partners.getFundingprogramversionconfigid());
								partnerMap.put("startupstage", true);
								partnerMapList.add(partnerMap);
							}
						}
					}
				}

				// Check revenustage
				if (startupApplicationModel.getRevenustage() != null) {
					List<UserProfileModel> partnerList = userProfileRepository
							.findByRevenuestageContainsIgnoreCase(startupApplicationModel.getRevenustage());
					if (partnerList != null) {
						for (UserProfileModel partners : partnerList) {
							boolean addedInExisting = false;
							for (HashMap partner : partnerMapList) {
								if (partner.get("id").equals(partners.getUserid())) {
									if (partner.get("revenustage") != null) {
										addedInExisting = true;
										break;
									} else {
										partner.put("revenustage", true);
										addedInExisting = true;
										break;

									}
								}
							}
							if (!addedInExisting) {
								partnerMap = new HashMap();
								partnerMap.put("id", partners.getUserid());
								partnerMap.put("roleid", partners.getRoleid());
								partnerMap.put("fundprogramversionid", partners.getFundingprogramversionconfigid());
								partnerMap.put("revenustage", true);
								partnerMapList.add(partnerMap);
							}
						}
					}
				}
				// Check instrumenttype
				if (startupApplicationModel.getInvestmentinstrumenttype() != null) {
					List<UserProfileModel> partnerList = userProfileRepository
							.findByInvestmentinstrumenttypeContainsIgnoreCase(
									startupApplicationModel.getInvestmentinstrumenttype());
					if (partnerList != null) {
						for (UserProfileModel partners : partnerList) {
							boolean addedInExisting = false;
							for (HashMap partner : partnerMapList) {
								if (partner.get("id").equals(partners.getUserid())) {
									if (partner.get("instrumenttype") != null) {
										addedInExisting = true;
										break;
									} else {
										partner.put("instrumenttype", true);
										addedInExisting = true;
										break;

									}
								}
							}
							if (!addedInExisting) {
								partnerMap = new HashMap();
								partnerMap.put("id", partners.getUserid());
								partnerMap.put("roleid", partners.getRoleid());
								partnerMap.put("fundprogramversionid", partners.getFundingprogramversionconfigid());
								partnerMap.put("instrumenttype", true);
								partnerMapList.add(partnerMap);
							}
						}
					}
				}
			}

			// Check districts
			if (startupApplicationModel.getCity() != null) {
				String cityType = "";
				List<String> tier1Cities = generalConfigUtil.tier1Cities();
				for (String city : tier1Cities) {
					if (city.equalsIgnoreCase(startupApplicationModel.getCity())) {
						cityType = "Tier I";
						break;
					}
				}

				if (cityType.isEmpty()) {
					List<String> tier2Cities = generalConfigUtil.tier2Cities();
					for (String city : tier2Cities) {
						if (city.equalsIgnoreCase(startupApplicationModel.getCity())) {
							cityType = "Tier II";
							break;
						}
					}
				}

				if (cityType.isEmpty()) {
					List<String> tier3Cities = generalConfigUtil.tier3Cities();
					for (String city : tier3Cities) {
						if (city.equalsIgnoreCase(startupApplicationModel.getCity())) {
							cityType = "Tier III";
							break;
						}
					}
				}

				List<UserProfileModel> partnerList = userProfileRepository
						.findByGeopreferencesContainsIgnoreCase(cityType);

				List<UserProfileModel> partnerList2 = userProfileRepository.findByAccepttermsandconditions(true);
				if (partnerList2 != null) {
					for (UserProfileModel partners : partnerList2) {
						if (partners.getGeopreferences() == null || partners.getGeopreferences().isEmpty()) {
							partnerList.add(partners);
						}
					}
				}

				if (partnerList != null) {
					for (UserProfileModel partners : partnerList) {
						boolean addedInExisting = false;
						for (HashMap partner : partnerMapList) {
							if (partner.get("id").equals(partners.getUserid())) {
								if (partner.get("city") != null) {
									addedInExisting = true;
									break;
								} else {
									partner.put("city", true);
									addedInExisting = true;
									break;

								}
							}
						}
						if (!addedInExisting) {
							partnerMap = new HashMap();
							partnerMap.put("id", partners.getUserid());
							partnerMap.put("roleid", partners.getRoleid());
							partnerMap.put("fundprogramversionid", partners.getFundingprogramversionconfigid());
							partnerMap.put("city", true);
							partnerMapList.add(partnerMap);
						}
					}
				}
			}

			// Check businessmodel
			if (startupApplicationModel.getBusinessmodel() != null) {
				List<UserProfileModel> partnerList = userProfileRepository
						.findByBusinessmodelsContainsIgnoreCase(startupApplicationModel.getBusinessmodel());
				if (partnerList != null) {
					for (UserProfileModel partners : partnerList) {
						boolean addedInExisting = false;
						for (HashMap partner : partnerMapList) {
							if (partner.get("id").equals(partners.getUserid())) {
								if (partner.get("businessmodel") != null) {
									addedInExisting = true;
									break;
								} else {
									partner.put("businessmodel", true);
									addedInExisting = true;
									break;
								}
							}
						}
						if (!addedInExisting) {
							partnerMap = new HashMap();
							partnerMap.put("id", partners.getUserid());
							partnerMap.put("roleid", partners.getRoleid());
							partnerMap.put("fundprogramversionid", partners.getFundingprogramversionconfigid());
							partnerMap.put("businessmodel", true);
							partnerMapList.add(partnerMap);
						}
					}
				}
			}

			// investortype
			if (startupApplicationModel.getPrefinvestortype() != null) {

				String[] stringArray = {};
				if (startupApplicationModel.getPrefinvestortype().contains("#")) {
					stringArray = startupApplicationModel.getPrefinvestortype().split("#");
				} else {
					stringArray = new String[] { startupApplicationModel.getPrefinvestortype() };
				}

				Set<Long> partnerIdList = new HashSet<>();
				for (String investortype : stringArray) {
					List<UserProfileModel> partnerList = userProfileRepository
							.findByOrganizationtypeContainsIgnoreCase(investortype);
					for (UserProfileModel userProfileModel : partnerList) {
						partnerIdList.add(userProfileModel.getUserid());
					}
				}

				if (partnerIdList.size() > 0) {
					for (Long partnerId : partnerIdList) {
						UserProfileModel partners = userProfileRepository.findByUserid(partnerId);
						boolean addedInExisting = false;
						for (HashMap partner : partnerMapList) {
							if (partner.get("id").equals(partners.getUserid())) {
								if (partner.get("investortype") != null) {
									addedInExisting = true;
									break;
								} else {
									partner.put("investortype", true);
									addedInExisting = true;
									break;
								}
							}
						}
						if (!addedInExisting) {
							partnerMap = new HashMap();
							partnerMap.put("id", partners.getUserid());
							partnerMap.put("roleid", partners.getRoleid());
							partnerMap.put("fundprogramversionid", partners.getFundingprogramversionconfigid());
							partnerMap.put("investortype", true);
							partnerMapList.add(partnerMap);
						}
					}
				}
			}

			if (partnerMapList.size() > 0) {
				StartupStatusHistoryModel startupStatusHistory = new StartupStatusHistoryModel();
				for (HashMap partner : partnerMapList) {
					if ((partner.get("sector") != null && partner.get("sector").equals(true))
							&& (partner.get("investticketsize") != null && partner.get("investticketsize").equals(true))
							&& (partner.get("startupstage") != null && partner.get("startupstage").equals(true))
							&& (partner.get("fundingstatus") != null && partner.get("fundingstatus").equals(true))
							&& (partner.get("revenustage") != null && partner.get("revenustage").equals(true))
							&& (partner.get("instrumenttype") != null && partner.get("instrumenttype").equals(true))
							&& (partner.get("businessmodel") != null && partner.get("businessmodel").equals(true))
							&& (partner.get("city") != null && partner.get("city").equals(true))
							&& (partner.get("investortype") != null && partner.get("investortype").equals(true))) {

						// check entry already exists
						StartupPartnerModel startupPartnerModel = startupPartnerRepository
								.findByPartnerorinvestoridAndStartupidAndActive(
										Long.valueOf(partner.get("id").toString()), userModel.getId(), true);
						if (startupPartnerModel == null) {
							startupPartnerModel = StartupPartnerModel.builder()
									.partnerorinvestorid(Long.valueOf(partner.get("id").toString()))
									.startupid(userModel.getId()).selected(0).fund("tanfund")
									.fundingprogramversionconfigid(
											Long.valueOf(partner.get("fundprogramversionid").toString()))
									.active(true).createdby(username).startupname(userModel.getName())
									.partnername(
											userRepository.getName(Long.valueOf(partner.get("id").toString()), true))
									.createdtimestamp(ZonedDateTime.now()).build();
							startupPartnerRepository.save(startupPartnerModel);
							logger.info("Partners Associated for startup - " + userModel.getName());
						} else {
							if (!startupPartnerModel.getFund().contains("tanfund")) {
								String fund = startupPartnerModel.getFund() + ",tanfund";
								startupPartnerModel.setFund(fund);
								startupPartnerRepository.save(startupPartnerModel);
							}
						}

						startupStatusHistory = StartupStatusHistoryModel.builder().fromStatus(0).toStatus(0)
								.startupId(startupPartnerModel.getStartupid()).active(true)
								.createdby(jwtTokenUtil.getUserName()).createdtime(ZonedDateTime.now()).build();

						if (startupStatusHistory.getFromStatus() != startupStatusHistory.getToStatus()) {
							startupStatusHistoryRepository.save(startupStatusHistory);
						}
					}
				}
			}

			HashMap<String, String> hashmap = new HashMap<>();
			hashmap.put("startupname", userModel.getName());
			hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
			hashmap.put("receiver", "Tanfund SCST Team");
			emailUtilV2.sendEmail(userModel.getEmail(), hashmap, "APPLICATION_SUBMITTED", "scst");

		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			ErrorLogModel errorLogModel = ErrorLogModel
					.builder().addressed(false).code("1000").message("Partners not assigned to startup :: "
							+ userModel.getName() + " :: with Id :: " + userModel.getId())
					.occurredtime(ZonedDateTime.now()).build();
			errorLogRepository.save(errorLogModel);

			emailUtil.sendErrorMailToAdmin("", errorLogModel.getCode(), errorLogModel.getMessage());

		}
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Async
	public void assignStartupToPartner(UserProfileModel userProfileModel, String username) {
		final String methodName = "assignStartupToPartner";
		try {
			// Associate Startup to respective partners
			List<HashMap> startupMapList = new ArrayList<>();
			HashMap startupMap = new HashMap<>();

			List<Long> startupsList = startupApplicationRepository.getIdsByAccepttermsandconditionsAndActive(true,
					true);

			if (startupsList != null && startupsList.size() > 0) {
				List<StartupApplicationModel> startupApplicationModelList = startupApplicationRepository
						.findByUseridInAndActive(startupsList, true);

				if (startupApplicationModelList != null && startupApplicationModelList.size() > 0) {
					for (StartupApplicationModel StartupDetailsModel : startupApplicationModelList) {

						// fundingstatus

						if (userProfileModel.getFundingstatuses() != null) {
							String[] stringArray = {};
							if (userProfileModel.getFundingstatuses().contains("#")) {
								stringArray = userProfileModel.getFundingstatuses().split("#");
							} else {
								stringArray = new String[] { userProfileModel.getFundingstatuses() };
							}
							for (String fundingstatus : stringArray) {
								if (StartupDetailsModel.getPreviousfundingrounds() != null) {
									if (!StartupDetailsModel.getPreviousfundingrounds().isEmpty()) {
										if (StartupDetailsModel.getPreviousfundingrounds().toLowerCase()
												.contains(fundingstatus.toLowerCase())) {

											boolean addedInExisting = false;
											for (HashMap startup : startupMapList) {
												if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
													if (startup.get("fundingstatus") != null) {
														addedInExisting = true;
														break;
													} else {
														startup.put("fundingstatus", true);
														addedInExisting = true;
														break;
													}
												}
											}
											if (!addedInExisting) {
												startupMap = new HashMap();
												startupMap.put("id", StartupDetailsModel.getUserid());
												startupMap.put("fundingstatus", true);
												startupMapList.add(startupMap);
											}
										}
									}
								}
							}
						}

						// sectors
						if (userProfileModel.getPreferredsectors() != null) {
							String[] stringArray = {};
							if (userProfileModel.getPreferredsectors().contains("#")) {
								stringArray = userProfileModel.getPreferredsectors().split("#");
							} else {
								stringArray = new String[] { userProfileModel.getPreferredsectors() };
							}
							for (String sector : stringArray) {
								if (StartupDetailsModel.getSector() != null) {
									if (!StartupDetailsModel.getSector().isEmpty()) {
										if (StartupDetailsModel.getSector().toLowerCase()
												.contains(sector.toLowerCase())) {

											boolean addedInExisting = false;
											for (HashMap startup : startupMapList) {
												if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
													if (startup.get("sector") != null) {
														addedInExisting = true;
														break;
													} else {
														startup.put("sector", true);
														addedInExisting = true;
														break;
													}
												}
											}
											if (!addedInExisting) {
												startupMap = new HashMap();
												startupMap.put("id", StartupDetailsModel.getUserid());
												startupMap.put("sector", true);
												startupMapList.add(startupMap);
											}
										}
									}
								}
							}
						}

						// investticketsize
						if (userProfileModel.getInvestticketsize() != null) {
							String[] stringArray = {};
							if (userProfileModel.getInvestticketsize().contains("#")) {
								stringArray = userProfileModel.getInvestticketsize().split("#");
							} else {
								stringArray = new String[] { userProfileModel.getInvestticketsize() };
							}
							for (String investticketsize : stringArray) {
								if (StartupDetailsModel.getInvestticketsize() != null) {
									if (!StartupDetailsModel.getInvestticketsize().isEmpty()) {
										if (StartupDetailsModel.getInvestticketsize().toLowerCase()
												.contains(investticketsize.toLowerCase())) {

											boolean addedInExisting = false;
											for (HashMap startup : startupMapList) {
												if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
													if (startup.get("investticketsize") != null) {
														addedInExisting = true;
														break;
													} else {
														startup.put("investticketsize", true);
														addedInExisting = true;
														break;
													}
												}
											}
											if (!addedInExisting) {
												startupMap = new HashMap();
												startupMap.put("id", StartupDetailsModel.getUserid());
												startupMap.put("investticketsize", true);
												startupMapList.add(startupMap);
											}
										}
									}
								}
							}
						}

						// startupstage
						if (userProfileModel.getStartupstages() != null) {
							String[] stringArray = {};
							if (userProfileModel.getStartupstages().contains("#")) {
								stringArray = userProfileModel.getStartupstages().split("#");
							} else {
								stringArray = new String[] { userProfileModel.getStartupstages() };
							}
							for (String startupstage : stringArray) {
								if (StartupDetailsModel.getStartupstage() != null) {
									if (!StartupDetailsModel.getStartupstage().isEmpty()) {
										if (StartupDetailsModel.getStartupstage().toLowerCase()
												.contains(startupstage.toLowerCase())) {

											boolean addedInExisting = false;
											for (HashMap startup : startupMapList) {
												if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
													if (startup.get("startupstage") != null) {
														addedInExisting = true;
														break;
													} else {
														startup.put("startupstage", true);
														addedInExisting = true;
														break;
													}
												}
											}
											if (!addedInExisting) {
												startupMap = new HashMap();
												startupMap.put("id", StartupDetailsModel.getUserid());
												startupMap.put("startupstage", true);
												startupMapList.add(startupMap);
											}
										}
									}
								}
							}
						}

						if (userProfileModel.getRevenuestage() != null) {
							String[] stringArray = {};
							if (userProfileModel.getRevenuestage().contains("#")) {
								stringArray = userProfileModel.getRevenuestage().split("#");
							} else {
								stringArray = new String[] { userProfileModel.getRevenuestage() };
							}
							for (String revenueStage : stringArray) {
								if (StartupDetailsModel.getRevenustage() != null) {
									if (!StartupDetailsModel.getRevenustage().isEmpty()) {
										if (StartupDetailsModel.getRevenustage().toLowerCase()
												.contains(revenueStage.toLowerCase())) {

											boolean addedInExisting = false;
											for (HashMap startup : startupMapList) {
												if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
													if (startup.get("revenueStage") != null) {
														addedInExisting = true;
														break;
													} else {
														startup.put("revenueStage", true);
														addedInExisting = true;
														break;
													}
												}
											}
											if (!addedInExisting) {
												startupMap = new HashMap();
												startupMap.put("id", StartupDetailsModel.getUserid());
												startupMap.put("revenueStage", true);
												startupMapList.add(startupMap);
											}
										}
									}
								}
							}
						}

						// instrumenttype
						if (userProfileModel.getInvestmentinstrumenttype() != null) {
							String[] stringArray = {};
							if (userProfileModel.getInvestmentinstrumenttype().contains("#")) {
								stringArray = userProfileModel.getInvestmentinstrumenttype().split("#");
							} else {
								stringArray = new String[] { userProfileModel.getInvestmentinstrumenttype() };
							}
							for (String instrumenttype : stringArray) {
								if (StartupDetailsModel.getInvestmentinstrumenttype() != null) {
									if (!StartupDetailsModel.getInvestmentinstrumenttype().isEmpty()) {
										if (StartupDetailsModel.getInvestmentinstrumenttype().toLowerCase()
												.contains(instrumenttype.toLowerCase())) {

											boolean addedInExisting = false;
											for (HashMap startup : startupMapList) {
												if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
													if (startup.get("instrumenttype") != null) {
														addedInExisting = true;
														break;
													} else {
														startup.put("instrumenttype", true);
														addedInExisting = true;
														break;
													}
												}
											}
											if (!addedInExisting) {
												startupMap = new HashMap();
												startupMap.put("id", StartupDetailsModel.getUserid());
												startupMap.put("instrumenttype", true);
												startupMapList.add(startupMap);
											}
										}
									}
								}
							}
						}

						// district
						if (userProfileModel.getGeopreferences() != null) {
							if (!userProfileModel.getGeopreferences().isEmpty()) {
								String[] stringArray = {};
								if (userProfileModel.getGeopreferences().contains("#")) {
									stringArray = userProfileModel.getGeopreferences().split("#");
								} else {
									stringArray = new String[] { userProfileModel.getGeopreferences() };
								}
								for (String geopref : stringArray) {

									String cityType = "";
									List<String> tier1Cities = generalConfigUtil.tier1Cities();
									for (String city : tier1Cities) {
										if (city.equalsIgnoreCase(StartupDetailsModel.getCity())) {
											cityType = "Tier I";
											break;
										}
									}

									if (cityType.isEmpty()) {
										List<String> tier2Cities = generalConfigUtil.tier2Cities();
										for (String city : tier2Cities) {
											if (city.equalsIgnoreCase(StartupDetailsModel.getCity())) {
												cityType = "Tier II";
												break;
											}
										}
									}

									if (cityType.isEmpty()) {
										List<String> tier3Cities = generalConfigUtil.tier3Cities();
										for (String city : tier3Cities) {
											if (city.equalsIgnoreCase(StartupDetailsModel.getCity())) {
												cityType = "Tier III";
												break;
											}
										}
									}

									if (cityType.toLowerCase().contains(geopref.toLowerCase())) {

										boolean addedInExisting = false;
										for (HashMap startup : startupMapList) {
											if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
												if (startup.get("city") != null) {
													addedInExisting = true;
													break;
												} else {
													startup.put("city", true);
													addedInExisting = true;
													break;
												}
											}
										}
										if (!addedInExisting) {
											startupMap = new HashMap();
											startupMap.put("id", StartupDetailsModel.getUserid());
											startupMap.put("city", true);
											startupMapList.add(startupMap);
										}
									}
								}
							} else {
								startupMap = new HashMap();
								startupMap.put("id", StartupDetailsModel.getUserid());
								startupMap.put("city", true);
								startupMapList.add(startupMap);
							}
						} else {
							startupMap = new HashMap();
							startupMap.put("id", StartupDetailsModel.getUserid());
							startupMap.put("city", true);
							startupMapList.add(startupMap);
						}

						// businessmodel
						if (userProfileModel.getBusinessmodels() != null) {
							String[] stringArray = {};
							if (userProfileModel.getBusinessmodels().contains("#")) {
								stringArray = userProfileModel.getBusinessmodels().split("#");
							} else {
								stringArray = new String[] { userProfileModel.getBusinessmodels() };
							}
							for (String businessmodel : stringArray) {
								if (StartupDetailsModel.getBusinessmodel() != null) {
									if (!StartupDetailsModel.getBusinessmodel().isEmpty()) {
										if (StartupDetailsModel.getBusinessmodel().toLowerCase()
												.contains(businessmodel.toLowerCase())) {

											boolean addedInExisting = false;
											for (HashMap startup : startupMapList) {
												if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
													if (startup.get("businessmodel") != null) {
														addedInExisting = true;
														break;
													} else {
														startup.put("businessmodel", true);
														addedInExisting = true;
														break;
													}
												}
											}
											if (!addedInExisting) {
												startupMap = new HashMap();
												startupMap.put("id", StartupDetailsModel.getUserid());
												startupMap.put("businessmodel", true);
												startupMapList.add(startupMap);
											}
										}
									}
								}
							}
						}

						// investortype
						if (userProfileModel.getOrganizationtype() != null) {
							if (StartupDetailsModel.getPrefinvestortype() != null) {
								if (!StartupDetailsModel.getPrefinvestortype().isEmpty()) {
									if (StartupDetailsModel.getPrefinvestortype().toLowerCase()
											.contains(userProfileModel.getOrganizationtype().toLowerCase())) {

										boolean addedInExisting = false;
										for (HashMap startup : startupMapList) {
											if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
												if (startup.get("investortype") != null) {
													addedInExisting = true;
													break;
												} else {
													startup.put("investortype", true);
													addedInExisting = true;
													break;
												}
											}
										}
										if (!addedInExisting) {
											startupMap = new HashMap();
											startupMap.put("id", StartupDetailsModel.getUserid());
											startupMap.put("investortype", true);
											startupMapList.add(startupMap);
										}
									}
								}
							}
						}
					}
				}
				if (startupMapList.size() > 0) {
					for (HashMap startup : startupMapList) {
						if ((startup.get("fundingstatus") != null && startup.get("fundingstatus").equals(true)
								&& (startup.get("sector") != null && startup.get("sector").equals(true))
								&& (startup.get("investticketsize") != null
										&& startup.get("investticketsize").equals(true))
								&& (startup.get("startupstage") != null && startup.get("startupstage").equals(true))
								&& startup.get("revenueStage") != null && startup.get("revenueStage").equals(true))
								&& (startup.get("instrumenttype") != null && startup.get("instrumenttype").equals(true))
								&& (startup.get("businessmodel") != null && startup.get("businessmodel").equals(true))
								&& (startup.get("city") != null && startup.get("city").equals(true))
								&& (startup.get("investortype") != null && startup.get("investortype").equals(true))) {

							StartupPartnerModel startupPartnerModel = startupPartnerRepository
									.findByPartnerorinvestoridAndStartupidAndActive(userProfileModel.getUserid(),
											Long.valueOf(startup.get("id").toString()), true);
							if (startupPartnerModel == null) {
								startupPartnerModel = StartupPartnerModel.builder().fund("tanfund")
										.partnerorinvestorid(userProfileModel.getUserid())
										.startupid(Long.valueOf(startup.get("id").toString())).selected(0)
										.startupname(userRepository.getName(Long.valueOf(startup.get("id").toString()),
												true))
										.partnername(userRepository.getName(userProfileModel.getUserid(), true))
										.fundingprogramversionconfigid(
												userProfileModel.getFundingprogramversionconfigid())
										.active(true).createdby(username).createdtimestamp(ZonedDateTime.now()).build();
								startupPartnerRepository.save(startupPartnerModel);

								logger.info("Partners Associated for startup - " + username);
							}
						}
					}
				}
			}

		} catch (

		Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			ErrorLogModel errorLogModel = ErrorLogModel
					.builder().addressed(false).code("1001").message("Startups not assigned to Partner :: " + username
							+ " :: with Partner Id :: " + userProfileModel.getUserid())
					.occurredtime(ZonedDateTime.now()).build();
			errorLogRepository.save(errorLogModel);

			emailUtil.sendErrorMailToAdmin("", errorLogModel.getCode(), errorLogModel.getMessage());

		}
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public ResponseEntity<ResponseDTO> assignStartupToPartnerManual(Long id) {
		ResponseDTO responseDTO = new ResponseDTO();
		final String methodName = "assignStartupToPartner";
		try {
			// Associate Startup to respective partners
			List<HashMap> startupMapList = new ArrayList<>();
			HashMap startupMap = new HashMap<>();
			UserProfileModel userProfileModel = userProfileRepository.findByUserid(id);
			if (userProfileModel == null)
				throw new TanfundException(ErrorEnum.INVALID_USERID);

			List<Long> startupsList = startupApplicationRepository.getIdsByAccepttermsandconditionsAndActive(true,
					true);

			if (startupsList != null && startupsList.size() > 0) {
				List<StartupApplicationModel> startupApplicationModelList = startupApplicationRepository
						.findByUseridInAndActive(startupsList, true);

				if (startupApplicationModelList != null && startupApplicationModelList.size() > 0) {
					for (StartupApplicationModel StartupDetailsModel : startupApplicationModelList) {

						// fundingstatus
						if (userProfileModel.getFundingstatuses() != null) {
							String[] stringArray = {};
							if (userProfileModel.getFundingstatuses().contains("#")) {
								stringArray = userProfileModel.getFundingstatuses().split("#");
							} else {
								stringArray = new String[] { userProfileModel.getFundingstatuses() };
							}
							for (String fundingstatus : stringArray) {
								if (StartupDetailsModel.getPreviousfundingrounds() != null) {
									if (!StartupDetailsModel.getPreviousfundingrounds().isEmpty()) {
										if (StartupDetailsModel.getPreviousfundingrounds().toLowerCase()
												.contains(fundingstatus.toLowerCase())) {

											boolean addedInExisting = false;
											for (HashMap startup : startupMapList) {
												if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
													if (startup.get("fundingstatus") != null) {
														addedInExisting = true;
														break;
													} else {
														startup.put("fundingstatus", true);
														addedInExisting = true;
														break;
													}
												}
											}
											if (!addedInExisting) {
												startupMap = new HashMap();
												startupMap.put("id", StartupDetailsModel.getUserid());
												startupMap.put("fundingstatus", true);
												startupMapList.add(startupMap);
											}
										}
									}
								}
							}
						}

						// sectors
						if (userProfileModel.getPreferredsectors() != null) {
							String[] stringArray = {};
							if (userProfileModel.getPreferredsectors().contains("#")) {
								stringArray = userProfileModel.getPreferredsectors().split("#");
							} else {
								stringArray = new String[] { userProfileModel.getPreferredsectors() };
							}
							for (String sector : stringArray) {
								if (StartupDetailsModel.getSector() != null) {
									if (!StartupDetailsModel.getSector().isEmpty()) {
										if (StartupDetailsModel.getSector().toLowerCase()
												.contains(sector.toLowerCase())) {
											boolean addedInExisting = false;
											for (HashMap startup : startupMapList) {
												if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
													if (startup.get("sector") != null) {
														addedInExisting = true;
														break;
													} else {
														startup.put("sector", true);
														addedInExisting = true;
														break;
													}
												}
											}
											if (!addedInExisting) {
												startupMap = new HashMap();
												startupMap.put("id", StartupDetailsModel.getUserid());
												startupMap.put("sector", true);
												startupMapList.add(startupMap);
											}
										}
									}
								}
							}
						}

						// investticketsize
						if (userProfileModel.getInvestticketsize() != null) {
							String[] stringArray = {};
							if (userProfileModel.getInvestticketsize().contains("#")) {
								stringArray = userProfileModel.getInvestticketsize().split("#");
							} else {
								stringArray = new String[] { userProfileModel.getInvestticketsize() };
							}
							for (String investticketsize : stringArray) {
								if (StartupDetailsModel.getInvestticketsize() != null) {
									if (!StartupDetailsModel.getInvestticketsize().isEmpty()) {
										if (StartupDetailsModel.getInvestticketsize().toLowerCase()
												.contains(investticketsize.toLowerCase())) {

											boolean addedInExisting = false;
											for (HashMap startup : startupMapList) {
												if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
													if (startup.get("investticketsize") != null) {
														addedInExisting = true;
														break;
													} else {
														startup.put("investticketsize", true);
														addedInExisting = true;
														break;
													}
												}
											}
											if (!addedInExisting) {
												startupMap = new HashMap();
												startupMap.put("id", StartupDetailsModel.getUserid());
												startupMap.put("investticketsize", true);
												startupMapList.add(startupMap);
											}
										}
									}
								}
							}
						}

						// startupstage
						if (userProfileModel.getStartupstages() != null) {
							String[] stringArray = {};
							if (userProfileModel.getStartupstages().contains("#")) {
								stringArray = userProfileModel.getStartupstages().split("#");
							} else {
								stringArray = new String[] { userProfileModel.getStartupstages() };
							}
							for (String startupstage : stringArray) {
								if (StartupDetailsModel.getStartupstage() != null) {
									if (!StartupDetailsModel.getStartupstage().isEmpty()) {
										if (StartupDetailsModel.getStartupstage().toLowerCase()
												.contains(startupstage.toLowerCase())) {

											boolean addedInExisting = false;
											for (HashMap startup : startupMapList) {
												if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
													if (startup.get("startupstage") != null) {
														addedInExisting = true;
														break;
													} else {
														startup.put("startupstage", true);
														addedInExisting = true;
														break;
													}
												}
											}
											if (!addedInExisting) {
												startupMap = new HashMap();
												startupMap.put("id", StartupDetailsModel.getUserid());
												startupMap.put("startupstage", true);
												startupMapList.add(startupMap);
											}
										}
									}
								}
							}
						}

						if (userProfileModel.getRevenuestage() != null) {
							String[] stringArray = {};
							if (userProfileModel.getRevenuestage().contains("#")) {
								stringArray = userProfileModel.getRevenuestage().split("#");
							} else {
								stringArray = new String[] { userProfileModel.getRevenuestage() };
							}
							for (String revenueStage : stringArray) {
								if (StartupDetailsModel.getRevenustage() != null) {
									if (!StartupDetailsModel.getRevenustage().isEmpty()) {
										if (StartupDetailsModel.getRevenustage().toLowerCase()
												.contains(revenueStage.toLowerCase())) {

											boolean addedInExisting = false;
											for (HashMap startup : startupMapList) {
												if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
													if (startup.get("revenueStage") != null) {
														addedInExisting = true;
														break;
													} else {
														startup.put("revenueStage", true);
														addedInExisting = true;
														break;
													}
												}
											}
											if (!addedInExisting) {
												startupMap = new HashMap();
												startupMap.put("id", StartupDetailsModel.getUserid());
												startupMap.put("revenueStage", true);
												startupMapList.add(startupMap);
											}
										}
									}
								}
							}
						}

						// instrumenttype
						if (userProfileModel.getInvestmentinstrumenttype() != null) {
							String[] stringArray = {};
							if (userProfileModel.getInvestmentinstrumenttype().contains("#")) {
								stringArray = userProfileModel.getInvestmentinstrumenttype().split("#");
							} else {
								stringArray = new String[] { userProfileModel.getInvestmentinstrumenttype() };
							}
							for (String instrumenttype : stringArray) {
								if (StartupDetailsModel.getInvestmentinstrumenttype() != null) {
									if (!StartupDetailsModel.getInvestmentinstrumenttype().isEmpty()) {
										if (StartupDetailsModel.getInvestmentinstrumenttype().toLowerCase()
												.contains(instrumenttype.toLowerCase())) {

											boolean addedInExisting = false;
											for (HashMap startup : startupMapList) {
												if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
													if (startup.get("instrumenttype") != null) {
														addedInExisting = true;
														break;
													} else {
														startup.put("instrumenttype", true);
														addedInExisting = true;
														break;
													}
												}
											}
											if (!addedInExisting) {
												startupMap = new HashMap();
												startupMap.put("id", StartupDetailsModel.getUserid());
												startupMap.put("instrumenttype", true);
												startupMapList.add(startupMap);
											}
										}
									}
								}
							}
						}

						// district
						if (userProfileModel.getGeopreferences() != null) {
							if (!userProfileModel.getGeopreferences().isEmpty()) {
								String[] stringArray = {};
								if (userProfileModel.getGeopreferences().contains("#")) {
									stringArray = userProfileModel.getGeopreferences().split("#");
								} else {
									stringArray = new String[] { userProfileModel.getGeopreferences() };
								}
								for (String geopref : stringArray) {

									String cityType = "";
									List<String> tier1Cities = generalConfigUtil.tier1Cities();
									for (String city : tier1Cities) {
										if (city.equalsIgnoreCase(StartupDetailsModel.getCity())) {
											cityType = "Tier I";
											break;
										}
									}

									if (cityType.isEmpty()) {
										List<String> tier2Cities = generalConfigUtil.tier2Cities();
										for (String city : tier2Cities) {
											if (city.equalsIgnoreCase(StartupDetailsModel.getCity())) {
												cityType = "Tier II";
												break;
											}
										}
									}

									if (cityType.isEmpty()) {
										List<String> tier3Cities = generalConfigUtil.tier3Cities();
										for (String city : tier3Cities) {
											if (city.equalsIgnoreCase(StartupDetailsModel.getCity())) {
												cityType = "Tier III";
												break;
											}
										}
									}

									if (cityType.toLowerCase().contains(geopref.toLowerCase())) {

										boolean addedInExisting = false;
										for (HashMap startup : startupMapList) {
											if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
												if (startup.get("city") != null) {
													addedInExisting = true;
													break;
												} else {
													startup.put("city", true);
													addedInExisting = true;
													break;
												}
											}
										}
										if (!addedInExisting) {
											startupMap = new HashMap();
											startupMap.put("id", StartupDetailsModel.getUserid());
											startupMap.put("city", true);
											startupMapList.add(startupMap);
										}
									}
								}
							} else {
								startupMap = new HashMap();
								startupMap.put("id", StartupDetailsModel.getUserid());
								startupMap.put("city", true);
								startupMapList.add(startupMap);
							}
						} else {
							startupMap = new HashMap();
							startupMap.put("id", StartupDetailsModel.getUserid());
							startupMap.put("city", true);
							startupMapList.add(startupMap);
						}

						// businessmodel
						if (userProfileModel.getBusinessmodels() != null) {
							String[] stringArray = {};
							if (userProfileModel.getBusinessmodels().contains("#")) {
								stringArray = userProfileModel.getBusinessmodels().split("#");
							} else {
								stringArray = new String[] { userProfileModel.getBusinessmodels() };
							}
							for (String businessmodel : stringArray) {
								if (StartupDetailsModel.getBusinessmodel() != null) {
									if (!StartupDetailsModel.getBusinessmodel().isEmpty()) {
										if (StartupDetailsModel.getBusinessmodel().toLowerCase()
												.contains(businessmodel.toLowerCase())) {

											boolean addedInExisting = false;
											for (HashMap startup : startupMapList) {
												if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
													if (startup.get("businessmodel") != null) {
														addedInExisting = true;
														break;
													} else {
														startup.put("businessmodel", true);
														addedInExisting = true;
														break;
													}
												}
											}
											if (!addedInExisting) {
												startupMap = new HashMap();
												startupMap.put("id", StartupDetailsModel.getUserid());
												startupMap.put("businessmodel", true);
												startupMapList.add(startupMap);
											}
										}
									}
								}
							}
						}

						// investortype
						if (userProfileModel.getOrganizationtype() != null) {
							if (StartupDetailsModel.getPrefinvestortype() != null) {
								if (!StartupDetailsModel.getPrefinvestortype().isEmpty()) {
									if (StartupDetailsModel.getPrefinvestortype().toLowerCase()
											.contains(userProfileModel.getOrganizationtype().toLowerCase())) {

										boolean addedInExisting = false;
										for (HashMap startup : startupMapList) {
											if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
												if (startup.get("investortype") != null) {
													addedInExisting = true;
													break;
												} else {
													startup.put("investortype", true);
													addedInExisting = true;
													break;
												}
											}
										}
										if (!addedInExisting) {
											startupMap = new HashMap();
											startupMap.put("id", StartupDetailsModel.getUserid());
											startupMap.put("investortype", true);
											startupMapList.add(startupMap);
										}
									}
								}
							}
						}
					}
				}
				if (startupMapList.size() > 0) {
					for (HashMap startup : startupMapList) {
						if ((startup.get("fundingstatus") != null && startup.get("fundingstatus").equals(true)
								&& (startup.get("sector") != null && startup.get("sector").equals(true))
								&& (startup.get("investticketsize") != null
										&& startup.get("investticketsize").equals(true))
								&& (startup.get("startupstage") != null && startup.get("startupstage").equals(true))
								&& startup.get("revenueStage") != null && startup.get("revenueStage").equals(true))
								&& (startup.get("instrumenttype") != null && startup.get("instrumenttype").equals(true))
								&& (startup.get("businessmodel") != null && startup.get("businessmodel").equals(true))
								&& (startup.get("city") != null && startup.get("city").equals(true))
								&& (startup.get("investortype") != null && startup.get("investortype").equals(true))) {

							StartupPartnerModel startupPartnerModel = startupPartnerRepository
									.findByPartnerorinvestoridAndStartupidAndActive(userProfileModel.getUserid(),
											Long.valueOf(startup.get("id").toString()), true);
							if (startupPartnerModel == null) {
								startupPartnerModel = StartupPartnerModel.builder()
										.partnerorinvestorid(userProfileModel.getUserid()).fund("tanfund")
										.startupid(Long.valueOf(startup.get("id").toString())).selected(0)
										.startupname(userRepository.getName(Long.valueOf(startup.get("id").toString()),
												true))
										.partnername(userRepository.getName(userProfileModel.getUserid(), true))
										.fundingprogramversionconfigid(
												userProfileModel.getFundingprogramversionconfigid())
										.active(true).createdby("Manual").createdtimestamp(ZonedDateTime.now()).build();
								startupPartnerRepository.save(startupPartnerModel);

								logger.info("Partners Associated for startup, startup partner table id "
										+ startupPartnerModel.getId());
							} else {
								if (!startupPartnerModel.getFund().contains("tanfund")) {
									String fund = startupPartnerModel.getFund() + ",tanfund";
									startupPartnerModel.setFund(fund);
									startupPartnerRepository.save(startupPartnerModel);
								}
							}
						}
					}
				}
			}
			responseDTO.setResponseStatus("Success");
			return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			ErrorLogModel errorLogModel = ErrorLogModel.builder().addressed(false).code("1001")
					.message("Startups not assigned to Partner with partner Id :: " + id)
					.occurredtime(ZonedDateTime.now()).build();
			errorLogRepository.save(errorLogModel);

			emailUtil.sendErrorMailToAdmin("", errorLogModel.getCode(), errorLogModel.getMessage());
			responseDTO.setResponseStatus("Failed");
			return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.EXPECTATION_FAILED);

		}
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public ResponseEntity<ResponseDTO> assignStartupToPartnerAuto() {
		final String methodName = "assignStartupToPartner";
		ResponseDTO responseDTO = new ResponseDTO();
		try {
			// Associate Startup to respective partners
			List<HashMap> startupMapList = new ArrayList<>();
			HashMap startupMap = new HashMap<>();
			List<UserProfileModel> userProfileModelList = userProfileRepository.findByAccepttermsandconditions(true);
			if (userProfileModelList != null && userProfileModelList.size() > 0) {
				for (UserProfileModel userProfileModel : userProfileModelList) {

					List<Long> startupsList = startupApplicationRepository
							.getIdsByAccepttermsandconditionsAndActive(true, true);

					if (startupsList != null && startupsList.size() > 0) {
						List<StartupApplicationModel> startupApplicationModelList = startupApplicationRepository
								.findByUseridInAndActive(startupsList, true);

						if (startupApplicationModelList != null && startupApplicationModelList.size() > 0) {
							for (StartupApplicationModel StartupDetailsModel : startupApplicationModelList) {

								// fundingstatus

								if (userProfileModel.getFundingstatuses() != null) {
									String[] stringArray = {};
									if (userProfileModel.getFundingstatuses().contains("#")) {
										stringArray = userProfileModel.getFundingstatuses().split("#");
									} else {
										stringArray = new String[] { userProfileModel.getFundingstatuses() };
									}
									for (String fundingstatus : stringArray) {
										if (StartupDetailsModel.getPreviousfundingrounds() != null) {
											if (!StartupDetailsModel.getPreviousfundingrounds().isEmpty()) {
												if (StartupDetailsModel.getPreviousfundingrounds().toLowerCase()
														.contains(fundingstatus.toLowerCase())) {

													boolean addedInExisting = false;
													for (HashMap startup : startupMapList) {
														if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
															if (startup.get("fundingstatus") != null) {
																addedInExisting = true;
																break;
															} else {
																startup.put("fundingstatus", true);
																addedInExisting = true;
																break;
															}
														}
													}
													if (!addedInExisting) {
														startupMap = new HashMap();
														startupMap.put("id", StartupDetailsModel.getUserid());
														startupMap.put("fundingstatus", true);
														startupMapList.add(startupMap);
													}
												}
											}
										}
									}
								}

								// sectors
								if (userProfileModel.getPreferredsectors() != null) {
									String[] stringArray = {};
									if (userProfileModel.getPreferredsectors().contains("#")) {
										stringArray = userProfileModel.getPreferredsectors().split("#");
									} else {
										stringArray = new String[] { userProfileModel.getPreferredsectors() };
									}
									for (String sector : stringArray) {

										if (StartupDetailsModel.getSector() != null) {
											if (!StartupDetailsModel.getSector().isEmpty()) {

												if (StartupDetailsModel.getSector().toLowerCase()
														.contains(sector.toLowerCase())) {
													boolean addedInExisting = false;
													for (HashMap startup : startupMapList) {
														if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
															if (startup.get("sector") != null) {
																addedInExisting = true;
																break;
															} else {
																startup.put("sector", true);
																addedInExisting = true;
																break;
															}
														}
													}
													if (!addedInExisting) {
														startupMap = new HashMap();
														startupMap.put("id", StartupDetailsModel.getUserid());
														startupMap.put("sector", true);
														startupMapList.add(startupMap);
													}
												}
											}
										}
									}
								}

								// investticketsize
								if (userProfileModel.getInvestticketsize() != null) {
									String[] stringArray = {};
									if (userProfileModel.getInvestticketsize().contains("#")) {
										stringArray = userProfileModel.getInvestticketsize().split("#");
									} else {
										stringArray = new String[] { userProfileModel.getInvestticketsize() };
									}
									for (String investticketsize : stringArray) {
										if (StartupDetailsModel.getInvestticketsize() != null) {
											if (!StartupDetailsModel.getInvestticketsize().isEmpty()) {
												if (StartupDetailsModel.getInvestticketsize().toLowerCase()
														.contains(investticketsize.toLowerCase())) {

													boolean addedInExisting = false;
													for (HashMap startup : startupMapList) {
														if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
															if (startup.get("investticketsize") != null) {
																addedInExisting = true;
																break;
															} else {
																startup.put("investticketsize", true);
																addedInExisting = true;
																break;
															}
														}
													}
													if (!addedInExisting) {
														startupMap = new HashMap();
														startupMap.put("id", StartupDetailsModel.getUserid());
														startupMap.put("investticketsize", true);
														startupMapList.add(startupMap);
													}
												}
											}
										}
									}
								}

								// startupstage
								if (userProfileModel.getStartupstages() != null) {
									String[] stringArray = {};
									if (userProfileModel.getStartupstages().contains("#")) {
										stringArray = userProfileModel.getStartupstages().split("#");
									} else {
										stringArray = new String[] { userProfileModel.getStartupstages() };
									}
									for (String startupstage : stringArray) {
										if (StartupDetailsModel.getStartupstage() != null) {
											if (!StartupDetailsModel.getStartupstage().isEmpty()) {
												if (StartupDetailsModel.getStartupstage().toLowerCase()
														.contains(startupstage.toLowerCase())) {

													boolean addedInExisting = false;
													for (HashMap startup : startupMapList) {
														if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
															if (startup.get("startupstage") != null) {
																addedInExisting = true;
																break;
															} else {
																startup.put("startupstage", true);
																addedInExisting = true;
																break;
															}
														}
													}
													if (!addedInExisting) {
														startupMap = new HashMap();
														startupMap.put("id", StartupDetailsModel.getUserid());
														startupMap.put("startupstage", true);
														startupMapList.add(startupMap);
													}
												}
											}
										}
									}
								}

								if (userProfileModel.getRevenuestage() != null) {
									String[] stringArray = {};
									if (userProfileModel.getRevenuestage().contains("#")) {
										stringArray = userProfileModel.getRevenuestage().split("#");
									} else {
										stringArray = new String[] { userProfileModel.getRevenuestage() };
									}
									for (String revenueStage : stringArray) {
										if (StartupDetailsModel.getRevenustage() != null) {
											if (!StartupDetailsModel.getRevenustage().isEmpty()) {
												if (StartupDetailsModel.getRevenustage().toLowerCase()
														.contains(revenueStage.toLowerCase())) {

													boolean addedInExisting = false;
													for (HashMap startup : startupMapList) {
														if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
															if (startup.get("revenueStage") != null) {
																addedInExisting = true;
																break;
															} else {
																startup.put("revenueStage", true);
																addedInExisting = true;
																break;
															}
														}
													}
													if (!addedInExisting) {
														startupMap = new HashMap();
														startupMap.put("id", StartupDetailsModel.getUserid());
														startupMap.put("revenueStage", true);
														startupMapList.add(startupMap);
													}
												}
											}
										}
									}
								}

								// instrumenttype
								if (userProfileModel.getInvestmentinstrumenttype() != null) {
									String[] stringArray = {};
									if (userProfileModel.getInvestmentinstrumenttype().contains("#")) {
										stringArray = userProfileModel.getInvestmentinstrumenttype().split("#");
									} else {
										stringArray = new String[] { userProfileModel.getInvestmentinstrumenttype() };
									}
									for (String instrumenttype : stringArray) {
										if (StartupDetailsModel.getInvestmentinstrumenttype() != null) {
											if (!StartupDetailsModel.getInvestmentinstrumenttype().isEmpty()) {
												if (StartupDetailsModel.getInvestmentinstrumenttype().toLowerCase()
														.contains(instrumenttype.toLowerCase())) {
													boolean addedInExisting = false;
													for (HashMap startup : startupMapList) {
														if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
															if (startup.get("instrumenttype") != null) {
																addedInExisting = true;
																break;
															} else {
																startup.put("instrumenttype", true);
																addedInExisting = true;
																break;
															}
														}
													}
													if (!addedInExisting) {
														startupMap = new HashMap();
														startupMap.put("id", StartupDetailsModel.getUserid());
														startupMap.put("instrumenttype", true);
														startupMapList.add(startupMap);
													}
												}
											}
										}
									}
								}

								// district
								if (userProfileModel.getGeopreferences() != null) {
									if (!userProfileModel.getGeopreferences().isEmpty()) {
										String[] stringArray = {};
										if (userProfileModel.getGeopreferences().contains("#")) {
											stringArray = userProfileModel.getGeopreferences().split("#");
										} else {
											stringArray = new String[] { userProfileModel.getGeopreferences() };
										}
										for (String geopref : stringArray) {
											String cityType = "";
											List<String> tier1Cities = generalConfigUtil.tier1Cities();
											for (String city : tier1Cities) {
												if (city.equalsIgnoreCase(StartupDetailsModel.getCity())) {
													cityType = "Tier I";
													break;
												}
											}

											if (cityType.isEmpty()) {
												List<String> tier2Cities = generalConfigUtil.tier2Cities();
												for (String city : tier2Cities) {
													if (city.equalsIgnoreCase(StartupDetailsModel.getCity())) {
														cityType = "Tier II";
														break;
													}
												}
											}

											if (cityType.isEmpty()) {
												List<String> tier3Cities = generalConfigUtil.tier3Cities();
												for (String city : tier3Cities) {
													if (city.equalsIgnoreCase(StartupDetailsModel.getCity())) {
														cityType = "Tier III";
														break;
													}
												}
											}
											if (cityType.toLowerCase().contains(geopref.toLowerCase())) {

												boolean addedInExisting = false;
												for (HashMap startup : startupMapList) {
													if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
														if (startup.get("city") != null) {
															addedInExisting = true;
															break;
														} else {
															startup.put("city", true);
															addedInExisting = true;
															break;
														}
													}
												}
												if (!addedInExisting) {
													startupMap = new HashMap();
													startupMap.put("id", StartupDetailsModel.getUserid());
													startupMap.put("city", true);
													startupMapList.add(startupMap);
												}
											}
										}
									} else {
										startupMap = new HashMap();
										startupMap.put("id", StartupDetailsModel.getUserid());
										startupMap.put("city", true);
										startupMapList.add(startupMap);
									}
								} else {
									startupMap = new HashMap();
									startupMap.put("id", StartupDetailsModel.getUserid());
									startupMap.put("city", true);
									startupMapList.add(startupMap);
								}

								// businessmodel
								if (userProfileModel.getBusinessmodels() != null) {
									String[] stringArray = {};
									if (userProfileModel.getBusinessmodels().contains("#")) {
										stringArray = userProfileModel.getBusinessmodels().split("#");
									} else {
										stringArray = new String[] { userProfileModel.getBusinessmodels() };
									}
									for (String businessmodel : stringArray) {
										if (StartupDetailsModel.getBusinessmodel() != null) {
											if (!StartupDetailsModel.getBusinessmodel().isEmpty()) {
												if (StartupDetailsModel.getBusinessmodel().toLowerCase()
														.contains(businessmodel.toLowerCase())) {
													boolean addedInExisting = false;
													for (HashMap startup : startupMapList) {
														if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
															if (startup.get("businessmodel") != null) {
																addedInExisting = true;
																break;
															} else {
																startup.put("businessmodel", true);
																addedInExisting = true;
																break;
															}
														}
													}
													if (!addedInExisting) {
														startupMap = new HashMap();
														startupMap.put("id", StartupDetailsModel.getUserid());
														startupMap.put("businessmodel", true);
														startupMapList.add(startupMap);
													}
												}
											}
										}
									}
								}

								// investortype
								if (userProfileModel.getOrganizationtype() != null) {
									if (StartupDetailsModel.getPrefinvestortype() != null) {
										if (!StartupDetailsModel.getPrefinvestortype().isEmpty()) {
											if (StartupDetailsModel.getPrefinvestortype().toLowerCase()
													.contains(userProfileModel.getOrganizationtype().toLowerCase())) {

												boolean addedInExisting = false;
												for (HashMap startup : startupMapList) {
													if (startup.get("id").equals(StartupDetailsModel.getUserid())) {
														if (startup.get("investortype") != null) {
															addedInExisting = true;
															break;
														} else {
															startup.put("investortype", true);
															addedInExisting = true;
															break;
														}
													}
												}
												if (!addedInExisting) {
													startupMap = new HashMap();
													startupMap.put("id", StartupDetailsModel.getUserid());
													startupMap.put("investortype", true);
													startupMapList.add(startupMap);
												}
											}
										}
									}
								}
							}
						}
						if (startupMapList.size() > 0) {
							for (HashMap startup : startupMapList) {
								if ((startup.get("fundingstatus") != null && startup.get("fundingstatus").equals(true)
										&& (startup.get("sector") != null && startup.get("sector").equals(true))
										&& (startup.get("investticketsize") != null
												&& startup.get("investticketsize").equals(true))
										&& (startup.get("startupstage") != null
												&& startup.get("startupstage").equals(true))
										&& startup.get("revenueStage") != null
										&& startup.get("revenueStage").equals(true))
										&& (startup.get("instrumenttype") != null
												&& startup.get("instrumenttype").equals(true))
										&& (startup.get("businessmodel") != null
												&& startup.get("businessmodel").equals(true))
										&& (startup.get("city") != null && startup.get("city").equals(true))
										&& (startup.get("investortype") != null
												&& startup.get("investortype").equals(true))) {

									StartupPartnerModel startupPartnerModel = startupPartnerRepository
											.findByPartnerorinvestoridAndStartupidAndActive(
													userProfileModel.getUserid(),
													Long.valueOf(startup.get("id").toString()), true);
									if (startupPartnerModel == null) {
										startupPartnerModel = StartupPartnerModel.builder()
												.partnerorinvestorid(userProfileModel.getUserid()).fund("tanfund")
												.startupid(Long.valueOf(startup.get("id").toString())).selected(0)
												.startupname(userRepository
														.getName(Long.valueOf(startup.get("id").toString()), true))
												.partnername(userRepository.getName(userProfileModel.getUserid(), true))
												.fundingprogramversionconfigid(
														userProfileModel.getFundingprogramversionconfigid())
												.active(true).createdby("Auto").createdtimestamp(ZonedDateTime.now())
												.build();
										startupPartnerRepository.save(startupPartnerModel);

										logger.info("Partners Associated for startup, startup partner table id - "
												+ startupPartnerModel.getId());
									} else {
										if (!startupPartnerModel.getFund().contains("tanfund")) {
											String fund = startupPartnerModel.getFund() + ",tanfund";
											startupPartnerModel.setFund(fund);
											startupPartnerRepository.save(startupPartnerModel);
										}
									}
								}
							}
						}
					}
				}
			}
			responseDTO.setResponseStatus("Success");
			return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			ErrorLogModel errorLogModel = ErrorLogModel.builder().addressed(false).code("1001")
					.message("Startups not assigned to Partner with partners").occurredtime(ZonedDateTime.now())
					.build();
			errorLogRepository.save(errorLogModel);

			emailUtil.sendErrorMailToAdmin("", errorLogModel.getCode(), errorLogModel.getMessage());
			responseDTO.setResponseStatus("Failed");
			return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.EXPECTATION_FAILED);
		}
	}

	@Async
	public void assignStartupToTanseedPartner(UserProfileModel userProfileModel, String username) {
		final String methodName = "assignStartupToTanseedPartner";
		try {
			// Associate Startup to respective TANSEED partners
			List<Long> startupsList = startupApplicationRepository.getStartupIdsByAcceptTanseedTermsAndActive(true,
					true);

			if (startupsList != null && startupsList.size() > 0) {

				for (long startupId : startupsList) {
					StartupPartnerModel startupPartnerModel = startupPartnerRepository
							.findByPartnerorinvestoridAndStartupidAndActive(userProfileModel.getUserid(), startupId,
									true);
					if (startupPartnerModel == null) {

						startupPartnerModel = StartupPartnerModel.builder()
								.partnerorinvestorid(userProfileModel.getUserid()).startupid(startupId).selected(0)
								.startupname(userRepository.getName(startupId, true)).fund("tanseed")
								.partnername(userRepository.getName(userProfileModel.getUserid(), true))
								.fundingprogramversionconfigid(userProfileModel.getFundingprogramversionconfigid())
								.active(true).createdby(username).createdtimestamp(ZonedDateTime.now()).build();
						startupPartnerRepository.save(startupPartnerModel);

						logger.info("TANSEED Partners Associated for startup - " + username);
					} else {
						if (!startupPartnerModel.getFund().contains("tanseed")) {
							String fund = startupPartnerModel.getFund() + ",tanseed";
							startupPartnerModel.setFund(fund);
							startupPartnerRepository.save(startupPartnerModel);
						}
					}
				}
			}
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			ErrorLogModel errorLogModel = ErrorLogModel
					.builder().addressed(false).code("1001").message("Startups not assigned to TANSEED Partner :: "
							+ username + " :: with Partner Id :: " + userProfileModel.getUserid())
					.occurredtime(ZonedDateTime.now()).build();
			errorLogRepository.save(errorLogModel);

			emailUtil.sendErrorMailToAdmin("", errorLogModel.getCode(), errorLogModel.getMessage());

		}
	}

	@Async
	public void assignTanseedPartnerToStartup(UserModel userModel) {
		final String methodName = "assignTanseedPartnerToStartup";
		String username = userModel.getName();
		try {

			List<UserProfileModel> userProfileModelList = userProfileRepository
					.findByOrganizationtypeContainsIgnoreCase(generalConfigUtil.tanseedInvestorKey());

			if (userProfileModelList != null && userProfileModelList.size() > 0) {
				for (UserProfileModel userProfileModel : userProfileModelList) {

					// check entry already exists
					StartupPartnerModel startupPartnerModel = startupPartnerRepository
							.findByPartnerorinvestoridAndStartupidAndActive(userProfileModel.getUserid(),
									userModel.getId(), true);
					if (startupPartnerModel == null) {
						startupPartnerModel = StartupPartnerModel.builder()
								.partnerorinvestorid(userProfileModel.getUserid()).startupid(userModel.getId())
								.selected(0).fund("tanseed")
								.fundingprogramversionconfigid(userProfileModel.getFundingprogramversionconfigid())
								.active(true).createdby(username).startupname(userModel.getName())
								.partnername(userRepository.getName(userProfileModel.getUserid(), true))
								.fund("tanfund,tanseed").createdtimestamp(ZonedDateTime.now()).build();
						startupPartnerRepository.save(startupPartnerModel);
						logger.info("Tanseed Partners Associated for startup - " + userModel.getName());
					} else {
						if (!startupPartnerModel.getFund().contains("tanseed")) {
							String fund = startupPartnerModel.getFund() + ",tanseed";
							startupPartnerModel.setFund(fund);
							startupPartnerRepository.save(startupPartnerModel);
						}
					}
				}
			}
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			ErrorLogModel errorLogModel = ErrorLogModel
					.builder().addressed(false).code("1000").message("TANSEED Partners not assigned to startup :: "
							+ userModel.getName() + " :: with Id :: " + userModel.getId())
					.occurredtime(ZonedDateTime.now()).build();
			errorLogRepository.save(errorLogModel);

			emailUtil.sendErrorMailToAdmin("", errorLogModel.getCode(), errorLogModel.getMessage());
		}
	}

	@Async
	public void assignScstHubToStartup(StartupApplicationModel startupApplicationModel) {

		final String methodName = "assignScstHubToStartup";
		UserModel userModel = userRepository.findById(startupApplicationModel.getUserid());
		String username = userModel.getName();
		try {
			PartnerHubMappingModel partnerHubMappingModel = partnerHubMappingRespository
					.findByDistrictAndActive(startupApplicationModel.getCity(), true);

			if (partnerHubMappingModel == null) {
				partnerHubMappingModel = partnerHubMappingRespository.findByDistrictAndActive("Chennai", true);
			}

			// check entry already exists
			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByPartnerorinvestoridAndStartupidAndActive(partnerHubMappingModel.getUserid(),
							userModel.getId(), true);
			if (startupPartnerModel == null) {

				StartupPartnerModel startupPartnerModelDifferentHub = startupPartnerRepository
						.getByActiveAndStartupidAndFundContains(true, userModel.getId(), "scst");

				// Startup updates the application and updates the district
				if (startupPartnerModelDifferentHub != null) {
					startupPartnerModelDifferentHub.setActive(false);
					startupPartnerRepository.save(startupPartnerModelDifferentHub);
				}

				startupPartnerModel = StartupPartnerModel.builder()
						.partnerorinvestorid(partnerHubMappingModel.getUserid()).startupid(userModel.getId())
						.selected(0).fundingprogramversionconfigid(12).active(true).createdby(username)
						.startupname(userModel.getName()).fund("scst").round(1)
						.partnername(userRepository.getName(partnerHubMappingModel.getUserid(), true))
						.entitytype(startupApplicationModel.getEntitytype()).createdtimestamp(ZonedDateTime.now())
						.district(startupApplicationModel.getCity()).build();
				startupPartnerModel = startupPartnerRepository.save(startupPartnerModel);
				logger.info("SCST Partners Associated for startup - " + userModel.getName());

				Long firstPanelRoundId = panelRoundsRepository.getFirstPanelRound(true,
						partnerHubMappingModel.getUserid());

				if (firstPanelRoundId != null) {

					StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
							.findByStartupidAndPanelroundsidAndActive(userModel.getId(), firstPanelRoundId, true);
					if (startupPanelRoundModel == null) {
						startupPanelRoundModel = StartupPanelRoundModel.builder().active(true).avgscore(0)
								.completed(false).createdby(startupPartnerModel.getPartnername())
								.createdtimestamp(ZonedDateTime.now()).panelroundsid(firstPanelRoundId)
								.startupid(userModel.getId()).build();
						startupPanelRoundRepository.save(startupPanelRoundModel);
					}

					List<PanelRoundQuestionsModel> panelRoundQuestionsModelList = panelRoundQuestionsRepository
							.findByPanelroundsidAndActive(firstPanelRoundId, true);

					if (panelRoundQuestionsModelList != null && panelRoundQuestionsModelList.size() > 0) {
						for (PanelRoundQuestionsModel panelRoundQuestionsModel : panelRoundQuestionsModelList) {

							StartupPanelRoundQuestionsModel startupPanelRoundQuestionsModel = startupPanelRoundQuestionsRepository
									.findByStartupidAndPanelroundquestionsidAndActive(userModel.getId(),
											panelRoundQuestionsModel.getId(), true);
							if (startupPanelRoundQuestionsModel == null) {
								startupPanelRoundQuestionsModel = StartupPanelRoundQuestionsModel.builder().active(true)
										.createdby(startupPartnerModel.getPartnername())
										.createdtimestamp(ZonedDateTime.now()).startupid(userModel.getId())
										.panelroundquestionsid(panelRoundQuestionsModel.getId()).build();
								startupPanelRoundQuestionsRepository.save(startupPanelRoundQuestionsModel);
							}
						}
					}
				}

				HashMap<String, String> hashmap = new HashMap<>();
				hashmap.put("startupname", userModel.getName());
				hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
				hashmap.put("date", "" + LocalDate.now());
				hashmap.put("phone", userModel.getPhone());
				UserModel hub = userRepository.findByIdAndActive(partnerHubMappingModel.getUserid(), true);

				LinkedHashMap<String, byte[]> pdfHash = applicationPDF.startupDetailsPdf(startupApplicationModel,
						userModel);

				if (hub != null) {
					hashmap.put("receiver", hub.getName());
					hashmap.put("district", hub.getUsername());

//					hub
					emailUtilV2.sendStartupAppPDFMail(hub.getEmail(), hashmap, pdfHash, "APPLICATION_SUBMITTED_HUB",
							"scst");
				}

				// Startup
				emailUtilV2.sendEmail(userModel.getEmail(), hashmap, "APPLICATION_SUBMITTED", "scst");
				// scst
				List<String> scstAdminEmails = userRepository.getEmailListByRole(true, 9);
				if (scstAdminEmails != null && scstAdminEmails.size() > 0) {
					emailUtilV2.sendEmailAsList(scstAdminEmails, hashmap, "APPLICATION_SUBMITTED_SCST_ADMIN", "scst");
				}

//				UserModel chennaiHub = userRepository.findByUsernameAndActive("chennai", true);
//				if (chennaiHub != null) {
//					// Assign Main Hub as Chennai
//					emailUtilV2.sendStartupAppPDFMail(chennaiHub.getEmail(), hashmap, pdfHash,
//							"APPLICATION_SUBMITTED_MAIN_HUB", "scst");
//				}

				List<String> HubAdminEmails = userRepository.getEmailListByRole(true, 8);
				if (HubAdminEmails != null && HubAdminEmails.size() > 0) {
					// Assign hub admin
					emailUtilV2.sendEmailAsList(HubAdminEmails, hashmap, "APPLICATION_SUBMITTED_HUB_ADMIN", "scst");
				}
			} else {
				if (!startupPartnerModel.getFund().contains("scst")) {
					String fund = startupPartnerModel.getFund() + ",scst";
					startupPartnerModel.setFund(fund);
					startupPartnerModel = startupPartnerRepository.save(startupPartnerModel);
				}
				List<PanelRoundsModel> panelRoundsModelList = panelRoundsRepository
						.findByPartneridAndActiveOrderById(partnerHubMappingModel.getUserid(), true);

				if (panelRoundsModelList != null && panelRoundsModelList.size() > 0) {
					for (PanelRoundsModel panelRoundsModel : panelRoundsModelList) {

						StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
								.findByStartupidAndPanelroundsidAndActive(userModel.getId(), panelRoundsModel.getId(),
										true);
						if (startupPanelRoundModel != null) {
							startupPanelRoundModel.setStatus(0);
							startupPanelRoundRepository.save(startupPanelRoundModel);
						}
					}
				}
			}

			StartupStatusHistoryModel startupStatusHistory = StartupStatusHistoryModel.builder().fromStatus(0)
					.toStatus(0).startupId(startupPartnerModel.getStartupid()).active(true)
					.createdby(userModel.getUsername()).createdtime(ZonedDateTime.now()).build();

			startupStatusHistoryRepository.save(startupStatusHistory);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			ErrorLogModel errorLogModel = ErrorLogModel
					.builder().addressed(false).code("1000").message("SCST Partners not assigned to startup :: "
							+ userModel.getName() + " :: with Id :: " + userModel.getId())
					.occurredtime(ZonedDateTime.now()).build();
			errorLogRepository.save(errorLogModel);

			emailUtil.sendErrorMailToAdmin("", errorLogModel.getCode(), errorLogModel.getMessage());
		}
	}

	public String manualAssociate(List<Long> ids) {

		for (long id : ids) {
			StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(id,
					true);
			if (startupApplicationModel != null) {
				UserModel userModel = userRepository.findById(startupApplicationModel.getUserid());
				String username = userModel.getName();

				PartnerHubMappingModel partnerHubMappingModel = partnerHubMappingRespository
						.findByDistrictAndActive(startupApplicationModel.getCity(), true);

				if (partnerHubMappingModel == null) {
					partnerHubMappingModel = partnerHubMappingRespository.findByDistrictAndActive("Chennai", true);
				}

				// check entry already exists
				StartupPartnerModel startupPartnerModel = startupPartnerRepository
						.findByPartnerorinvestoridAndStartupidAndActive(partnerHubMappingModel.getUserid(),
								userModel.getId(), true);
				if (startupPartnerModel == null) {

					StartupPartnerModel startupPartnerModelDifferentHub = startupPartnerRepository
							.getByActiveAndStartupidAndFundContains(true, userModel.getId(), "scst");

					// Startup updates the application and updates the district
					if (startupPartnerModelDifferentHub != null) {
						startupPartnerModelDifferentHub.setActive(false);
						startupPartnerRepository.save(startupPartnerModel);
					}

					startupPartnerModel = StartupPartnerModel.builder()
							.partnerorinvestorid(partnerHubMappingModel.getUserid()).startupid(userModel.getId())
							.selected(0).fundingprogramversionconfigid(12).active(true).createdby(username)
							.startupname(userModel.getName()).fund("scst").round(1)
							.entitytype(startupApplicationModel.getEntitytype())
							.partnername(userRepository.getName(partnerHubMappingModel.getUserid(), true))
							.createdtimestamp(ZonedDateTime.now()).district(startupApplicationModel.getCity()).build();
					startupPartnerModel = startupPartnerRepository.save(startupPartnerModel);
					logger.info("SCST Partners Associated for startup - " + userModel.getName());

					Long firstPanelRoundId = panelRoundsRepository.getFirstPanelRound(true,
							partnerHubMappingModel.getUserid());

					if (firstPanelRoundId != null) {

						StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
								.findByStartupidAndPanelroundsidAndActive(userModel.getId(), firstPanelRoundId, true);
						if (startupPanelRoundModel == null) {
							startupPanelRoundModel = StartupPanelRoundModel.builder().active(true).avgscore(0)
									.completed(false).createdby(startupPartnerModel.getPartnername())
									.createdtimestamp(ZonedDateTime.now()).panelroundsid(firstPanelRoundId)
									.startupid(userModel.getId()).build();
							startupPanelRoundRepository.save(startupPanelRoundModel);
						}

						List<PanelRoundQuestionsModel> panelRoundQuestionsModelList = panelRoundQuestionsRepository
								.findByPanelroundsidAndActive(firstPanelRoundId, true);

						if (panelRoundQuestionsModelList != null && panelRoundQuestionsModelList.size() > 0) {
							for (PanelRoundQuestionsModel panelRoundQuestionsModel : panelRoundQuestionsModelList) {

								StartupPanelRoundQuestionsModel startupPanelRoundQuestionsModel = startupPanelRoundQuestionsRepository
										.findByStartupidAndPanelroundquestionsidAndActive(userModel.getId(),
												panelRoundQuestionsModel.getId(), true);
								if (startupPanelRoundQuestionsModel == null) {
									startupPanelRoundQuestionsModel = StartupPanelRoundQuestionsModel.builder()
											.active(true).createdby(startupPartnerModel.getPartnername())
											.createdtimestamp(ZonedDateTime.now()).startupid(userModel.getId())
											.panelroundquestionsid(panelRoundQuestionsModel.getId()).build();
									startupPanelRoundQuestionsRepository.save(startupPanelRoundQuestionsModel);
								}
							}
						}
					}
				}
			}
		}
		return "success";
	}

	@Async
	public void assignScstHubToStartupManual(StartupApplicationModel startupApplicationModel) {
		final String methodName = "assignScstHubToStartup";
		UserModel userModel = userRepository.findById(startupApplicationModel.getUserid());
		String username = userModel.getName();
		boolean districtMatched = true;
		try {

			PartnerHubMappingModel partnerHubMappingModel = partnerHubMappingRespository
					.findByDistrictIgnoreCaseAndActive(startupApplicationModel.getCity(), true);

			if (partnerHubMappingModel == null) {
				districtMatched = false;
				partnerHubMappingModel = partnerHubMappingRespository.findByDistrictAndActive("Chennai", true);
			}

			// check entry already exists
			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByPartnerorinvestoridAndStartupidAndActive(partnerHubMappingModel.getUserid(),
							userModel.getId(), true);
			if (startupPartnerModel == null) {

				StartupPartnerModel startupPartnerModelDifferentHub = startupPartnerRepository
						.getByActiveAndStartupidAndFundContains(true, userModel.getId(), "scst");

				// Startup updates the application and updates the district
				if (startupPartnerModelDifferentHub != null) {
					startupPartnerModelDifferentHub.setActive(false);
					startupPartnerRepository.save(startupPartnerModelDifferentHub);
				}

				startupPartnerModel = StartupPartnerModel.builder()
						.partnerorinvestorid(partnerHubMappingModel.getUserid()).startupid(userModel.getId())
						.selected(0).fundingprogramversionconfigid(12).active(true).createdby(username).imported(true)
						.startupname(userModel.getName()).fund("scst").round(1)
						.partnername(userRepository.getName(partnerHubMappingModel.getUserid(), true))
						.createdtimestamp(startupApplicationModel.getCreatedtimestamp())
						.entitytype(startupApplicationModel.getEntitytype()).build();

				if (!districtMatched) {
					startupPartnerModel.setDistrict(startupApplicationModel.getCity());
				} else {
					startupPartnerModel.setDistrict(partnerHubMappingModel.getDistrict());
					if (!startupApplicationModel.getCity().equals(startupPartnerModel.getDistrict())) {
						startupApplicationModel.setCity(startupPartnerModel.getDistrict());
						// Ignoring modifedby and modifiedtime as it is already updated in parent method
						startupApplicationRepository.save(startupApplicationModel);
					}
				}
				startupPartnerModel = startupPartnerRepository.save(startupPartnerModel);
				logger.info("SCST Partners Associated for startup - " + userModel.getName());

				Long firstPanelRoundId = panelRoundsRepository.getFirstPanelRound(true,
						partnerHubMappingModel.getUserid());

				if (firstPanelRoundId != null) {

					StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
							.findByStartupidAndPanelroundsidAndActive(userModel.getId(), firstPanelRoundId, true);
					if (startupPanelRoundModel == null) {
						startupPanelRoundModel = StartupPanelRoundModel.builder().active(true).avgscore(0)
								.completed(false).createdby(startupPartnerModel.getPartnername())
								.createdtimestamp(ZonedDateTime.now()).panelroundsid(firstPanelRoundId)
								.startupid(userModel.getId()).build();
						startupPanelRoundRepository.save(startupPanelRoundModel);
					}

					List<PanelRoundQuestionsModel> panelRoundQuestionsModelList = panelRoundQuestionsRepository
							.findByPanelroundsidAndActive(firstPanelRoundId, true);

					if (panelRoundQuestionsModelList != null && panelRoundQuestionsModelList.size() > 0) {
						for (PanelRoundQuestionsModel panelRoundQuestionsModel : panelRoundQuestionsModelList) {

							StartupPanelRoundQuestionsModel startupPanelRoundQuestionsModel = startupPanelRoundQuestionsRepository
									.findByStartupidAndPanelroundquestionsidAndActive(userModel.getId(),
											panelRoundQuestionsModel.getId(), true);
							if (startupPanelRoundQuestionsModel == null) {
								startupPanelRoundQuestionsModel = StartupPanelRoundQuestionsModel.builder().active(true)
										.createdby(startupPartnerModel.getPartnername())
										.createdtimestamp(ZonedDateTime.now()).startupid(userModel.getId())
										.panelroundquestionsid(panelRoundQuestionsModel.getId()).build();
								startupPanelRoundQuestionsRepository.save(startupPanelRoundQuestionsModel);
							}
						}
					}
				}
			} else {
				if (!startupPartnerModel.getFund().contains("scst")) {
					String fund = startupPartnerModel.getFund() + ",scst";
					startupPartnerModel.setFund(fund);
				}
				startupPartnerModel.setStartupname(userModel.getName());
				startupPartnerModel.setEntitytype(startupApplicationModel.getEntitytype());
				startupPartnerModel.setCreatedby(startupApplicationModel.getCreatedby());
				startupPartnerModel.setCreatedtimestamp(startupApplicationModel.getCreatedtimestamp());
				startupPartnerModel.setModifiedby(startupApplicationModel.getCreatedby());
				startupPartnerModel.setModifiedtimestamp(ZonedDateTime.now());

				if (!districtMatched) {
					startupPartnerModel.setDistrict(startupApplicationModel.getCity());
				} else {
					startupPartnerModel.setDistrict(partnerHubMappingModel.getDistrict());
					if (!startupApplicationModel.getCity().equals(startupPartnerModel.getDistrict())) {
						startupApplicationModel.setCity(startupPartnerModel.getDistrict());
						// Ignoring modifedby and modifiedtime as it is already updated in parent method
						startupApplicationRepository.save(startupApplicationModel);
					}
				}
				startupPartnerRepository.save(startupPartnerModel);
				List<PanelRoundsModel> panelRoundsModelList = panelRoundsRepository
						.findByPartneridAndActiveOrderById(partnerHubMappingModel.getUserid(), true);

				if (panelRoundsModelList != null && panelRoundsModelList.size() > 0) {
					for (PanelRoundsModel panelRoundsModel : panelRoundsModelList) {

						StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
								.findByStartupidAndPanelroundsidAndActive(userModel.getId(), panelRoundsModel.getId(),
										true);
						if (startupPanelRoundModel != null) {
							startupPanelRoundModel.setStatus(0);
							startupPanelRoundRepository.save(startupPanelRoundModel);
						}
					}
				}
			}

		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			ErrorLogModel errorLogModel = ErrorLogModel
					.builder().addressed(false).code("1000").message("SCST Partners not assigned to startup :: "
							+ userModel.getName() + " :: with Id :: " + userModel.getId())
					.occurredtime(ZonedDateTime.now()).build();
			errorLogRepository.save(errorLogModel);

			emailUtil.sendErrorMailToAdmin("", errorLogModel.getCode(), errorLogModel.getMessage());
		}
	}

	public void promoteScstStartupFromEvaluationRound(Long startupid, String userName) {

		StartupPartnerModel startupPartnerModel = startupPartnerRepository
				.findByStartupidAndRoundAndFundContainsAndActive(startupid, 2, "scst", true);
		if (startupPartnerModel != null) {

			StartupStatusHistoryModel startupStatusHistory = StartupStatusHistoryModel.builder().fromStatus(1)
					.startupId(startupid).active(true).createdby(userName).createdtime(ZonedDateTime.now()).build();

			Long secondPanelroundid = panelRoundsRepository.getNextPanelRound(true,
					startupPartnerModel.getPartnerorinvestorid(), 1);
			int bdd = 0;
			int mentorship = 0;
			int totalJuriesGivenScore = 0;
			int totalJuries = 0;
			if (secondPanelroundid != null) {
				List<PanelRoundJuryModel> panelRoundJuryModelList = panelRoundJuryRepository
						.findByPanelroundsidAndActiveOrderById(secondPanelroundid, true);
				totalJuries = panelRoundJuryModelList.size();
				if (panelRoundJuryModelList != null && panelRoundJuryModelList.size() > 0) {
					for (PanelRoundJuryModel panelRoundJuryModel : panelRoundJuryModelList) {
						StartupPanelRoundJuryModel startupPanelRoundJuryModel2 = startupPanelRoundJuryRepository
								.findByPanelroundjuryidAndStartupidAndActive(panelRoundJuryModel.getId(), startupid,
										true);
						if (startupPanelRoundJuryModel2 != null) {
							if (startupPanelRoundJuryModel2.getStatus() == 1) {
								bdd = bdd + 1;
								totalJuriesGivenScore = totalJuriesGivenScore + 1;
							} else if (startupPanelRoundJuryModel2.getStatus() == 2) {
								mentorship = mentorship + 1;
								totalJuriesGivenScore = totalJuriesGivenScore + 1;
							} else {
								// Do nothing
							}
						}
					}
				}
			}
			StartupPanelRoundModel startupPanelRoundsecond = startupPanelRoundRepository
					.findByStartupidAndPanelroundsidAndActive(startupid, secondPanelroundid, true);
			boolean promoteRound = false;
			boolean promoteToBDD = false;
			boolean promoteToMentorship = false;
			// Check all juries given score
			// Juries must be greater than 2
			if (totalJuries > 0 && totalJuries == totalJuriesGivenScore) {
				// move startup to next round
				promoteRound = true;
				if (bdd > mentorship) {
					promoteToBDD = true;
				} else if (mentorship > bdd) {
					promoteToMentorship = true;
				}
			}
			if (promoteRound) {
				if (promoteToBDD) {
					// Promote to BDD
					// startupPartnerModel.setSelected(3);
					startupPanelRoundsecond.setStatus(1);
					startupPanelRoundsecond.setCompleted(true);
				} else if (promoteToMentorship) {
					// Promote to Mentorship
					// startupPartnerModel.setSelected(4);
					startupPanelRoundsecond.setStatus(2);
					startupPanelRoundsecond.setCompleted(true);
				} else {
					startupPanelRoundsecond.setStatus(0);
					startupPanelRoundsecond.setCompleted(true);
				}
				startupPartnerModel.setSelected(28);
				startupPartnerModel.setModifiedby(userName);
				startupPartnerModel.setModifiedtimestamp(ZonedDateTime.now());
				startupPartnerModel = startupPartnerRepository.save(startupPartnerModel);
				startupPanelRoundsecond.setModifiedby(userName);
				startupPanelRoundsecond.setModifiedtimestamp(ZonedDateTime.now());
				startupPanelRoundRepository.save(startupPanelRoundsecond);

				startupStatusHistory.setToStatus(startupPartnerModel.getSelected());
				if (startupStatusHistory.getFromStatus() != startupStatusHistory.getToStatus()) {
					startupStatusHistoryRepository.save(startupStatusHistory);
				}
			}
		}
	}

	public void promoteScstStartupFromEvaluationRoundV2(Long startupid, String userName) {

		StartupPartnerModel startupPartnerModel = startupPartnerRepository
				.findByStartupidAndRoundAndFundContainsAndActive(startupid, 2, "scst", true);
		if (startupPartnerModel != null) {

			StartupStatusHistoryModel startupStatusHistory = StartupStatusHistoryModel.builder().fromStatus(1)
					.startupId(startupid).active(true).createdby(userName).createdtime(ZonedDateTime.now()).build();

			Long secondPanelroundid = panelRoundsRepository.getNextPanelRound(true,
					startupPartnerModel.getPartnerorinvestorid(), 1);
			int bdd = 0;
			int mentorship = 0;
			int totalJuriesGivenScore = 0;
			int totalJuries = 0;
			if (secondPanelroundid != null) {
				List<PanelRoundJuryModel> panelRoundJuryModelList = panelRoundJuryRepository
						.findByPanelroundsidAndActiveOrderById(secondPanelroundid, true);
				List<StartupPanelRoundJuryModel> startupPanelRoundJuryModelList = new ArrayList<>();
				if (panelRoundJuryModelList != null && panelRoundJuryModelList.size() > 0) {
					for (PanelRoundJuryModel panelRoundJuryModel : panelRoundJuryModelList) {
						StartupPanelRoundJuryModel startupPanelRoundJuryModel2 = startupPanelRoundJuryRepository
								.findByPanelroundjuryidAndStartupidAndAbsentAndActive(panelRoundJuryModel.getId(),
										startupid, false, true);
						if (startupPanelRoundJuryModel2 != null) {
							startupPanelRoundJuryModelList.add(startupPanelRoundJuryModel2);
							if (startupPanelRoundJuryModel2.getStatus() == 1) {
								bdd = bdd + 1;
								totalJuriesGivenScore = totalJuriesGivenScore + 1;
							} else if (startupPanelRoundJuryModel2.getStatus() == 2) {
								mentorship = mentorship + 1;
								totalJuriesGivenScore = totalJuriesGivenScore + 1;
							} else {
								// Do nothing
							}
						}
					}
				}
				totalJuries = startupPanelRoundJuryModelList.size();
			}
			StartupPanelRoundModel startupPanelRoundsecond = startupPanelRoundRepository
					.findByStartupidAndPanelroundsidAndActive(startupid, secondPanelroundid, true);
			boolean promoteRound = false;
			boolean promoteToBDD = false;
			boolean promoteToMentorship = false;
			// Check all juries given score
			// Juries must be greater than 2
			if (totalJuries > 1 && totalJuries == totalJuriesGivenScore) {
				// move startup to next round
				promoteRound = true;
				if (bdd > mentorship) {
					promoteToBDD = true;
				} else if (mentorship > bdd) {
					promoteToMentorship = true;
				}
			}
			if (promoteRound) {
				if (promoteToBDD) {
					// Promote to BDD
					// startupPartnerModel.setSelected(3);
					startupPanelRoundsecond.setStatus(1);
					startupPanelRoundsecond.setCompleted(true);
				} else if (promoteToMentorship) {
					// Promote to Mentorship
					// startupPartnerModel.setSelected(4);
					startupPanelRoundsecond.setStatus(2);
					startupPanelRoundsecond.setCompleted(true);
				} else {
					startupPanelRoundsecond.setStatus(0);
					startupPanelRoundsecond.setCompleted(true);
				}
				startupPartnerModel.setSelected(28);
				startupPartnerModel.setModifiedby(userName);
				startupPartnerModel.setModifiedtimestamp(ZonedDateTime.now());
				startupPartnerModel = startupPartnerRepository.save(startupPartnerModel);
				StartupApplicationModel startupApplicationModel = startupApplicationRepository
						.findByUseridAndActive(startupPartnerModel.getStartupid(), true);

				List<String> adminmaillist = userRepository.getEmailListByRole(true, 9);
				adminmaillist.addAll(userRepository.getEmailListByRole(true, 8));
				HashMap<String, String> hashmap = new HashMap<>();
				if (startupApplicationModel != null) {
					hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
				}
				hashmap.put("startupname", startupPartnerModel.getStartupname());
				emailUtilV2.sendEmailAsList(adminmaillist, hashmap, "EVALUATION_COMPLETED", "scst");
				startupPanelRoundsecond.setModifiedby(userName);
				startupPanelRoundsecond.setModifiedtimestamp(ZonedDateTime.now());
				startupPanelRoundRepository.save(startupPanelRoundsecond);

				startupStatusHistory.setToStatus(startupPartnerModel.getSelected());
				if (startupStatusHistory.getFromStatus() != startupStatusHistory.getToStatus()) {
					startupStatusHistoryRepository.save(startupStatusHistory);
				}
			}
		}
	}
}