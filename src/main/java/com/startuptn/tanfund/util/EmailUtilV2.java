package com.startuptn.tanfund.util;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.entitymodel.ConfigNotificationTemplateModel;
import com.startuptn.tanfund.entitymodel.EmailLogModel;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.ConfigNotificationTemplateRepository;
import com.startuptn.tanfund.repository.EmailLogRepository;

import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;
import jakarta.mail.Multipart;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;

@Service
@EnableAsync
public class EmailUtilV2 {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private JavaMailSender tanfundMailSender;

	@Autowired
	private JavaMailSender scstMailSender;

	@Autowired
	private EmailLogRepository emailLogRepository;

	@Autowired
	private ConfigNotificationTemplateRepository configNotificationTemplateRepository;

	@Value("${spring.mail.errorReceipients}")
	private String errorReceipients;

	@Value("${spring.mail.tanfund.cc}")
	private String tanfundCC;

	@Value("${spring.mail.scstfund.cc}")
	private String scstCC;

	@Value("${spring.mail.tanfund.username}")
	private String tanfundUsername;

	@Value("${spring.mail.scstfund.username}")
	private String scstUsername;

	public EmailUtilV2(@Qualifier("tanfundSender") JavaMailSender tanfundSender,
			@Qualifier("scstSender") JavaMailSender scstSender) {
		this.tanfundMailSender = tanfundSender;
		this.scstMailSender = scstSender;
	}

	@Async
	public void sendEmail(String email, HashMap<String, String> hashMap, String type, String sender) {

		ConfigNotificationTemplateModel notificationTemplateModel = configNotificationTemplateRepository
				.getByModeAndTypeAndActive("EMAIL", type, true);

		if (notificationTemplateModel == null) {
			throw new TanfundException(ErrorEnum.INVALID_TEMPLATE);
		}
		String body = dynamicTemplate(hashMap, notificationTemplateModel.getBody());

		String subject = "";
		if (notificationTemplateModel.getSubject().contains("<?")
				&& notificationTemplateModel.getSubject().contains("?>")) {
			subject = dynamicTemplate(hashMap, notificationTemplateModel.getSubject());
		} else {
			subject = notificationTemplateModel.getSubject();
		}

		EmailLogModel logEmailModel = EmailLogModel.builder().active(true).sentto(email).type(type).build();
		logEmailModel = emailLogRepository.save(logEmailModel);

		try {
			MimeMessage message = null;
			if (sender.equals("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}

			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			helper.setTo(email);
			helper.setText(body, true);
			helper.setSubject(subject);

			if (sender.equals("scst")) {
				helper.setFrom(scstUsername);
				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				helper.setFrom(tanfundUsername);
				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}

			logEmailModel.setStatus(true);
			logEmailModel.setSenttime(ZonedDateTime.now());
			logEmailModel.setMessage("Email Sent");
			emailLogRepository.save(logEmailModel);

		} catch (Exception e) {
			logger.error("Exception in class EmailUtil method sendEmail :: " + e.getMessage());
			logEmailModel.setMessage("Exception in class EmailUtil method sendEmail :: " + e.getMessage());
			logEmailModel.setStatus(false);
			logEmailModel.setSenttime(ZonedDateTime.now());
			emailLogRepository.save(logEmailModel);
			throw new TanfundException(ErrorEnum.INVALID_EMAIL);
		}
	}

	@Async
	public void sendEmailDocRoom(String email, HashMap<String, String> hashMap, String type, String sender) {
		String subject = hashMap.get("subject");

		String htmltemplatebody = "<html>\r\n" + "\r\n" + "<head>\r\n"
				+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
				+ "    <title>Startup Application Status</title>\r\n" + "</head>\r\n" + "\r\n"
				+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
				+ "    <div style=\"width: auto; height: 100%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
				+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
				+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
				+ "        <div style=\"width: 75%; height: auto;background: #ffffff; border-radius: 10px; margin: auto;\">\r\n"
				+ "            <div\r\n"
				+ "                style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;padding: 20px;font-weight: bold;text-align: left;margin-left: 15px;\">\r\n"
				+ "                Dear <?startupname?>,\r\n" + "                <br><br>\r\n"
				+ "                <span style=\"margin-left: 15px;font-weight: 500;\">\r\n"
				+ "				<?body?>\r\n" + "                </span> \r\n" + "            </div>\r\n"
				+ "            <div style=\"padding-top: 5px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
				+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
				+ "            </div>\r\n" + "            <hr style=\"margin-top: 25px;width: 96%;opacity: 0.50;\">\r\n"
				+ "            <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
				+ "                <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
				+ "                    Best Regards, </div>\r\n"
				+ "                <div style=\"padding-top: 3px;\">\r\n"
				+ "                    <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
				+ "                    </span>\r\n"
				+ "                    <span style=\"color: #292E70; font-size: 13px;\">\r\n"
				+ "                        team </span>\r\n" + "                </div>\r\n" + "            </div>\r\n"
				+ "            <div style=\"text-align: right; padding-top: 15px;\">\r\n"
				+ "                <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
				+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
				+ "                        height=\"30\" /></a>\r\n"
				+ "                <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
				+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
				+ "                        height=\"30\" /></a>\r\n"
				+ "                <a style=\"padding-right: 10px;\" href=\"https://x.com/TheStartupTN\"><img\r\n"
				+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
				+ "                        height=\"30\" /></a>\r\n"
				+ "                <a style=\"padding-right: 30px;\"\r\n"
				+ "                    href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
				+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
				+ "                        height=\"30\" /></a>\r\n" + "            </div>\r\n"
				+ "            <div style=\"position: relative;margin-top: 2%;text-align: center;\">\r\n"
				+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
				+ "                    reserved.</span>\r\n" + "            </div><br>\r\n" + "        </div>\r\n"
				+ "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";

		String body = dynamicTemplate(hashMap, htmltemplatebody);

		EmailLogModel logEmailModel = EmailLogModel.builder().sentto(email).type(type).build();
		logEmailModel = emailLogRepository.save(logEmailModel);

		try {
			MimeMessage message = null;
			if (sender.equals("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}

			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			helper.setTo(email);
			helper.setText(body, true);
			helper.setSubject(subject);

			if (sender.equals("scst")) {
				helper.setFrom(scstUsername);
				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				helper.setFrom(tanfundUsername);
				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}

			logEmailModel.setStatus(true);
			logEmailModel.setSenttime(ZonedDateTime.now());
			logEmailModel.setMessage("Email Sent");
			emailLogRepository.save(logEmailModel);

		} catch (Exception e) {
			logger.error("Exception in class EmailUtil method sendEmail :: " + e.getMessage());
			logEmailModel.setMessage("Exception in class EmailUtil method sendEmail :: " + e.getMessage());
			logEmailModel.setStatus(false);
			logEmailModel.setSenttime(ZonedDateTime.now());
			emailLogRepository.save(logEmailModel);
			throw new TanfundException(ErrorEnum.INVALID_EMAIL);
		}
	}

	@Async
	public void sendEmailAsList(List<String> emailList, HashMap<String, String> hashMap, String type, String sender) {

		String email = String.join(",", emailList);

		ConfigNotificationTemplateModel notificationTemplateModel = configNotificationTemplateRepository
				.getByModeAndTypeAndActive("EMAIL", type, true);

		if (notificationTemplateModel == null) {
			throw new TanfundException(ErrorEnum.INVALID_TEMPLATE);
		}
		String body = dynamicTemplate(hashMap, notificationTemplateModel.getBody());
		String subject = dynamicTemplate(hashMap, notificationTemplateModel.getSubject());

		EmailLogModel logEmailModel = EmailLogModel.builder().active(true).sentto(email).type(type).build();
		logEmailModel = emailLogRepository.save(logEmailModel);

		try {
			MimeMessage message = null;
			if (sender.equals("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}

			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			if (emailList != null && emailList.size() > 0) {
				String[] emailArr = new String[emailList.size()];
				emailArr = emailList.toArray(emailArr);
				helper.setTo(emailArr);
			}
			helper.setText(body, true);
			helper.setSubject(subject);

			if (sender.equals("scst")) {
				helper.setFrom(scstUsername);
				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				helper.setFrom(tanfundUsername);
				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}

			logEmailModel.setStatus(true);
			logEmailModel.setSenttime(ZonedDateTime.now());
			logEmailModel.setMessage("Email Sent");
			emailLogRepository.save(logEmailModel);

		} catch (Exception e) {
			logger.error("Exception in class EmailUtil method sendEmail :: " + e.getMessage());
			logEmailModel.setMessage("Exception in class EmailUtil method sendEmail :: " + e.getMessage());
			logEmailModel.setStatus(false);
			logEmailModel.setSenttime(ZonedDateTime.now());
			emailLogRepository.save(logEmailModel);
			throw new TanfundException(ErrorEnum.INVALID_EMAIL);
		}
	}

	@Async
	public void sendRegistrationSuccessMail(String sender, long userid, String name, String email, String type) {
		final String methodName = "sendRegistrationSuccessMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("RegistrationSuccess").userid(userid).build();

		HashMap<String, String> hashMap = new HashMap<String, String>();
		try {
			MimeMessage message = null;
			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			ConfigNotificationTemplateModel notificationTemplateModel = configNotificationTemplateRepository
					.getByModeAndTypeAndActive("EMAIL", type, true);

			if (notificationTemplateModel == null) {
				throw new TanfundException(ErrorEnum.INVALID_TEMPLATE);
			}

			hashMap.put("name", name);

			String body = dynamicTemplate(hashMap, notificationTemplateModel.getBody());

			if (sender.equalsIgnoreCase("scst")) {
				helper.setTo(email);
				helper.setFrom(scstUsername);
				helper.setText(body, true);
				helper.setSubject(notificationTemplateModel.getSubject());
				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				helper.setTo(email);
				helper.setFrom(tanfundUsername);
				helper.setText(body, true);
				helper.setSubject(notificationTemplateModel.getSubject());
				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + "EmailUtilV2" + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendRegistrationMail(String sender, long userid, String name, String type, String email,
			String userName, String otp) {
		final String methodName = "sendRegistrationMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("Registration").userid(userid).build();
		HashMap<String, String> hashMap = new HashMap<String, String>();
		try {
			MimeMessage message = null;
			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			String[] splitOTP = otp.split("", 6);

			String firstDigit = splitOTP[0];
			String secondDigit = splitOTP[1];
			String thirdDigit = splitOTP[2];
			String fourthDigit = splitOTP[3];
			String fivthDigit = splitOTP[4];
			String sixthDigit = splitOTP[5];

			ConfigNotificationTemplateModel notificationTemplateModel = configNotificationTemplateRepository
					.getByModeAndTypeAndActive("EMAIL", type, true);

			if (notificationTemplateModel == null) {
				throw new TanfundException(ErrorEnum.INVALID_TEMPLATE);
			}

			hashMap.put("userName", userName);

			hashMap.put("firstDigit", firstDigit);
			hashMap.put("secondDigit", secondDigit);
			hashMap.put("thirdDigit", thirdDigit);
			hashMap.put("fourthDigit", fourthDigit);
			hashMap.put("fivthDigit", fivthDigit);
			hashMap.put("sixthDigit", sixthDigit);

			String body = dynamicTemplate(hashMap, notificationTemplateModel.getBody());

			if (sender.equalsIgnoreCase("scst")) {
				helper.setTo(email);
				helper.setFrom(scstUsername);
				helper.setText(body, true);
				helper.setSubject(notificationTemplateModel.getSubject());

				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				helper.setTo(email);
				helper.setFrom(tanfundUsername);
				helper.setText(body, true);
				helper.setSubject(notificationTemplateModel.getSubject());
				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + "EmailUtilV2" + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendStartupAppPDFMail(String email, HashMap<String, String> hashMap,
			LinkedHashMap<String, byte[]> pdfHash, String type, String sender) {

		ConfigNotificationTemplateModel notificationTemplateModel = configNotificationTemplateRepository
				.getByModeAndTypeAndActive("EMAIL", type, true);

		if (notificationTemplateModel == null) {
			throw new TanfundException(ErrorEnum.INVALID_TEMPLATE);
		}

		String body = dynamicTemplate(hashMap, notificationTemplateModel.getBody());
		String subject = dynamicTemplate(hashMap, notificationTemplateModel.getSubject());// Add dynamic template logic

		EmailLogModel logEmailModel = EmailLogModel.builder().sentto(email).type(type).build();
		logEmailModel = emailLogRepository.save(logEmailModel);

		try {
			MimeMessage message = null;
			if (sender.equals("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}

			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			for (Map.Entry<String, byte[]> entry : pdfHash.entrySet()) {
				String filename = entry.getKey();
				byte[] pdfBytes = entry.getValue();

				// Create the PDF attachment for each entry in the hashmap
				DataSource pdfSource = new ByteArrayDataSource(pdfBytes, "application/pdf");
				helper.addAttachment(filename, pdfSource); // Add the PDF attachment with the provided filename
			}
			helper.setTo(email);
			helper.setText(body, true);
			helper.setSubject(subject);

			if (sender.equals("scst")) {
				helper.setFrom(scstUsername);
				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				helper.setFrom(tanfundUsername);
				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}

			logEmailModel.setStatus(true);
			logEmailModel.setSenttime(ZonedDateTime.now());
			logEmailModel.setMessage("Email Sent");
			emailLogRepository.save(logEmailModel);

		} catch (Exception e) {
			logger.error("Exception in class EmailUtil method sendEmail :: " + e.getMessage());
			logEmailModel.setMessage("Exception in class EmailUtil method sendEmail :: " + e.getMessage());
			logEmailModel.setStatus(false);
			logEmailModel.setSenttime(ZonedDateTime.now());
			emailLogRepository.save(logEmailModel);
			throw new TanfundException(ErrorEnum.INVALID_EMAIL);
		}
	}

	@Async
	public void sendStartupAppExcelMail(XSSFWorkbook workbooks, List<String> emails, String filename, String type,
			HashMap<String, String> hashMap, String sender) {
		String email = String.join(",", emails);
		ConfigNotificationTemplateModel notificationTemplateModel = configNotificationTemplateRepository
				.getByModeAndTypeAndActive("EMAIL", type, true);

		if (notificationTemplateModel == null) {
			throw new TanfundException(ErrorEnum.INVALID_TEMPLATE);
		}
		FileOutputStream fileOut = null;

		String body = dynamicTemplate(hashMap, notificationTemplateModel.getBody());
		String subject = dynamicTemplate(hashMap, notificationTemplateModel.getSubject());// Add dynamic template logic

		EmailLogModel logEmailModel = EmailLogModel.builder().sentto(email).type(type).build();
		logEmailModel = emailLogRepository.save(logEmailModel);

		try {
			MimeMessage message = sender.equals("scst") ? scstMailSender.createMimeMessage()
					: tanfundMailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			Multipart multipart = new MimeMultipart();

			// Set subject and body BEFORE sending the email
			helper.setSubject(subject);
			helper.setText(body, true); // HTML enabled

			// Add email body as a part of multipart
			MimeBodyPart textBodyPart = new MimeBodyPart();
			textBodyPart.setContent(body, "text/html; charset=utf-8");
			multipart.addBodyPart(textBodyPart);

			// Add attachment
			fileOut = new FileOutputStream(filename);
			workbooks.write(fileOut);

			MimeBodyPart attachmentBodyPart = new MimeBodyPart();
			DataSource source = new FileDataSource(filename);
			attachmentBodyPart.setDataHandler(new DataHandler(source));
			attachmentBodyPart.setFileName(filename);
			multipart.addBodyPart(attachmentBodyPart);

			message.setContent(multipart);

			if (!emails.isEmpty()) {
				helper.setTo(emails.toArray(new String[0]));
			}

			helper.setFrom(sender.equals("scst") ? scstUsername : tanfundUsername);

			if (sender.equals("scst") && scstCC != null && !scstCC.isEmpty()) {
				helper.setCc(scstCC);
			} else if (!sender.equals("scst") && tanfundCC != null && !tanfundCC.isEmpty()) {
				helper.setCc(tanfundCC);
			}

			// Send the email
			if (sender.equals("scst")) {
				scstMailSender.send(message);
			} else {
				tanfundMailSender.send(message);
			}

			logEmailModel.setStatus(true);
			logEmailModel.setSenttime(ZonedDateTime.now());
			logEmailModel.setMessage("Email Sent");
			emailLogRepository.save(logEmailModel);

		} catch (Exception e) {
			logger.error("Exception in class EmailUtil method sendEmail :: " + e.getMessage());
			logEmailModel.setMessage("Exception in class EmailUtil method sendEmail :: " + e.getMessage());
			logEmailModel.setStatus(false);
			logEmailModel.setSenttime(ZonedDateTime.now());
			emailLogRepository.save(logEmailModel);
			throw new TanfundException(ErrorEnum.INVALID_EMAIL);
		} finally {
			if (fileOut != null) {
				try {
					fileOut.close();
				} catch (IOException e) {
					logger.error("Exception in :: " + "sendStartupAppExcelMail" + e.getMessage());
				}
			}
			if (workbooks != null) {
				try {
					workbooks.close();
				} catch (IOException e) {
					logger.error("Exception in :: " + "sendStartupAppExcelMail" + e.getMessage());
				}
			}
		}
	}

	public String dynamicTemplate(HashMap<String, String> map, String template) {
		try {
			while (template.contains("<?")) {
				int startIndex = template.indexOf("<?") + 2;
				int endIndex = template.indexOf("?>", startIndex);
				if (endIndex == -1) {
					logger.error("Template syntax error: missing closing '?>'");
					break;
				}
				String key = template.substring(startIndex, endIndex);
				String value = map.getOrDefault(key, "");
				template = template.replace("<?" + key + "?>", value);
			}
		} catch (Exception ex) {
			logger.error("TemplateProcessor : dynamicTemplate : " + ex.getMessage(), ex);
		}
		return template;
	}

	@Async
	public void sendStartupAppExcelMailV2(XSSFWorkbook workbooks, List<String> emails, String filename, String type,
			HashMap<String, String> hashMap, String sender) {
		String email = String.join(",", emails);
		ConfigNotificationTemplateModel notificationTemplateModel = configNotificationTemplateRepository
				.getByModeAndTypeAndActive("EMAIL", type, true);

		if (notificationTemplateModel == null) {
			throw new TanfundException(ErrorEnum.INVALID_TEMPLATE);
		}

		String body = dynamicTemplate(hashMap, notificationTemplateModel.getBody());
		String subject = dynamicTemplate(hashMap, notificationTemplateModel.getSubject());

		EmailLogModel logEmailModel = EmailLogModel.builder().sentto(email).type(type).build();
		logEmailModel = emailLogRepository.save(logEmailModel);

		try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
			workbooks.write(byteArrayOutputStream);
			byte[] excelBytes = byteArrayOutputStream.toByteArray(); // Excel file in memory

			MimeMessage message = sender.equals("scst") ? scstMailSender.createMimeMessage()
					: tanfundMailSender.createMimeMessage();

			MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());

			helper.setSubject(subject);
			helper.setText(body, true);
			helper.setTo(emails.toArray(new String[0]));
			helper.setFrom(sender.equals("scst") ? scstUsername : tanfundUsername);

			// Set CC if available
			if (sender.equals("scst") && scstCC != null && !scstCC.isEmpty()) {
				helper.setCc(scstCC);
			} else if (!sender.equals("scst") && tanfundCC != null && !tanfundCC.isEmpty()) {
				helper.setCc(tanfundCC);
			}

			// Attach the Excel file as an in-memory attachment
			DataSource attachmentDataSource = new ByteArrayDataSource(excelBytes,
					"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			helper.addAttachment(filename, attachmentDataSource);

			// Send the email
			if (sender.equals("scst")) {
				scstMailSender.send(message);
			} else {
				tanfundMailSender.send(message);
			}

			logEmailModel.setStatus(true);
			logEmailModel.setSenttime(ZonedDateTime.now());
			logEmailModel.setMessage("Email Sent");
			emailLogRepository.save(logEmailModel);

		} catch (Exception e) {
			logger.error("Exception in sendStartupAppExcelMail: " + e.getMessage(), e);
			logEmailModel.setMessage("Exception: " + e.getMessage());
			logEmailModel.setStatus(false);
			logEmailModel.setSenttime(ZonedDateTime.now());
			emailLogRepository.save(logEmailModel);
			throw new TanfundException(ErrorEnum.INVALID_EMAIL);
		} finally {
			try {
				workbooks.close();
			} catch (IOException e) {
				logger.error("Error closing workbook: " + e.getMessage());
			}
		}
	}

	@Async
	public void sendMultipleStartupExcelMail(Map<XSSFWorkbook, String> workbookMap, List<String> emails, String type,
			HashMap<String, String> hashMap, String sender) {
		String email = String.join(",", emails);
		ConfigNotificationTemplateModel notificationTemplateModel = configNotificationTemplateRepository
				.getByModeAndTypeAndActive("EMAIL", type, true);

		if (notificationTemplateModel == null) {
			throw new TanfundException(ErrorEnum.INVALID_TEMPLATE);
		}

		String body = dynamicTemplate(hashMap, notificationTemplateModel.getBody());
		String subject = dynamicTemplate(hashMap, notificationTemplateModel.getSubject());

		EmailLogModel logEmailModel = EmailLogModel.builder().sentto(email).type(type).build();
		logEmailModel = emailLogRepository.save(logEmailModel);

		try {
			MimeMessage message = sender.equals("scst") ? scstMailSender.createMimeMessage()
					: tanfundMailSender.createMimeMessage();

			MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());

			helper.setSubject(subject);
			helper.setText(body, true);
			helper.setTo(emails.toArray(new String[0]));
			helper.setFrom(sender.equals("scst") ? scstUsername : tanfundUsername);

			// Set CC
			if (sender.equals("scst") && scstCC != null && !scstCC.isEmpty()) {
				helper.setCc(scstCC);
			} else if (!sender.equals("scst") && tanfundCC != null && !tanfundCC.isEmpty()) {
				helper.setCc(tanfundCC);
			}

			// Attach all workbooks
			for (Map.Entry<XSSFWorkbook, String> entry : workbookMap.entrySet()) {
				XSSFWorkbook workbook = entry.getKey();
				String filename = entry.getValue();

				try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
					workbook.write(byteArrayOutputStream);
					byte[] excelBytes = byteArrayOutputStream.toByteArray();

					DataSource attachmentDataSource = new ByteArrayDataSource(excelBytes,
							"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
					helper.addAttachment(filename, attachmentDataSource);
				}

				// Close workbook
				try {
					workbook.close();
				} catch (IOException e) {
					logger.error("Error closing workbook: " + e.getMessage());
				}
			}

			// Send the email
			if (sender.equals("scst")) {
				scstMailSender.send(message);
			} else {
				tanfundMailSender.send(message);
			}

			logEmailModel.setStatus(true);
			logEmailModel.setSenttime(ZonedDateTime.now());
			logEmailModel.setMessage("Email Sent with multiple attachments");
			emailLogRepository.save(logEmailModel);

		} catch (Exception e) {
			logger.error("Exception in sendMultipleStartupExcelMailV2: " + e.getMessage(), e);
			logEmailModel.setMessage("Exception: " + e.getMessage());
			logEmailModel.setStatus(false);
			logEmailModel.setSenttime(ZonedDateTime.now());
			emailLogRepository.save(logEmailModel);
			throw new TanfundException(ErrorEnum.INVALID_EMAIL);
		}
	}

}