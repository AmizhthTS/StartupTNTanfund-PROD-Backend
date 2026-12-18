package com.startuptn.tanfund.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ResourceUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.xhtmlrenderer.pdf.ITextRenderer;

import com.lowagie.text.DocumentException;
import com.startuptn.tanfund.dto.StartupDTO;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupFoundersModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.repository.StartupApplicationRepository;
import com.startuptn.tanfund.repository.StartupFoundersRepository;
import com.startuptn.tanfund.repository.UserRepository;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Component
public class PDFUtil {
	@Autowired
	private StartupApplicationRepository startupApplicationRepository;

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private EmailUtil emailUtil;

	@Autowired
	private StartupFoundersRepository startupFoundersRepository;

	@Autowired
	private UserRepository userRepository;

	public void startupDetailsPdf(long id, HttpServletResponse response) throws IOException {
		Context context = new Context();
		ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
		templateResolver.setSuffix(".html");
		templateResolver.setTemplateMode(TemplateMode.HTML);
		List<Map<String, String>> treeMapList = new ArrayList<>();
		List<Map<String, String>> mapList = new ArrayList<>();
		StartupApplicationModel startupModel = startupApplicationRepository.findByIdAndActive(id, true);
		String image = "";
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		NumberFormat numberFormat = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

		if (startupModel != null) {
			if (startupModel.getStartuplogoname() != null && !startupModel.getStartuplogoname().isEmpty()) {
				byte[] imageBytes = awsUtil.getByteArrayFromImageS3Bucket(startupModel.getStartuplogoname());
				image = Base64.getEncoder().encodeToString(imageBytes);
			}

			UserModel userModel = userRepository.findByIdAndActive(startupModel.getUserid(), true);
			Map<String, String> treeMap = new TreeMap<String, String>();

			treeMap.put("imageUrl", image);
			treeMap.put("name", userModel.getName() != null ? userModel.getName() : " - ");
			treeMap.put("email", userModel.getEmail() != null ? userModel.getEmail() : " - ");
			treeMap.put("phone", userModel.getPhone() != null ? userModel.getPhone() : " - ");
			treeMap.put("member", formatter.format(userModel.getCreatedtimestamp()));
			treeMap.put("LegalEntity", startupModel.getEntitytype() != null ? startupModel.getEntitytype() : " - ");
			treeMap.put("CIN",
					startupModel.getCertificatenumber() != null ? startupModel.getCertificatenumber() : " - ");

			if (startupModel.getDpiitregistered() != null && startupModel.getDpiitregistered() == true) {
				treeMap.put("DPIITRegistered", "Yes");
			} else {
				treeMap.put("DPIITRegistered", "No");
			}

			treeMap.put("Country", startupModel.getCountry() != null ? startupModel.getCountry() : " - ");
			treeMap.put("State", startupModel.getState() != null ? startupModel.getState() : " - ");
			treeMap.put("City", startupModel.getCity() != null ? startupModel.getCity() : " - ");
			treeMap.put("Pincode", "" + startupModel.getPincode() != null ? "" + startupModel.getPincode() : " - ");
			treeMap.put("Address", startupModel.getAddress() != null ? startupModel.getAddress() : " - ");
			treeMap.put("Brief",
					startupModel.getBriefstartupdescription() != null ? startupModel.getBriefstartupdescription()
							: " - ");

			if (startupModel.getFundprojection() != null && !startupModel.getFundprojection().isEmpty()) {
				String expectedFunding = numberFormat.format(startupModel.getExpectedfunding());
				treeMap.put("FundingProjection", expectedFunding);
			} else {
				treeMap.put("FundingProjection", " - ");
			}

			if (startupModel.getCertificatenumber() != null && !startupModel.getCertificatenumber().isEmpty()) {
				String annualRevenue = numberFormat.format(startupModel.getExpectedfunding());
				treeMap.put("RevenueGenerated", annualRevenue);
			} else {
				treeMap.put("RevenueGenerated", " - ");
			}

			if (startupModel.getExpectedfunding() != null && !startupModel.getExpectedfunding().isEmpty()) {

				String exceptedFunding = numberFormat.format(startupModel.getExpectedfunding());
				treeMap.put("FundingExpected", exceptedFunding);
			} else {
				treeMap.put("FundingExpected", " - ");
			}

			List<StartupFoundersModel> startupFoundersList = startupFoundersRepository
					.findByStartupapplicationidAndActive(startupModel.getId(), true);
			if (startupFoundersList != null && startupFoundersList.size() > 0) {
				int sNo = 0;
				for (StartupFoundersModel startupFounder : startupFoundersList) {
					Map<String, String> map = new TreeMap<String, String>();
					sNo++;
					map.put("sno", String.valueOf(sNo++));
					map.put("Name", startupFounder.getName() != null ? startupFounder.getName() : " - ");
					map.put("Email", startupFounder.getEmail() != null ? startupFounder.getEmail() : " - ");
					map.put("Phone", startupFounder.getPhone() != null ? startupFounder.getPhone() : " - ");
					map.put("Gender", startupFounder.getGender() != null ? startupFounder.getGender() : " - ");

					if (startupFounder.getCommunity() != null && !startupFounder.getCommunity().isEmpty()) {
						if (startupFounder.getCommunity().equals("Others")) {
							map.put("Community", startupFounder.getCasteothers());
						} else {
							map.put("Community", startupFounder.getCommunity());
						}
					} else {
						map.put("Community", " - ");
					}

					map.put("CommunityCertificateNo",
							startupFounder.getCommunitycertificateno() != null
									? startupFounder.getCommunitycertificateno()
									: " - ");
					map.put("PanNo", startupFounder.getPannumber() != null ? startupFounder.getPannumber() : " - ");
					map.put("PassportNo", startupFounder.getPassport() != null ? startupFounder.getPassport() : " - ");
					mapList.add(map);
				}
			}
			treeMap.put("Question",
					"Have you been or are you currently incubated at any Startup Incubation Center or part of an accelerator program?");
			if (startupModel.getIncubationcentername() != null && !startupModel.getIncubationcentername().isEmpty()) {
				treeMap.put("Answer", startupModel.getIncubationcentername());
			} else {
				treeMap.put("Answer", "No");
			}
			treeMapList.add(treeMap);

		}
		context.setVariable("Startups", treeMapList);
		context.setVariable("Founders", mapList);
		TemplateEngine templateEngine = new TemplateEngine();
		templateEngine.setTemplateResolver(templateResolver);
		String html = templateEngine.process("Startups", context);

		DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd-HH-mm");
		String currentDateTime = dateFormatter.format(new Date());

		String headerKey = "Content-Disposition";
		String headerValue = "attachment; filename = Startups_" + currentDateTime + ".pdf";
		response.setHeader(headerKey, headerValue);

		ServletOutputStream outputStream = response.getOutputStream();

		ITextRenderer renderer = new ITextRenderer();
		renderer.setDocumentFromString(html);
		renderer.layout();
		try {
			renderer.createPDF(outputStream);
		} catch (DocumentException ex) {
			ex.getMessage();
		} finally {
			outputStream.close();
		}
	}

	public void scstAndHubAdminReportPdf(List<StartupDTO> startupDTOList, String role, HttpServletResponse response)
			throws IOException {

		Context context = new Context();
		ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();

		templateResolver.setSuffix(".html");
		templateResolver.setTemplateMode(TemplateMode.HTML);

		List<Map<String, String>> pageOneList = new ArrayList<>();
		List<Map<String, String>> pageTwoList = new ArrayList<>();
		List<Map<String, String>> pageThreeList = new ArrayList<>();
		List<Map<String, String>> pageFourList = new ArrayList<>();
		List<Map<String, String>> pageFiveList = new ArrayList<>();

		List<StartupDTO> firstPageList = new ArrayList<>();
		List<StartupDTO> secondPageList = new ArrayList<>();
		List<StartupDTO> thirdPageList = new ArrayList<>();
		List<StartupDTO> fourthPageList = new ArrayList<>();
		List<StartupDTO> lastPageList = new ArrayList<>();

		int sno = 0;
		int checkSize = startupDTOList.size();

		boolean pageOne = false;
		boolean pageTwo = false;
		boolean pageThree = false;
		boolean pageFour = false;
		boolean pageFive = false;

		if (checkSize > 0) {
			pageOne = true;
			firstPageList = new ArrayList<>(startupDTOList.subList(0, checkSize < 20 ? checkSize : 19));
			if (checkSize > 19) {
				pageTwo = true;
				secondPageList = new ArrayList<>(startupDTOList.subList(19, checkSize <= 40 ? checkSize : 40));
				if (checkSize > 40) {
					pageThree = true;
					thirdPageList = new ArrayList<>(startupDTOList.subList(40, checkSize <= 60 ? checkSize : 60));
					if (checkSize > 60) {
						pageFour = true;
						fourthPageList = new ArrayList<>(startupDTOList.subList(60, checkSize <= 80 ? checkSize : 80));
						if (checkSize > 80) {
							pageFive = true;
							lastPageList = new ArrayList<>(
									startupDTOList.subList(80, checkSize <= 80 ? checkSize : 100));
						}
					}
				}
			}
		}

		String roleName = "";
		if (role.equalsIgnoreCase("SCSTADMIN")) {
			roleName = "SCST Admin";
		} else if (role.equalsIgnoreCase("SCSTHUBAVP")) {
			roleName = "Hub Admin";
		}

		context.setVariable("Role", "" + roleName);
		context.setVariable("One", "" + pageOne);
		context.setVariable("Two", "" + pageTwo);
		context.setVariable("Three", "" + pageThree);
		context.setVariable("Four", "" + pageFour);
		context.setVariable("Five", "" + pageFive);

		if (firstPageList != null && firstPageList.size() > 0) {
			for (StartupDTO startupDTO : firstPageList) {
				sno++;
				Map<String, String> treeMap = new TreeMap<String, String>();
				treeMap.put("Sno", String.valueOf(sno));
				treeMap.put("Startupname", startupDTO.getStartupName());
				treeMap.put("District", startupDTO.getDistrict());
				treeMap.put("Assigned to hub", startupDTO.getPartnerName());
				treeMap.put("Entity", startupDTO.getEntityType());
				String onboardType = "";
				if (startupDTO.getOnboardType() == 1) {
					onboardType = "Portal";
				} else if (startupDTO.getOnboardType() == 2) {
					onboardType = "Manual";
				}
				treeMap.put("Onboarded type", onboardType);
				treeMap.put("Date", startupDTO.getDate());
				treeMap.put("Status", startupDTO.getStatus());
				pageOneList.add(treeMap);
			}
		}
		if (secondPageList != null && secondPageList.size() > 0) {
			for (StartupDTO startupDTO : secondPageList) {
				sno++;
				Map<String, String> treeMap = new TreeMap<String, String>();
				treeMap.put("Sno", String.valueOf(sno));
				treeMap.put("Startupname", startupDTO.getStartupName());
				treeMap.put("District", startupDTO.getDistrict());
				treeMap.put("Assigned to hub", startupDTO.getPartnerName());
				treeMap.put("Entity", startupDTO.getEntityType());
				String onboardType = "";
				if (startupDTO.getOnboardType() == 1) {
					onboardType = "Portal";
				} else if (startupDTO.getOnboardType() == 2) {
					onboardType = "Manual";
				}
				treeMap.put("Onboarded type", onboardType);
				treeMap.put("Date", startupDTO.getDate());
				treeMap.put("Status", startupDTO.getStatus());
				pageTwoList.add(treeMap);
			}
		}
		if (thirdPageList != null && thirdPageList.size() > 0) {
			for (StartupDTO startupDTO : thirdPageList) {
				sno++;
				Map<String, String> treeMap = new TreeMap<String, String>();
				treeMap.put("Sno", String.valueOf(sno));
				treeMap.put("Startupname", startupDTO.getStartupName());
				treeMap.put("District", startupDTO.getDistrict());
				treeMap.put("Assigned to hub", startupDTO.getPartnerName());
				treeMap.put("Entity", startupDTO.getEntityType());
				String onboardType = "";
				if (startupDTO.getOnboardType() == 1) {
					onboardType = "Portal";
				} else if (startupDTO.getOnboardType() == 2) {
					onboardType = "Manual";
				}
				treeMap.put("Onboarded type", onboardType);
				treeMap.put("Date", startupDTO.getDate());
				treeMap.put("Status", startupDTO.getStatus());
				pageThreeList.add(treeMap);
			}
		}
		if (fourthPageList != null && fourthPageList.size() > 0) {
			for (StartupDTO startupDTO : fourthPageList) {
				sno++;
				Map<String, String> treeMap = new TreeMap<String, String>();
				treeMap.put("Sno", String.valueOf(sno));
				treeMap.put("Startupname", startupDTO.getStartupName());
				treeMap.put("District", startupDTO.getDistrict());
				treeMap.put("Assigned to hub", startupDTO.getPartnerName());
				treeMap.put("Entity", startupDTO.getEntityType());
				String onboardType = "";
				if (startupDTO.getOnboardType() == 1) {
					onboardType = "Portal";
				} else if (startupDTO.getOnboardType() == 2) {
					onboardType = "Manual";
				}
				treeMap.put("Onboarded type", onboardType);
				treeMap.put("Date", startupDTO.getDate());
				treeMap.put("Status", startupDTO.getStatus());
				pageFourList.add(treeMap);
			}
		}
		if (lastPageList != null && lastPageList.size() > 0) {
			for (StartupDTO startupDTO : lastPageList) {
				sno++;
				Map<String, String> treeMap = new TreeMap<String, String>();
				treeMap.put("Sno", String.valueOf(sno));
				treeMap.put("Startupname", startupDTO.getStartupName());
				treeMap.put("District", startupDTO.getDistrict());
				treeMap.put("Assigned to hub", startupDTO.getPartnerName());
				treeMap.put("Entity", startupDTO.getEntityType());
				String onboardType = "";
				if (startupDTO.getOnboardType() == 1) {
					onboardType = "Portal";
				} else if (startupDTO.getOnboardType() == 2) {
					onboardType = "Manual";
				}
				treeMap.put("Onboarded type", onboardType);
				treeMap.put("Date", startupDTO.getDate());
				treeMap.put("Status", startupDTO.getStatus());
				pageFiveList.add(treeMap);
			}
		}
		context.setVariable("Pageone", pageOneList);
		context.setVariable("Pagetwo", pageTwoList);
		context.setVariable("Pagethree", pageThreeList);
		context.setVariable("Pagefour", pageFourList);
		context.setVariable("Pagefive", pageFiveList);

		TemplateEngine templateEngine = new TemplateEngine();
		templateEngine.setTemplateResolver(templateResolver);
		String html = templateEngine.process("Html/Report", context);

		DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd-HH-mm");
		String currentDateTime = dateFormatter.format(new Date());

		String headerKey = "Content-Disposition";
		String headerValue = "attachment; filename = Report_" + currentDateTime + ".pdf";
		response.setHeader(headerKey, headerValue);

		ServletOutputStream outputStream = response.getOutputStream();

		ITextRenderer renderer = new ITextRenderer();
		renderer.setDocumentFromString(html);
		renderer.layout();

		try {
			renderer.createPDF(outputStream);
		} catch (DocumentException ex) {
			ex.getMessage();
		} finally {
			outputStream.close();
		}
	}

	public void scheduleReportAsPdf(UserModel userModel, int day, Map<String, Long> countMap,
			Map<String, Long> countMap7day, Map<String, Long> countMap15day) {

		Context context = new Context();
		ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
		templateResolver.setSuffix(".html");
		templateResolver.setTemplateMode(TemplateMode.HTML);

		String subject = "";
		if (userModel.getRoleid() == 9) {
			if (day == 8) {
				subject = "SCST - Monthly 1st Comparison Report";
			} else if (day == 20) {
				subject = "SCST - Monthly 2nd Comparison Report";
			}
		} else if (userModel.getRoleid() == 8) {
			if (day == 8) {
				subject = "HUB - Monthly 1st Comparison Report";
			} else if (day == 20) {
				subject = "HUB - Monthly 2nd Comparison Report";
			}
		} else if (userModel.getRoleid() == 7) {
			subject = userModel.getName() + " - Weekly Report";
		}

		Map<String, String> treeMap = new TreeMap<String, String>();
		treeMap.put("roleName", subject);

		treeMap.put("validationPending", String.valueOf(countMap.get("1-0") != null ? countMap.get("1-0") : 0));
		treeMap.put("validationApproved", String.valueOf(countMap.get("2-1") != null ? countMap.get("2-1") : 0));
		treeMap.put("validationRejected", String.valueOf(countMap.get("1-2") != null ? countMap.get("1-2") : 0));

		treeMap.put("evaluationPending", String.valueOf(countMap.get("2-1") != null ? countMap.get("2-1") : 0));
		treeMap.put("evaluationBDD", String.valueOf(countMap.get("2-3") != null ? countMap.get("2-3") : 0));
		treeMap.put("evaluationMentoring", String.valueOf(countMap.get("2-4") != null ? countMap.get("2-4") : 0));

		treeMap.put("recommendedToBDD", String.valueOf(countMap.get("2-3") != null ? countMap.get("2-3") : 0));
		treeMap.put("bddSubmittedByStartup", String.valueOf(countMap.get("2-5") != null ? countMap.get("2-5") : 0));
		treeMap.put("bddReportUnderReview", String.valueOf(countMap.get("2-6") != null ? countMap.get("2-6") : 0));
		treeMap.put("bddFirstConnectApproved", String.valueOf(countMap.get("2-7") != null ? countMap.get("2-7") : 0));
		treeMap.put("bddFirstConnectRejected", String.valueOf(countMap.get("2-9") != null ? countMap.get("2-9") : 0));

		treeMap.put("approvedForBDDDeepDive", String.valueOf(countMap.get("2-7") != null ? countMap.get("2-7") : 0));
		treeMap.put("bddDeepDetailsSubByStartup",
				String.valueOf(countMap.get("2-8") != null ? countMap.get("2-8") : 0));
		treeMap.put("bddDeepDiveReportUnderReview",
				String.valueOf(countMap.get("2-10") != null ? countMap.get("2-10") : 0));
		treeMap.put("bddDeepDiveApproved", String.valueOf(countMap.get("2-11") != null ? countMap.get("2-11") : 0));
		treeMap.put("bddDeepDiveRejected", String.valueOf(countMap.get("2-12") != null ? countMap.get("2-12") : 0));

		treeMap.put("approvedForIc", String.valueOf(countMap.get("2-11") != null ? countMap.get("2-11") : 0));
		treeMap.put("approvedForPSC", String.valueOf(countMap.get("2-13") != null ? countMap.get("2-13") : 0));
		treeMap.put("icRecomToOtherSchemes", String.valueOf(countMap.get("2-14") != null ? countMap.get("2-14") : 0));

		treeMap.put("approvedForPSCPending", String.valueOf(countMap.get("2-13") != null ? countMap.get("2-13") : 0));
		treeMap.put("approvedForLDD", String.valueOf(countMap.get("2-16") != null ? countMap.get("2-16") : 0));
		treeMap.put("pscRejected", String.valueOf(countMap.get("2-15") != null ? countMap.get("2-15") : 0));

		treeMap.put("lddDetailsSubByStartup", String.valueOf(countMap.get("2-17") != null ? countMap.get("2-17") : 0));
		treeMap.put("lddReportunderReview", String.valueOf(countMap.get("2-18") != null ? countMap.get("2-18") : 0));
		treeMap.put("approvedForLDDPending", String.valueOf(countMap.get("2-16") != null ? countMap.get("2-16") : 0));
		treeMap.put("approvedForFDD", String.valueOf(countMap.get("2-20") != null ? countMap.get("2-20") : 0));
		treeMap.put("lddRecomToOtherSchemes", String.valueOf(countMap.get("2-19") != null ? countMap.get("2-19") : 0));

		treeMap.put("approvedForFDDPending", String.valueOf(countMap.get("2-20") != null ? countMap.get("2-20") : 0));
		treeMap.put("fddDetailsSubByStartup", String.valueOf(countMap.get("2-21") != null ? countMap.get("2-21") : 0));
		treeMap.put("fddReportUnderReview", String.valueOf(countMap.get("2-22") != null ? countMap.get("2-22") : 0));
		treeMap.put("movedToCPStage", String.valueOf(countMap.get("2-24") != null ? countMap.get("2-24") : 0));
		treeMap.put("fddRecomToOtherSchemes", String.valueOf(countMap.get("2-23") != null ? countMap.get("2-23") : 0));

		treeMap.put("movedToCPStagePending", String.valueOf(countMap.get("2-24") != null ? countMap.get("2-24") : 0));
		treeMap.put("fundSanctionedApproved", String.valueOf(countMap.get("2-25") != null ? countMap.get("2-25") : 0));

		treeMap.put("fundSanctionedPending", String.valueOf(countMap.get("2-25") != null ? countMap.get("2-25") : 0));
		treeMap.put("fundDisbursedApproved", String.valueOf(countMap.get("2-26") != null ? countMap.get("2-26") : 0));

		// 7 Days List
		treeMap.put("validationPending7",
				String.valueOf(countMap7day.get("1-0") != null ? countMap7day.get("1-0") : 0));
		treeMap.put("validationApproved7",
				String.valueOf(countMap7day.get("2-1") != null ? countMap7day.get("2-1") : 0));
		treeMap.put("validationRejected7",
				String.valueOf(countMap7day.get("1-2") != null ? countMap7day.get("1-2") : 0));

		treeMap.put("evaluationPending7",
				String.valueOf(countMap7day.get("2-1") != null ? countMap7day.get("2-1") : 0));
		treeMap.put("evaluationBDD7", String.valueOf(countMap7day.get("2-3") != null ? countMap7day.get("2-3") : 0));
		treeMap.put("evaluationMentoring7",
				String.valueOf(countMap7day.get("2-4") != null ? countMap7day.get("2-4") : 0));

		treeMap.put("recommendedToBDD", String.valueOf(countMap7day.get("2-3") != null ? countMap7day.get("2-3") : 0));
		treeMap.put("bddSubmittedByStartup7",
				String.valueOf(countMap7day.get("2-5") != null ? countMap7day.get("2-5") : 0));
		treeMap.put("bddReportUnderReview7",
				String.valueOf(countMap7day.get("2-6") != null ? countMap7day.get("2-6") : 0));
		treeMap.put("bddFirstConnectApproved7",
				String.valueOf(countMap7day.get("2-7") != null ? countMap7day.get("2-7") : 0));
		treeMap.put("bddFirstConnectRejected7",
				String.valueOf(countMap7day.get("2-9") != null ? countMap7day.get("2-9") : 0));

		treeMap.put("approvedForBDDDeepDive7",
				String.valueOf(countMap7day.get("2-7") != null ? countMap7day.get("2-7") : 0));
		treeMap.put("bddDeepDetailsSubByStartup7",
				String.valueOf(countMap7day.get("2-8") != null ? countMap7day.get("2-8") : 0));
		treeMap.put("bddDeepDiveReportUnderReview7",
				String.valueOf(countMap7day.get("2-10") != null ? countMap7day.get("2-10") : 0));
		treeMap.put("bddDeepDiveApproved7",
				String.valueOf(countMap7day.get("2-11") != null ? countMap7day.get("2-11") : 0));
		treeMap.put("bddDeepDiveRejected7",
				String.valueOf(countMap7day.get("2-12") != null ? countMap7day.get("2-12") : 0));

		treeMap.put("approvedForIc7", String.valueOf(countMap7day.get("2-11") != null ? countMap7day.get("2-11") : 0));
		treeMap.put("approvedForPSC7", String.valueOf(countMap7day.get("2-13") != null ? countMap7day.get("2-13") : 0));
		treeMap.put("icRecomToOtherSchemes7",
				String.valueOf(countMap7day.get("2-14") != null ? countMap7day.get("2-14") : 0));

		treeMap.put("approvedForPSCPending7",
				String.valueOf(countMap7day.get("2-13") != null ? countMap7day.get("2-13") : 0));
		treeMap.put("approvedForLDD7", String.valueOf(countMap7day.get("2-16") != null ? countMap7day.get("2-16") : 0));
		treeMap.put("pscRejected7", String.valueOf(countMap7day.get("2-15") != null ? countMap7day.get("2-15") : 0));

		treeMap.put("lddDetailsSubByStartup7",
				String.valueOf(countMap7day.get("2-17") != null ? countMap7day.get("2-17") : 0));
		treeMap.put("lddReportunderReview7",
				String.valueOf(countMap7day.get("2-18") != null ? countMap7day.get("2-18") : 0));
		treeMap.put("approvedForLDDPending7",
				String.valueOf(countMap7day.get("2-16") != null ? countMap7day.get("2-16") : 0));
		treeMap.put("approvedForFDD7", String.valueOf(countMap7day.get("2-20") != null ? countMap7day.get("2-20") : 0));
		treeMap.put("lddRecomToOtherSchemes7",
				String.valueOf(countMap7day.get("2-19") != null ? countMap7day.get("2-19") : 0));

		treeMap.put("approvedForFDDPending7",
				String.valueOf(countMap7day.get("2-20") != null ? countMap7day.get("2-20") : 0));
		treeMap.put("fddDetailsSubByStartup7",
				String.valueOf(countMap7day.get("2-21") != null ? countMap7day.get("2-21") : 0));
		treeMap.put("fddReportUnderReview7",
				String.valueOf(countMap7day.get("2-22") != null ? countMap7day.get("2-22") : 0));
		treeMap.put("movedToCPStage7", String.valueOf(countMap7day.get("2-24") != null ? countMap7day.get("2-24") : 0));
		treeMap.put("fddRecomToOtherSchemes7",
				String.valueOf(countMap7day.get("2-23") != null ? countMap7day.get("2-23") : 0));

		treeMap.put("movedToCPStagePending7",
				String.valueOf(countMap7day.get("2-24") != null ? countMap7day.get("2-24") : 0));
		treeMap.put("fundSanctionedApproved7",
				String.valueOf(countMap7day.get("2-25") != null ? countMap7day.get("2-25") : 0));

		treeMap.put("fundSanctionedPending7",
				String.valueOf(countMap7day.get("2-25") != null ? countMap7day.get("2-25") : 0));
		treeMap.put("fundDisbursedApproved7",
				String.valueOf(countMap7day.get("2-26") != null ? countMap7day.get("2-26") : 0));

		// 15 Days List
		treeMap.put("validationPending15",
				String.valueOf(countMap15day.get("1-0") != null ? countMap15day.get("1-0") : 0));
		treeMap.put("validationApproved15",
				String.valueOf(countMap15day.get("2-1") != null ? countMap15day.get("2-1") : 0));
		treeMap.put("validationRejected15",
				String.valueOf(countMap15day.get("1-2") != null ? countMap15day.get("1-2") : 0));

		treeMap.put("evaluationPending15",
				String.valueOf(countMap15day.get("2-1") != null ? countMap15day.get("2-1") : 0));
		treeMap.put("evaluationBDD15", String.valueOf(countMap15day.get("2-3") != null ? countMap15day.get("2-3") : 0));
		treeMap.put("evaluationMentoring15",
				String.valueOf(countMap15day.get("2-4") != null ? countMap15day.get("2-4") : 0));

		treeMap.put("recommendedToBDD15",
				String.valueOf(countMap15day.get("2-3") != null ? countMap15day.get("2-3") : 0));
		treeMap.put("bddSubmittedByStartup15",
				String.valueOf(countMap15day.get("2-5") != null ? countMap15day.get("2-5") : 0));
		treeMap.put("bddReportUnderReview15",
				String.valueOf(countMap15day.get("2-6") != null ? countMap15day.get("2-6") : 0));
		treeMap.put("bddFirstConnectApproved15",
				String.valueOf(countMap.get("2-7") != null ? countMap15day.get("2-7") : 0));
		treeMap.put("bddFirstConnectRejected15",
				String.valueOf(countMap15day.get("2-9") != null ? countMap15day.get("2-9") : 0));

		treeMap.put("approvedForBDDDeepDive15",
				String.valueOf(countMap15day.get("2-7") != null ? countMap15day.get("2-7") : 0));
		treeMap.put("bddDeepDetailsSubByStartup15",
				String.valueOf(countMap15day.get("2-8") != null ? countMap15day.get("2-8") : 0));
		treeMap.put("bddDeepDiveReportUnderReview15",
				String.valueOf(countMap15day.get("2-10") != null ? countMap15day.get("2-10") : 0));
		treeMap.put("bddDeepDiveApproved15",
				String.valueOf(countMap15day.get("2-11") != null ? countMap15day.get("2-11") : 0));
		treeMap.put("bddDeepDiveRejected15",
				String.valueOf(countMap15day.get("2-12") != null ? countMap15day.get("2-12") : 0));

		treeMap.put("approvedForIc15",
				String.valueOf(countMap15day.get("2-11") != null ? countMap15day.get("2-11") : 0));
		treeMap.put("approvedForPSC15",
				String.valueOf(countMap15day.get("2-13") != null ? countMap15day.get("2-13") : 0));
		treeMap.put("icRecomToOtherSchemes15",
				String.valueOf(countMap15day.get("2-14") != null ? countMap15day.get("2-14") : 0));

		treeMap.put("approvedForPSCPending15",
				String.valueOf(countMap15day.get("2-13") != null ? countMap15day.get("2-13") : 0));
		treeMap.put("approvedForLDD15",
				String.valueOf(countMap15day.get("2-16") != null ? countMap15day.get("2-16") : 0));
		treeMap.put("pscRejected15", String.valueOf(countMap15day.get("2-15") != null ? countMap15day.get("2-15") : 0));

		treeMap.put("lddDetailsSubByStartup15",
				String.valueOf(countMap15day.get("2-17") != null ? countMap15day.get("2-17") : 0));
		treeMap.put("lddReportunderReview15",
				String.valueOf(countMap15day.get("2-18") != null ? countMap15day.get("2-18") : 0));
		treeMap.put("approvedForLDDPending15",
				String.valueOf(countMap15day.get("2-16") != null ? countMap15day.get("2-16") : 0));
		treeMap.put("approvedForFDD15",
				String.valueOf(countMap15day.get("2-20") != null ? countMap15day.get("2-20") : 0));
		treeMap.put("lddRecomToOtherSchemes15",
				String.valueOf(countMap15day.get("2-19") != null ? countMap15day.get("2-19") : 0));

		treeMap.put("approvedForFDDPending15",
				String.valueOf(countMap15day.get("2-20") != null ? countMap15day.get("2-20") : 0));
		treeMap.put("fddDetailsSubByStartup15",
				String.valueOf(countMap15day.get("2-21") != null ? countMap15day.get("2-21") : 0));
		treeMap.put("fddReportUnderReview15",
				String.valueOf(countMap15day.get("2-22") != null ? countMap15day.get("2-22") : 0));
		treeMap.put("movedToCPStage15",
				String.valueOf(countMap15day.get("2-24") != null ? countMap15day.get("2-24") : 0));
		treeMap.put("fddRecomToOtherSchemes15",
				String.valueOf(countMap15day.get("2-23") != null ? countMap15day.get("2-23") : 0));

		treeMap.put("movedToCPStagePending15",
				String.valueOf(countMap15day.get("2-24") != null ? countMap15day.get("2-24") : 0));
		treeMap.put("fundSanctionedApproved15",
				String.valueOf(countMap15day.get("2-25") != null ? countMap15day.get("2-25") : 0));

		treeMap.put("fundSanctionedPending15",
				String.valueOf(countMap15day.get("2-25") != null ? countMap15day.get("2-25") : 0));
		treeMap.put("fundDisbursedApproved15",
				String.valueOf(countMap15day.get("2-26") != null ? countMap15day.get("2-26") : 0));

		for (Entry<String, String> entry : treeMap.entrySet()) {
			context.setVariable(entry.getKey(), entry.getValue());
		}

		TemplateEngine templateEngine = new TemplateEngine();
		templateEngine.setTemplateResolver(templateResolver);
		String html = templateEngine.process("Html/ScheduleReoprt", context);

		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		ITextRenderer renderer = new ITextRenderer();
		renderer.setDocumentFromString(html);
		renderer.layout();

		try {
			renderer.createPDF(outputStream);
		} catch (DocumentException ex) {
			ex.getMessage();
		}

		emailUtil.scheduledMail(subject, userModel.getEmail(), userModel.getId(), outputStream);
	}

	public byte[] reportPdf(List<StartupDTO> startupDTOList, String role, HttpServletResponse response) {

		JasperPrint jasperPrint = null;
		List<StartupDTO> startupList = new ArrayList<>();
		try {

			int id = 0;
			for (StartupDTO startupDTO : startupDTOList) {
				StartupDTO startup = new StartupDTO();

				id++;
				startup.setId(id);
				startup.setStartupName(startupDTO.getStartupName());
				startup.setDistrict(startupDTO.getDistrict());
				startup.setPartnerName(startupDTO.getPartnerName());
				startup.setEntityType(startupDTO.getEntityType());

				String onboardType = "";
				if (startupDTO.getOnboardType() == 1) {
					onboardType = "Portal";
				} else if (startupDTO.getOnboardType() == 2) {
					onboardType = "Manual";
				}

				startup.setOnboard(onboardType);
				startup.setDate(startupDTO.getDate());
				startup.setStatus(startupDTO.getStatus());

				startupList.add(startup);
			}

			File file = ResourceUtils.getFile("classpath:JasperReport/AdminReports.jrxml");
			if (!file.exists()) {
				throw new Exception("Report file not found: " + file.getAbsolutePath());
			}
			JasperReport jasperReport = JasperCompileManager.compileReport(file.getAbsolutePath());
			JRBeanCollectionDataSource jrBeanCollectionDataSource = new JRBeanCollectionDataSource(startupList);
			Map<String, Object> parameters = new HashMap<>();
			parameters.put("Parameter1", jrBeanCollectionDataSource);
			jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, jrBeanCollectionDataSource);
			response.setContentType("application/pdf");

			byte[] pdfContent = JasperExportManager.exportReportToPdf(jasperPrint);
			return pdfContent;

		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		}
	}
}