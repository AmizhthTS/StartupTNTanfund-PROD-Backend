package com.startuptn.tanfund.util;

import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.imageio.ImageIO;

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

import com.startuptn.tanfund.entitymodel.EmailLogModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.repository.EmailLogRepository;
import com.startuptn.tanfund.repository.UserRepository;

import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;
import jakarta.mail.BodyPart;
import jakarta.mail.Multipart;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;

@Service
@EnableAsync
public class EmailUtil {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final String className = "EmailUtil";

	@Autowired
	private JavaMailSender tanfundMailSender;

	@Autowired
	private JavaMailSender scstMailSender;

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

	@Autowired
	private EmailLogRepository emailLogRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private GeneralConfigUtil generalConfigUtil;

	public EmailUtil(@Qualifier("tanfundSender") JavaMailSender tanfundSender,
			@Qualifier("scstSender") JavaMailSender scstSender) {
		this.tanfundMailSender = tanfundSender;
		this.scstMailSender = scstSender;
	}

	@Async
	public void sendRegistrationMail(String sender, long userid, String name, String role, String email,
			String userName, String otp) {
		final String methodName = "sendRegistrationMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("Registration").userid(userid).build();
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

			if (sender.equalsIgnoreCase("scst")) {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title>Register OTP</title>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div style=\"padding-top: 3%;font-size: 14px;font-weight: bold;margin-bottom: 15px;\">Hi "
						+ userName + ",</div>\r\n"
						+ "            <div style=\"text-align: center;font-size: 12px;padding: 10px;\"><span>You\r\n"
						+ "                    have been successfully registered as</span><span>\r\n"
						+ "                </span><span style=\"font-family: Arial Black;\">" + role + "</span>\r\n"
						+ "                for <span style=\"color: #253B80;\">StartupTN\r\n"
						+ "                </span><span style=\"font-family: Arial Black;color: #253B80;\">TANFUND,\r\n"
						+ "                </span><br>below\r\n"
						+ "                are your credentials. Kindly change password once logged in\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"font-size: 15px;padding-top: 15px;\">\r\n"
						+ "                One Time Passcode :</div>\r\n"
						+ "            <div style=\"padding-top: 20px;\">\r\n"
						+ "                <span style=\"color: #0071ED; font-size: 24px; font-weight: 600;\">\r\n"
						+ "                    " + firstDigit + " </span>\r\n"
						+ "                <span style=\"text-align: center; color: #0071ED; font-size: 24px; font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                    " + secondDigit + " </span>\r\n"
						+ "                <span style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                    " + thirdDigit + " </span>\r\n"
						+ "                <span style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                    " + fourthDigit + " </span>\r\n"
						+ "                <span style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                    " + fivthDigit + " </span>\r\n"
						+ "                <span style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                    " + sixthDigit + " </span>\r\n" + "            </div>\r\n"
						+ "            <div style=\"margin-top: 15px;\">\r\n"
						+ "                <span style=\"color: rgba(0, 0, 0, 0.90); font-size: 12px; font-family: Poppins; font-weight: 500;\">OTP\r\n"
						+ "                    will expire in</span>\r\n"
						+ "                <span style=\"color: #253B80; font-size: 14px; font-family: Poppins; font-weight: 600;\">60\r\n"
						+ "                    seconds</span>\r\n" + "            </div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                    Best Regards, </div>\r\n"
						+ "                <div style=\"padding-top: 3px;\">\r\n"
						+ "                    <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
						+ "                    </span>\r\n"
						+ "                    <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                        team </span>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 50px;\"\r\n"
						+ "                    href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n" + "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(email);
				helper.setFrom(scstUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - SCSTFUND Registration Request");

				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title>Register OTP</title>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div style=\"padding-top: 3%;font-size: 14px;font-weight: bold;margin-bottom: 15px;\">Hi "
						+ userName + ",</div>\r\n"
						+ "            <div style=\"text-align: center;font-size: 12px;padding: 10px;\"><span>You\r\n"
						+ "                    have been successfully registered as</span><span>\r\n"
						+ "                </span><span style=\"font-family: Arial Black;\">" + role + "</span>\r\n"
						+ "                for <span style=\"color: #253B80;\">StartupTN\r\n"
						+ "                </span><span style=\"font-family: Arial Black;color: #253B80;\">TANFUND,\r\n"
						+ "                </span><br>below\r\n"
						+ "                are your credentials. Kindly change password once logged in\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"font-size: 15px;padding-top: 15px;\">\r\n"
						+ "                One Time Passcode :</div>\r\n"
						+ "            <div style=\"padding-top: 20px;\">\r\n"
						+ "                <span style=\"color: #0071ED; font-size: 24px; font-weight: 600;\">\r\n"
						+ "                    " + firstDigit + " </span>\r\n"
						+ "                <span style=\"text-align: center; color: #0071ED; font-size: 24px; font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                    " + secondDigit + " </span>\r\n"
						+ "                <span style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                    " + thirdDigit + " </span>\r\n"
						+ "                <span style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                    " + fourthDigit + " </span>\r\n"
						+ "                <span style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                    " + fivthDigit + " </span>\r\n"
						+ "                <span style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                    " + sixthDigit + " </span>\r\n" + "            </div>\r\n"
						+ "            <div style=\"margin-top: 15px;\">\r\n"
						+ "                <span style=\"color: rgba(0, 0, 0, 0.90); font-size: 12px; font-family: Poppins; font-weight: 500;\">OTP\r\n"
						+ "                    will expire in</span>\r\n"
						+ "                <span style=\"color: #253B80; font-size: 14px; font-family: Poppins; font-weight: 600;\">60\r\n"
						+ "                    seconds</span>\r\n" + "            </div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                    Best Regards, </div>\r\n"
						+ "                <div style=\"padding-top: 3px;\">\r\n"
						+ "                    <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
						+ "                    </span>\r\n"
						+ "                    <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                        team </span>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 50px;\"\r\n"
						+ "                    href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n" + "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(email);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - TANFUND Registration Request");
				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendRegistrationSuccessMail(String sender, long userid, String name, String email, String role) {
		final String methodName = "sendRegistrationSuccessMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("RegistrationSuccess").userid(userid).build();
		try {
			MimeMessage message = null;
			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			if (sender.equalsIgnoreCase("scst")) {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title>Register OTP</title>\r\n" + "    <style>\r\n" + "        .btn.btn-primary {\r\n"
						+ "            border-radius: 5px;\r\n" + "            padding: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            color: white;\r\n"
						+ "            text-decoration: none;\r\n" + "        }\r\n" + "    </style>\r\n"
						+ "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div style=\"padding-top: 3%;font-size: 14px;font-weight: bold;margin-bottom: 15px;\">Hi\r\n"
						+ name + ",</div>\r\n"
						+ "            <div style=\"text-align: center;font-size: 12px;padding: 10px;\"><span>You\r\n"
						+ "                    have been successfully registered as\r\n"
						+ "                </span><span style=\"font-family: Arial Black;\">STARTUP</span>\r\n"
						+ "                for <span style=\"color: #253B80;\">StartupTN\r\n"
						+ "                </span><span style=\"font-family: Arial Black;color: #253B80;\">TANFUND<br>\r\n"
						+ "                </span>Kindly login and submit your startup details using username or email\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"text-align:center; padding:15px; text-decoration: none;\"><a href=\"https://tanfund.in/#/sign-in\"\r\n"
						+ "                    class=\"btn btn-primary\" style=\"text-decoration: none;\">Login</a></div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this,<br> you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                    Best Regards, </div>\r\n"
						+ "                <div style=\"padding-top: 3px;\">\r\n"
						+ "                    <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
						+ "                    </span>\r\n"
						+ "                    <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                        team </span>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 50px;\"\r\n"
						+ "                    href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n" + "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";

				helper.setTo(email);
				helper.setFrom(scstUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - SCSTFUND Registration Success");
				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title>Register OTP</title>\r\n" + "    <style>\r\n" + "        .btn.btn-primary {\r\n"
						+ "            border-radius: 5px;\r\n" + "            padding: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            color: white;\r\n"
						+ "            text-decoration: none;\r\n" + "        }\r\n" + "    </style>\r\n"
						+ "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div style=\"padding-top: 3%;font-size: 14px;font-weight: bold;margin-bottom: 15px;\">Hi\r\n"
						+ name + ",</div>\r\n"
						+ "            <div style=\"text-align: center;font-size: 12px;padding: 10px;\"><span>You\r\n"
						+ "                    have been successfully registered as\r\n"
						+ "                </span><span style=\"font-family: Arial Black;\">STARTUP</span>\r\n"
						+ "                for <span style=\"color: #253B80;\">StartupTN\r\n"
						+ "                </span><span style=\"font-family: Arial Black;color: #253B80;\">TANFUND<br>\r\n"
						+ "                </span>Kindly login and submit your startup details using username or email\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"text-align:center; padding:15px; text-decoration: none;\"><a href=\"https://tanfund.in/#/sign-in\"\r\n"
						+ "                    class=\"btn btn-primary\" style=\"text-decoration: none;\">Login</a></div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this,<br> you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                    Best Regards, </div>\r\n"
						+ "                <div style=\"padding-top: 3px;\">\r\n"
						+ "                    <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
						+ "                    </span>\r\n"
						+ "                    <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                        team </span>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 50px;\"\r\n"
						+ "                    href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n" + "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";

				helper.setTo(email);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - TANFUND Registration Success");
				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendForgotPasswordMail(String sender, long userid, String name, String email, String userName,
			String otp) {
		final String methodName = "sendForgotPasswordMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("ForgotPassword").userid(userid).build();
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
			String fifthDigit = splitOTP[4];
			String sixthDigit = splitOTP[5];

			if (sender.equalsIgnoreCase("scst")) {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text-author {\r\n"
						+ "            bordeR: 1px solid rgba(0, 0, 0, .05);\r\n" + "            max-width: 40%;\r\n"
						+ "            margin: 0 auto;\r\n" + "            /* padding: -0.5em; */\r\n" + "        }\r\n"
						+ "\r\n" + "        .text {\r\n" + "            font-size: 10px;\r\n"
						+ "            color: #143060;\r\n" + "            text-align: center;\r\n" + "        }\r\n"
						+ "\r\n" + "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div class=\"text\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\"> Dear <b>\r\n"
						+ name + " </b>,<br><br> Please use the below OTP and update your Password.</div>\r\n"
						+ "                <div style=\"font-size: 15px;padding-top: 15px;\">\r\n"
						+ "                    One Time Passcode :</div>\r\n"
						+ "                <div style=\"padding-top: 20px;\">\r\n"
						+ "                    <span style=\"color: #0071ED; font-size: 24px; font-weight: 600;\">\r\n"
						+ "                       " + firstDigit + " </span>\r\n" + "                    <span\r\n"
						+ "                        style=\"text-align: center; color: #0071ED; font-size: 24px; font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                       " + secondDigit + "</span>\r\n" + "                    <span\r\n"
						+ "                        style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                        " + thirdDigit + "</span>\r\n" + "                    <span\r\n"
						+ "                        style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                        " + fourthDigit + "</span>\r\n" + "                    <span\r\n"
						+ "                        style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                        " + fifthDigit + "</span>\r\n" + "                    <span\r\n"
						+ "                        style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                        " + sixthDigit + "</span>\r\n" + "                </div>\r\n"
						+ "                <div style=\"margin-top: 15px;\">\r\n" + "                    <span\r\n"
						+ "                        style=\"color: rgba(0, 0, 0, 0.90); font-size: 12px; font-family: Poppins; font-weight: 500;\">OTP\r\n"
						+ "                        will expire in</span>\r\n"
						+ "                    <span style=\"color: #253B80; font-size: 14px; font-family: Poppins; font-weight: 600;\">60\r\n"
						+ "                        seconds</span>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n" + "\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                            15px;\">STARTUPTN </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\"\r\n"
						+ "                            width=\"30\" height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(email);
				helper.setFrom(scstUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - SCSTFUND Password Update");

				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text-author {\r\n"
						+ "            bordeR: 1px solid rgba(0, 0, 0, .05);\r\n" + "            max-width: 40%;\r\n"
						+ "            margin: 0 auto;\r\n" + "            /* padding: -0.5em; */\r\n" + "        }\r\n"
						+ "\r\n" + "        .text {\r\n" + "            font-size: 10px;\r\n"
						+ "            color: #143060;\r\n" + "            text-align: center;\r\n" + "        }\r\n"
						+ "\r\n" + "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div class=\"text\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\"> Dear <b>\r\n"
						+ name + " </b>,<br><br> Please use the below OTP and update your Password.</div>\r\n"
						+ "                <div style=\"font-size: 15px;padding-top: 15px;\">\r\n"
						+ "                    One Time Passcode :</div>\r\n"
						+ "                <div style=\"padding-top: 20px;\">\r\n"
						+ "                    <span style=\"color: #0071ED; font-size: 24px; font-weight: 600;\">\r\n"
						+ "                       " + firstDigit + " </span>\r\n" + "                    <span\r\n"
						+ "                        style=\"text-align: center; color: #0071ED; font-size: 24px; font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                       " + secondDigit + "</span>\r\n" + "                    <span\r\n"
						+ "                        style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                        " + thirdDigit + "</span>\r\n" + "                    <span\r\n"
						+ "                        style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                        " + fourthDigit + "</span>\r\n" + "                    <span\r\n"
						+ "                        style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                        " + fifthDigit + "</span>\r\n" + "                    <span\r\n"
						+ "                        style=\"text-align: center; color: #0071ED; font-size: 24px;font-weight: 600;padding-left: 10px;\">\r\n"
						+ "                        " + sixthDigit + "</span>\r\n" + "                </div>\r\n"
						+ "                <div style=\"margin-top: 15px;\">\r\n" + "                    <span\r\n"
						+ "                        style=\"color: rgba(0, 0, 0, 0.90); font-size: 12px; font-family: Poppins; font-weight: 500;\">OTP\r\n"
						+ "                        will expire in</span>\r\n"
						+ "                    <span style=\"color: #253B80; font-size: 14px; font-family: Poppins; font-weight: 600;\">60\r\n"
						+ "                        seconds</span>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n" + "\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                            15px;\">STARTUPTN </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\"\r\n"
						+ "                            width=\"30\" height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(email);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - TANFUND Password Update");

				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendTanseedMail(String sender, long userid, String startupname, String startupemail) {
		final String methodName = "sendTanseedMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(startupemail)
				.type("Sumbitted").userid(userid).build();
		try {
			MimeMessage message = null;
			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			if (sender.equalsIgnoreCase("scst")) {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text-author {\r\n"
						+ "            bordeR: 1px solid rgba(0, 0, 0, .05);\r\n" + "            max-width: 50%;\r\n"
						+ "            margin: 0 auto;\r\n" + "            padding: 0.5em;\r\n" + "        }\r\n"
						+ "\r\n" + "        .text {\r\n" + "            font-size: 10px;\r\n"
						+ "            color: #143060;\r\n" + "            text-align: center;\r\n" + "        }\r\n"
						+ "\r\n" + "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 50%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "\r\n" + "            <div\r\n"
						+ "                style=\"width: 75%; height: 15%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;font-weight: bold;margin-bottom: 15px;\">Hi "
						+ startupname + ",\r\n" + "                </div>\r\n"
						+ "                <div style=\"text-align: center;font-size: 12px;padding: 10px;\">Thank you for applying to <b>TANSEED\r\n"
						+ "                        6.0</b>\"\r\n"
						+ "                    <br>Your application has been succesfully submitted\r\n"
						+ "                </div>\r\n" + "            </div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 16px; margin-top: 20px; padding: 10px;\">\r\n"
						+ "                For any support feel free to reach us at <b>tanseed@startuptn.in</b> or call us at <b>155343</b></div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                        15px;\">STARTUPTN\r\n" + "                        </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\"\r\n"
						+ "                            width=\"30\" height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All\r\n"
						+ "                    rights reserved.</span>\r\n" + "            </div> <br><br>\r\n"
						+ "        </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(startupemail);
				helper.setFrom(scstUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - SCSTFUND Appication Submitted");

				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text-author {\r\n"
						+ "            bordeR: 1px solid rgba(0, 0, 0, .05);\r\n" + "            max-width: 50%;\r\n"
						+ "            margin: 0 auto;\r\n" + "            padding: 0.5em;\r\n" + "        }\r\n"
						+ "\r\n" + "        .text {\r\n" + "            font-size: 10px;\r\n"
						+ "            color: #143060;\r\n" + "            text-align: center;\r\n" + "        }\r\n"
						+ "\r\n" + "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 50%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "\r\n" + "            <div\r\n"
						+ "                style=\"width: 75%; height: 15%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;font-weight: bold;margin-bottom: 15px;\">Hi "
						+ startupname + ",\r\n" + "                </div>\r\n"
						+ "                <div style=\"text-align: center;font-size: 12px;padding: 10px;\">Thank you for applying to <b>TANSEED\r\n"
						+ "                        6.0</b>\"\r\n"
						+ "                    <br>Your application has been succesfully submitted\r\n"
						+ "                </div>\r\n" + "            </div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 16px; margin-top: 20px; padding: 10px;\">\r\n"
						+ "                For any support feel free to reach us at <b>tanseed@startuptn.in</b> or call us at <b>155343</b></div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                        15px;\">STARTUPTN\r\n" + "                        </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\"\r\n"
						+ "                            width=\"30\" height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All\r\n"
						+ "                    rights reserved.</span>\r\n" + "            </div> <br><br>\r\n"
						+ "        </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(startupemail);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - TANSEED Appication Submitted");
				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);

		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendErrorMailToAdmin(String sender, String errorCode, String errorMessage) {
		final String methodName = "sendErrorMailToAdmin";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now())
				.sentto(errorReceipients).type("Exception").build();
		try {
			MimeMessage message = null;
			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			if (sender.equalsIgnoreCase("scst")) {
				String htmlTemplate = "<html><head></head><body><div>Hi Team,<br><br>Exception occured on TANFUND Portal.<br>Error Code: "
						+ errorCode + "<br>Error Message: " + errorMessage
						+ "<br> Please look in to this ASAP! <br><br>Regards,<br>Administrator,<br>Amizhth Techno Solutions.";
				helper.setTo(errorReceipients);
				helper.setFrom(scstUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - SCST FUND Exception");

				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				String htmlTemplate = "<html><head></head><body><div>Hi Team,<br><br>Exception occured on TANFUND Portal.<br>Error Code: "
						+ errorCode + "<br>Error Message: " + errorMessage
						+ "<br> Please look in to this ASAP! <br><br>Regards,<br>Administrator,<br>Amizhth Techno Solutions.";
				helper.setTo(errorReceipients);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - TANFUND Exception");

				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);

		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void partnerMail(String sender, Long id, String partnerEmail, String partName, String startupEmail,
			String startupName) {
		final String methodName = "sendMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(partnerEmail)
				.type("").userid(id).build();
		try {
			MimeMessage message = null;
			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			if (sender.equalsIgnoreCase("scst")) {
				String htmlTemplate = "";
				helper.setTo(partnerEmail);
				helper.setFrom(scstUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - SCSTFUND");
				scstMailSender.send(message);
			} else {
				String htmlTemplate = "";
				helper.setTo(partnerEmail);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - TANFUND");
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void requestStartupAddlInfoMail(String sender, Long partnerId, String partnerName, String startupName,
			String startupEmail, String comments) {
		final String methodName = "requestStartupAddlInfoMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(startupEmail)
				.type("RequestAdditionalInfo").userid(partnerId).build();
		try {
			MimeMessage message = null;
			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			if (sender.equalsIgnoreCase("scst")) {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text-author {\r\n"
						+ "            bordeR: 1px solid rgba(0, 0, 0, .05);\r\n" + "            max-width: 40%;\r\n"
						+ "            margin: 0 auto;\r\n" + "            padding: 0.5em;\r\n" + "        }\r\n"
						+ "\r\n" + "        .text {\r\n" + "            font-size: 10px;\r\n"
						+ "            color: #000000;\r\n" + "            text-align: center;\r\n" + "        }\r\n"
						+ "\r\n" + "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "\r\n" + "            <div class=\"text\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\"> Dear <b>\r\n"
						+ startupName + "</b> ,<br> " + partnerName + "\r\n"
						+ "Investor has requested for additional Information.<br><br> Please check\r\n"
						+ "                    and attach requested information in the TANFUND portal.</div>\r\n"
						+ "                <div class=\"text-author\">\r\n" + "                    <h1>" + comments
						+ "</h1>\r\n" + "                </div>\r\n" + "            </div>\r\n"
						+ "            <div style=\"text-align:center; padding-top:10px;\"><a href=\"https://tanfund.in/#/sign-in\" class=\"btn\r\n"
						+ "            btn-primary\">Login</a></div>\r\n" + "\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                        15px;\">STARTUPTN\r\n" + "                        </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\"\r\n"
						+ "                            width=\"30\" height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n" + "\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";

				helper.setTo(startupEmail);
				helper.setFrom(scstUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - SCSTFUND Additional Information Request");
				scstMailSender.send(message);
			} else {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text-author {\r\n"
						+ "            bordeR: 1px solid rgba(0, 0, 0, .05);\r\n" + "            max-width: 40%;\r\n"
						+ "            margin: 0 auto;\r\n" + "            padding: 0.5em;\r\n" + "        }\r\n"
						+ "\r\n" + "        .text {\r\n" + "            font-size: 10px;\r\n"
						+ "            color: #000000;\r\n" + "            text-align: center;\r\n" + "        }\r\n"
						+ "\r\n" + "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "\r\n" + "            <div class=\"text\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\"> Dear <b>\r\n"
						+ startupName + "</b> ,<br> " + partnerName + "\r\n"
						+ "Investor has requested for additional Information.<br><br> Please check\r\n"
						+ "                    and attach requested information in the TANFUND portal.</div>\r\n"
						+ "                <div class=\"text-author\">\r\n" + "                    <h1>" + comments
						+ "</h1>\r\n" + "                </div>\r\n" + "            </div>\r\n"
						+ "            <div style=\"text-align:center; padding-top:10px;\"><a href=\"https://tanfund.in/#/sign-in\" class=\"btn\r\n"
						+ "            btn-primary\">Login</a></div>\r\n" + "\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                        15px;\">STARTUPTN\r\n" + "                        </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\"\r\n"
						+ "                            width=\"30\" height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n" + "\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";

				helper.setTo(startupEmail);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - TANFUND Additional Information Request");
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void submitAddlInfoMail(String sender, long startupId, String startupName, String partnerName,
			String partnerEmail) {
		final String methodName = "submitAddlInfoMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(partnerEmail)
				.type("SubmitAdditionalInfo").userid(startupId).build();
		try {
			MimeMessage message = null;
			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			if (sender.equalsIgnoreCase("scst")) {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text {\r\n"
						+ "            font-size: 10px;\r\n" + "            color: #000000;\r\n"
						+ "            text-align: center;\r\n" + "        }\r\n" + "\r\n"
						+ "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "\r\n" + "            <div class=\"text\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\"> <b>Dear \r\n"
						+ partnerName + "</b> ,<br>" + startupName + "\r\n"
						+ "                    , has submitted additional information in the TANFUND portal.<br><br>Please\r\n"
						+ "                    verify.\r\n" + "                </div>\r\n" + "            </div>\r\n"
						+ "            <div style=\"text-align:center; padding-top:30px;\"><a href=\"https://tanfund.in/#/sign-in\" class=\"btn\r\n"
						+ "            btn-primary\">Login</a></div>\r\n" + "\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                        15px;\">STARTUPTN\r\n" + "                        </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\"\r\n"
						+ "                            width=\"30\" height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n" + "\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";

				helper.setTo(partnerEmail);
				helper.setFrom(scstUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - SCSTFUND Additional Information Recieved From Startup");
				scstMailSender.send(message);
			} else {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text {\r\n"
						+ "            font-size: 10px;\r\n" + "            color: #000000;\r\n"
						+ "            text-align: center;\r\n" + "        }\r\n" + "\r\n"
						+ "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "\r\n" + "            <div class=\"text\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\"> <b>Dear \r\n"
						+ partnerName + "</b> ,<br>" + startupName + "\r\n"
						+ "                    , has submitted additional information in the TANFUND portal.<br><br>Please\r\n"
						+ "                    verify.\r\n" + "                </div>\r\n" + "            </div>\r\n"
						+ "            <div style=\"text-align:center; padding-top:30px;\"><a href=\"https://tanfund.in/#/sign-in\" class=\"btn\r\n"
						+ "            btn-primary\">Login</a></div>\r\n" + "\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                        15px;\">STARTUPTN\r\n" + "                        </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\"\r\n"
						+ "                            width=\"30\" height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n" + "\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";

				helper.setTo(partnerEmail);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - TANFUND Additional Information Recieved From Startup");
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);

		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendStartupAppSubmitMail(String sender, Long id, String startupName, String email) {
		final String methodName = "sendStartupAppSubmitMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("ApplicationSubmit").userid(id).build();
		try {
			MimeMessage message = null;
			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			if (sender.equalsIgnoreCase("scst")) {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text {\r\n"
						+ "            font-size: 10px;\r\n" + "            color: #000000;\r\n"
						+ "            text-align: center;\r\n" + "        }\r\n" + "\r\n"
						+ "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "\r\n" + "            <div class=\"text\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\"> \r\n"
						+ "                    Dear <b>" + startupName + "</b> ,<br>\r\n"
						+ "                    <div style=\"margin-top: 5px;\">Your Application Form has been submitted\r\n"
						+ "                    successfully.</div>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"text-align:center; padding-top:30px;\"><a href=\"https://tanfund.in/#/sign-in\" class=\"btn\r\n"
						+ "            btn-primary\">Login</a></div>\r\n" + "\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                        15px;\">STARTUPTN\r\n" + "                        </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\"\r\n"
						+ "                            width=\"30\" height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n" + "\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(email);
				helper.setFrom(scstUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - SCSTFUND Application Submitted");

				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text {\r\n"
						+ "            font-size: 10px;\r\n" + "            color: #000000;\r\n"
						+ "            text-align: center;\r\n" + "        }\r\n" + "\r\n"
						+ "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "\r\n" + "            <div class=\"text\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\"> \r\n"
						+ "                    Dear <b>" + startupName + "</b> ,<br>\r\n"
						+ "                    <div style=\"margin-top: 5px;\">Your Application Form has been submitted\r\n"
						+ "                    successfully.</div>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"text-align:center; padding-top:30px;\"><a href=\"https://tanfund.in/#/sign-in\" class=\"btn\r\n"
						+ "            btn-primary\">Login</a></div>\r\n" + "\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                        15px;\">STARTUPTN\r\n" + "                        </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\"\r\n"
						+ "                            width=\"30\" height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n" + "\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(email);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - TANFUND Application Submitted");

				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendStartupProgressEmail(String sender, List<HashMap<String, Object>> StartupsList) {
		final String methodName = "sendStartupProgressEmail";
		try {
			MimeMessage message = null;
			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			int count = 1;
			for (HashMap<String, Object> StartupMap : StartupsList) {

				boolean isDivisibleBy50 = count % 50 == 0;
				if (isDivisibleBy50) {
					logger.info("Thread Sleep Start");
					Thread.sleep(1000);
					logger.info("Thread Sleep End");
				}
				EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now())
						.sentto(StartupMap.get("email").toString()).type("OverallProgress")
						.userid(Long.valueOf(StartupMap.get("id").toString())).build();

				try {
					if (sender.equalsIgnoreCase("scst")) {
						String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
								+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
								+ "    <title>Startup Progress</title></head>" + "\r\n"
								+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
								+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
								+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
								+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
								+ "        <span>\r\n"
								+ "            <img style=\"height: 120px;width: 60%;margin-left: 20%;display: flex;\"\r\n"
								+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
								+ "        </span>\r\n" + "        <div\r\n"
								+ "            style=\"width: 60%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
								+ "            <div style=\"padding-top: 3%;font-size: 14px;font-weight: bold;margin-bottom: 15px;\">Hi "
								+ StartupMap.get("username").toString() + ",</div>\r\n"
								+ "            <div style=\"text-align: center;font-size: 12px;padding: 10px;\">\r\n"
								+ "                  <span>Your TANFUND journey is almost there! </span><span>  </span>"
								+ "            </div>\r\n"
								+ "            <div style=\"font-size: 15px;padding-top: 15px;\">\r\n"
								+ "                Let's hit 100%—finalize your profile now for the ultimate startup showcase.";

						htmlTemplate = htmlTemplate
								+ "<div style=\"padding:20px 145px 0px 145px;\"><div style=\"color: #000!important; background-color: #bdd9fe!important; box-sizing: inherit; border-radius: 15px !important; height:23px;\">"
								+ "    <div style=\"padding: 0.01em 16px; box-sizing: inherit; text-align: center!important; color: #fff!important; background-color: #292E70!important; display: block; border-radius: 15px !important; width:"
								+ StartupMap.get("progress").toString() + "%\">" + StartupMap.get("progress").toString()
								+ "%</div>\r\n" + "  </div></div><br>";

						htmlTemplate = htmlTemplate
								+ "<div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
								+ "                Please feel free to contact us in case of any queries </div>\r\n"
								+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
								+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
								+ "            </div>\r\n"
								+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
								+ "            <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
								+ "                <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
								+ "                    Best Regards, </div>\r\n"
								+ "                <div style=\"padding-top: 3px;\">\r\n"
								+ "                    <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
								+ "                    </span>\r\n"
								+ "                    <span style=\"color: #292E70; font-size: 13px;\">\r\n"
								+ "                        team </span>\r\n" + "                </div>\r\n"
								+ "            </div>\r\n" + "            <div style=\"text-align: right;\">\r\n"
								+ "                <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
								+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
								+ "                        height=\"30\" /></a>\r\n"
								+ "                <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
								+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
								+ "                        height=\"30\" /></a>\r\n"
								+ "                <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
								+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
								+ "                        height=\"30\" /></a>\r\n"
								+ "                <a style=\"padding-right: 50px;\"\r\n"
								+ "                    href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
								+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
								+ "                        height=\"30\" /></a>\r\n" + "            </div>\r\n"
								+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
								+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
								+ "                    reserved.</span>\r\n" + "            </div>\r\n"
								+ "        </div>\r\n" + "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n"
								+ "\r\n" + "</html>";

						helper.setSubject("StartupTN - SCSTFUND Application Progress");
						helper.setFrom(scstUsername);
						helper.setTo(StartupMap.get("email").toString());
						helper.setText(htmlTemplate, true);

						if (scstCC != null && !scstCC.isEmpty()) {
							helper.setCc(scstCC);
						}
						scstMailSender.send(message);
					} else {
						String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
								+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
								+ "    <title>Startup Progress</title></head>" + "\r\n"
								+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
								+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
								+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
								+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
								+ "        <span>\r\n"
								+ "            <img style=\"height: 120px;width: 60%;margin-left: 20%;display: flex;\"\r\n"
								+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
								+ "        </span>\r\n" + "        <div\r\n"
								+ "            style=\"width: 60%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
								+ "            <div style=\"padding-top: 3%;font-size: 14px;font-weight: bold;margin-bottom: 15px;\">Hi "
								+ StartupMap.get("username").toString() + ",</div>\r\n"
								+ "            <div style=\"text-align: center;font-size: 12px;padding: 10px;\">\r\n"
								+ "                  <span>Your TANFUND journey is almost there! </span><span>  </span>"
								+ "            </div>\r\n"
								+ "            <div style=\"font-size: 15px;padding-top: 15px;\">\r\n"
								+ "                Let's hit 100%—finalize your profile now for the ultimate startup showcase.";

						htmlTemplate = htmlTemplate
								+ "<div style=\"padding:20px 145px 0px 145px;\"><div style=\"color: #000!important; background-color: #bdd9fe!important; box-sizing: inherit; border-radius: 15px !important; height:23px;\">"
								+ "    <div style=\"padding: 0.01em 16px; box-sizing: inherit; text-align: center!important; color: #fff!important; background-color: #292E70!important; display: block; border-radius: 15px !important; width:"
								+ StartupMap.get("progress").toString() + "%\">" + StartupMap.get("progress").toString()
								+ "%</div>\r\n" + "  </div></div><br>";

						htmlTemplate = htmlTemplate
								+ "<div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
								+ "                Please feel free to contact us in case of any queries </div>\r\n"
								+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
								+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
								+ "            </div>\r\n"
								+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
								+ "            <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
								+ "                <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
								+ "                    Best Regards, </div>\r\n"
								+ "                <div style=\"padding-top: 3px;\">\r\n"
								+ "                    <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
								+ "                    </span>\r\n"
								+ "                    <span style=\"color: #292E70; font-size: 13px;\">\r\n"
								+ "                        team </span>\r\n" + "                </div>\r\n"
								+ "            </div>\r\n" + "            <div style=\"text-align: right;\">\r\n"
								+ "                <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
								+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
								+ "                        height=\"30\" /></a>\r\n"
								+ "                <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
								+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
								+ "                        height=\"30\" /></a>\r\n"
								+ "                <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
								+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
								+ "                        height=\"30\" /></a>\r\n"
								+ "                <a style=\"padding-right: 50px;\"\r\n"
								+ "                    href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
								+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
								+ "                        height=\"30\" /></a>\r\n" + "            </div>\r\n"
								+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
								+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
								+ "                    reserved.</span>\r\n" + "            </div>\r\n"
								+ "        </div>\r\n" + "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n"
								+ "\r\n" + "</html>";

						helper.setSubject("StartupTN - TANFUND Application Progress");
						helper.setFrom(tanfundUsername);
						helper.setTo(StartupMap.get("email").toString());
						helper.setText(htmlTemplate, true);

						if (tanfundCC != null && !tanfundCC.isEmpty()) {
							helper.setCc(tanfundCC);
						}
						tanfundMailSender.send(message);
					}
					count = count + 1;
					emaillog.setStatus(true);
					emaillog.setMessage("Email Sent");
					emailLogRepository.save(emaillog);
				} catch (Exception e) {
					logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
					emaillog.setStatus(false);
					emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
					emailLogRepository.save(emaillog);
				}
			}
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
		}
	}

	@Async
	public void sendExcelExportEmail(String sender, String users, XSSFWorkbook workbooks, List<String> email) {
		logger.info("sendExcelExportEmail :: Sending Mail");
		String methodName = "sendExcelExportEmail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now())
				.sentto(email.toString()).type("sendExcelExportEmail").userid(0).build();
		emailLogRepository.save(emaillog);
		FileOutputStream fileOut = null;
		try {
			MimeMessage message = null;
			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			if (sender.equalsIgnoreCase("scst")) {
				String Subject = "StartupTN SCSTFUND " + users;
				helper.setSubject(Subject);
				helper.setFrom(scstUsername);

				Multipart multipart = new MimeMultipart();

				BodyPart htmlBodyPart = new MimeBodyPart();
				String htmlContent = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text {\r\n"
						+ "            font-size: 10px;\r\n" + "            color: #000000;\r\n"
						+ "            text-align: center;\r\n" + "        }\r\n" + "\r\n"
						+ "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n"
						+ "        <div style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius:\r\n"
						+ "                12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div class=\"text\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\">\r\n"
						+ "                    Hi <b> Admin</b>,<br>\r\n"
						+ "                    <div style=\"margin-top: 5px;\">Please find the attached document of "
						+ users + " List.</div>\r\n" + "                </div>\r\n" + "            </div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                                15px;\">STARTUPTN </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\"\r\n"
						+ "                            width=\"30\" height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				htmlBodyPart.setContent(htmlContent, "text/html");

				multipart.addBodyPart(htmlBodyPart);

				String fileName = "";
				if (users.equalsIgnoreCase("Startups")) {
					fileName = "SCSTFUND_Startups.xlsx";
				} else if (users.equalsIgnoreCase("Investors")) {
					fileName = "SCSTFUND_Investors.xlsx";
				} else if (users.equalsIgnoreCase("Juries")) {
					fileName = "SCSTFUND_Juries.xlsx";
				} else if (users.equalsIgnoreCase("Tanseed_Pervious")) {
					fileName = "TANSEED_Pervious.xlsx";
				} else if (users.equalsIgnoreCase("Tanseed_Current_Startups")) {
					fileName = "Tanseed_Current_Startups.xlsx";
				}
				logger.info("fileName :: " + fileName);
				fileOut = new FileOutputStream(fileName);
				workbooks.write(fileOut);

				// Add attachment
				MimeBodyPart attachmentBodyPart = new MimeBodyPart();
				DataSource source = new FileDataSource(fileName);
				attachmentBodyPart.setDataHandler(new DataHandler(source));
				attachmentBodyPart.setFileName(fileName);
				multipart.addBodyPart(attachmentBodyPart);

				message.setContent(multipart);

				if (email != null && email.size() > 0) {
					String[] emailArr = new String[email.size()];
					emailArr = email.toArray(emailArr);
					helper.setTo(emailArr);
				}
				scstMailSender.send(message);
			} else {
				String Subject = "StartupTN TANFUND " + users;
				helper.setSubject(Subject);
				helper.setFrom(tanfundUsername);

				Multipart multipart = new MimeMultipart();

				BodyPart htmlBodyPart = new MimeBodyPart();
				String htmlContent = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text {\r\n"
						+ "            font-size: 10px;\r\n" + "            color: #000000;\r\n"
						+ "            text-align: center;\r\n" + "        }\r\n" + "\r\n"
						+ "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n"
						+ "        <div style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius:\r\n"
						+ "                12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div class=\"text\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\">\r\n"
						+ "                    Hi <b> Admin</b>,<br>\r\n"
						+ "                    <div style=\"margin-top: 5px;\">Please find the attached document of "
						+ users + " List.</div>\r\n" + "                </div>\r\n" + "            </div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                                15px;\">STARTUPTN </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\"\r\n"
						+ "                            width=\"30\" height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				htmlBodyPart.setContent(htmlContent, "text/html");

				multipart.addBodyPart(htmlBodyPart);

				String fileName = "";
				if (users.equalsIgnoreCase("Startups")) {
					fileName = "TANFUND_Startups.xlsx";
				} else if (users.equalsIgnoreCase("Investors")) {
					fileName = "TANFUND_Investors.xlsx";
				} else if (users.equalsIgnoreCase("Juries")) {
					fileName = "TANFUND_Juries.xlsx";
				} else if (users.equalsIgnoreCase("Tanseed_Pervious")) {
					fileName = "Tanseed_Pervious.xlsx";
				}else if (users.equalsIgnoreCase("Tanseed_Current_Startups")) {
					fileName = "Tanseed_Current_Startups.xlsx";
				}
				logger.info("fileName :: " + fileName);
				fileOut = new FileOutputStream(fileName);
				workbooks.write(fileOut);

				// Add attachment
				MimeBodyPart attachmentBodyPart = new MimeBodyPart();
				DataSource source = new FileDataSource(fileName);
				attachmentBodyPart.setDataHandler(new DataHandler(source));
				attachmentBodyPart.setFileName(fileName);
				multipart.addBodyPart(attachmentBodyPart);

				message.setContent(multipart);

				if (email != null && email.size() > 0) {
					String[] emailArr = new String[email.size()];
					emailArr = email.toArray(emailArr);
					helper.setTo(emailArr);
				}
				tanfundMailSender.send(message);
				emaillog.setStatus(true);
				emaillog.setMessage("Email Sent");
				emailLogRepository.save(emaillog);
			}
		} catch (Exception e) {
			logger.error("Exception in :: " + methodName + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		} finally {
			if (fileOut != null) {
				try {
					fileOut.close();
				} catch (IOException e) {
					logger.error("Exception in :: " + methodName + e.getMessage());
				}
			}
			if (workbooks != null) {
				try {
					workbooks.close();
				} catch (IOException e) {
					logger.error("Exception in :: " + methodName + e.getMessage());
				}
			}
		}
	}

	@Async
	public void sendLoginMail(String sender, long userid, String name, String role, String email, String userName,
			String otp) {
		final String methodName = "sendLoginMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("Login").userid(userid).build();
		try {
			MimeMessage message = null;

			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}

			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			if (sender.equalsIgnoreCase("scst")) {
				// message = scstMailSender.createMimeMessage();

				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title>Register OTP</title>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div style=\"padding-top: 3%;font-size: 14px;font-weight: bold;margin-bottom: 15px;\">Hi "
						+ userName + ",</div>\r\n"
						+ "            <div style=\"text-align: center;font-size: 12px;padding: 10px;\"><span>You\r\n"
						+ "                    have been successfully registered as</span><span>\r\n"
						+ "                </span><span style=\"font-family: Arial Black;\">" + role + "</span>\r\n"
						+ "                for <span style=\"color: #253B80;\">StartupTN\r\n"
						+ "                </span><span style=\"font-family: Arial Black;color: #253B80;\">TANFUND,\r\n"
						+ "                </span><br>below\r\n" + "                are your credentials."
						+ "            </div>\r\n"
						+ "            <div style=\"font-size: 15px;padding-top: 15px;\">\r\n"
						+ "                Your Password :</div>\r\n"
						+ "            <div style=\"padding-top: 20px;\">\r\n"
						+ "                <span style=\"color: #0071ED; font-size: 24px; font-weight: 600;\">\r\n"
						+ "                    " + otp + " </span>\r\n </div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                    Best Regards, </div>\r\n"
						+ "                <div style=\"padding-top: 3px;\">\r\n"
						+ "                    <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
						+ "                    </span>\r\n"
						+ "                    <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                        team </span>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 50px;\"\r\n"
						+ "                    href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n" + "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(email);
				helper.setFrom(scstUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - SCSTFUND Login Credentials");

				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				// message = tanfundMailSender.createMimeMessage();

				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title>Register OTP</title>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div style=\"padding-top: 3%;font-size: 14px;font-weight: bold;margin-bottom: 15px;\">Hi "
						+ userName + ",</div>\r\n"
						+ "            <div style=\"text-align: center;font-size: 12px;padding: 10px;\"><span>You\r\n"
						+ "                    have been successfully registered as</span><span>\r\n"
						+ "                </span><span style=\"font-family: Arial Black;\">" + role + "</span>\r\n"
						+ "                for <span style=\"color: #253B80;\">StartupTN\r\n"
						+ "                </span><span style=\"font-family: Arial Black;color: #253B80;\">TANFUND,\r\n"
						+ "                </span><br>below\r\n" + "                are your credentials."
						+ "            </div>\r\n"
						+ "            <div style=\"font-size: 15px;padding-top: 15px;\">\r\n"
						+ "                Your Password :</div>\r\n"
						+ "            <div style=\"padding-top: 20px;\">\r\n"
						+ "                <span style=\"color: #0071ED; font-size: 24px; font-weight: 600;\">\r\n"
						+ "                    " + otp + " </span>\r\n </div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                    Best Regards, </div>\r\n"
						+ "                <div style=\"padding-top: 3px;\">\r\n"
						+ "                    <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
						+ "                    </span>\r\n"
						+ "                    <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                        team </span>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 50px;\"\r\n"
						+ "                    href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n" + "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(email);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - TANFUND Login Credentials");

				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendJuryLoginMail(String sender, long userid, String name, String role, String email, String userName,
			String password) {
		final String methodName = "sendJuryLoginMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("Login").userid(userid).build();
		try {
			MimeMessage message = null;

			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}

			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			if (sender.equalsIgnoreCase("scst")) {
				// message = scstMailSender.createMimeMessage();

				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title>Register OTP</title>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div style=\"padding-top: 3%;font-size: 14px;font-weight: bold;margin-bottom: 15px;\">Hi "
						+ userName + ",</div>\r\n"
						+ "            <div style=\"text-align: center;font-size: 12px;padding: 10px;\"><span>You\r\n"
						+ "                    have been successfully registered as</span><span>\r\n"
						+ "                </span><span style=\"font-family: Arial Black;\">" + role + "</span>\r\n"
						+ "                for <span style=\"color: #253B80;\">StartupTN\r\n"
						+ "                </span><span style=\"font-family: Arial Black;color: #253B80;\">TANFUND,\r\n"
						+ "                </span><br>below\r\n" + "                are your credentials."
						+ "            </div>\r\n"
						+ "            <div style=\"font-size: 15px;padding-top: 15px;\">\r\n"
						+ "                Your Password :</div>\r\n"
						+ "            <div style=\"padding-top: 20px;\">\r\n"
						+ "                <span style=\"color: #0071ED; font-size: 24px; font-weight: 600;\">\r\n"
						+ "                    " + password + " </span>\r\n </div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                    Best Regards, </div>\r\n"
						+ "                <div style=\"padding-top: 3px;\">\r\n"
						+ "                    <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
						+ "                    </span>\r\n"
						+ "                    <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                        team </span>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 50px;\"\r\n"
						+ "                    href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n" + "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(email);
				helper.setFrom(scstUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - SCSTFUND Login Credentials");

				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				// message = tanfundMailSender.createMimeMessage();

				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title>Register OTP</title>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div style=\"padding-top: 3%;font-size: 14px;font-weight: bold;margin-bottom: 15px;\">Hi "
						+ userName + ",</div>\r\n"
						+ "            <div style=\"text-align: center;font-size: 12px;padding: 10px;\"><span>You\r\n"
						+ "                    have been successfully registered as</span><span>\r\n"
						+ "                </span><span style=\"font-family: Arial Black;\">" + role + "</span>\r\n"
						+ "                for <span style=\"color: #253B80;\">StartupTN\r\n"
						+ "                </span><span style=\"font-family: Arial Black;color: #253B80;\">TANFUND,\r\n"
						+ "                </span><br>below\r\n" + "                are your credentials."
						+ "            </div>\r\n"
						+ "            <div style=\"font-size: 15px;padding-top: 15px;\">\r\n"
						+ "                Your Password :</div>\r\n"
						+ "            <div style=\"padding-top: 20px;\">\r\n"
						+ "                <span style=\"color: #0071ED; font-size: 24px; font-weight: 600;\">\r\n"
						+ "                    " + password + " </span>\r\n </div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                    Best Regards, </div>\r\n"
						+ "                <div style=\"padding-top: 3px;\">\r\n"
						+ "                    <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
						+ "                    </span>\r\n"
						+ "                    <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                        team </span>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 50px;\"\r\n"
						+ "                    href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n" + "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(email);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - TANFUND Login Credentials");

				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void appliactionSubmitMail(String sender, long userid, String name, String email) {
		final String methodName = "sendJuryLoginMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("Login").userid(userid).build();
		try {
			MimeMessage message = null;
			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			if (sender.equalsIgnoreCase("scst")) {
				// message = scstMailSender.createMimeMessage();

				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "	<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "	<title>Appliaction Submitted</title>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "	<div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "		<div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "				src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "		<span>\r\n"
						+ "			<img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "				src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "		</span>\r\n" + "		<div\r\n"
						+ "			style=\"width: 75%; height: 20%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "			<div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;font-weight: bold;\">\r\n"
						+ "				You have been associated to " + name + "</div>\r\n"
						+ "			<div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "					href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "			</div>\r\n"
						+ "			<hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "			<div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "				<div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "					Best Regards, </div>\r\n"
						+ "				<div style=\"padding-top: 3px;\">\r\n"
						+ "					<span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
						+ "					</span>\r\n"
						+ "					<span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "						team </span>\r\n" + "				</div>\r\n" + "			</div>\r\n"
						+ "			<div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "				<a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n"
						+ "				<a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n"
						+ "				<a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n"
						+ "				<a style=\"padding-right: 50px;\"\r\n"
						+ "					href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n" + "			</div>\r\n"
						+ "			<div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "				<span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "					reserved.</span>\r\n" + "			</div>\r\n" + "		</div> <br><br>\r\n"
						+ "	</div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(email);
				helper.setFrom(scstUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - SCSTFUND Application Submitted");

				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				// message = tanfundMailSender.createMimeMessage();

				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "	<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "	<title>Appliaction Submitted</title>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "	<div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "		<div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "				src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "		<span>\r\n"
						+ "			<img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "				src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "		</span>\r\n" + "		<div\r\n"
						+ "			style=\"width: 75%; height: 20%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "			<div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;font-weight: bold;\">\r\n"
						+ "				You have been associated to " + name + "</div>\r\n"
						+ "			<div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "					href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "			</div>\r\n"
						+ "			<hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "			<div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "				<div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "					Best Regards, </div>\r\n"
						+ "				<div style=\"padding-top: 3px;\">\r\n"
						+ "					<span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
						+ "					</span>\r\n"
						+ "					<span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "						team </span>\r\n" + "				</div>\r\n" + "			</div>\r\n"
						+ "			<div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "				<a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n"
						+ "				<a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n"
						+ "				<a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n"
						+ "				<a style=\"padding-right: 50px;\"\r\n"
						+ "					href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n" + "			</div>\r\n"
						+ "			<div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "				<span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "					reserved.</span>\r\n" + "			</div>\r\n" + "		</div> <br><br>\r\n"
						+ "	</div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(email);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - TANFUND Application Submitted");

				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void startupProgressMail(String sender, long userid, String status, String email, String name) {
		final String methodName = "startupProgressMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("Login").userid(userid).build();
		try {
			MimeMessage message = null;

			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}

			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			if (sender.equalsIgnoreCase("scst")) {
				// message = scstMailSender.createMimeMessage();

				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "	<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "	<title>Startup Application Status</title>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "	<div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "		<div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "				src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "		<span>\r\n"
						+ "			<img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "				src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "		</span>\r\n" + "		<div\r\n"
						+ "			style=\"width: 75%; height: 20%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "			<div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;font-weight: bold;\">\r\n"
						+ "				Dear " + name + ", <br>Your Appliaction has been " + status + ".</div> \r\n"
						+ "			<div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "					href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "			</div>\r\n"
						+ "			<hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "			<div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "				<div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "					Best Regards, </div>\r\n"
						+ "				<div style=\"padding-top: 3px;\">\r\n"
						+ "					<span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
						+ "					</span>\r\n"
						+ "					<span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "						team </span>\r\n" + "				</div>\r\n" + "			</div>\r\n"
						+ "			<div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "				<a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n"
						+ "				<a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n"
						+ "				<a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n"
						+ "				<a style=\"padding-right: 50px;\"\r\n"
						+ "					href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n" + "			</div>\r\n"
						+ "			<div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "				<span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "					reserved.</span>\r\n" + "			</div>\r\n" + "		</div> <br><br>\r\n"
						+ "	</div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(email);
				helper.setFrom(scstUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - SCSTFUND Application Status");

				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				// message = tanfundMailSender.createMimeMessage();

				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "	<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "	<title>Startup Appliaction Status</title>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "	<div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "		<div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "				src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "		<span>\r\n"
						+ "			<img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "				src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "		</span>\r\n" + "		<div\r\n"
						+ "			style=\"width: 75%; height: 20%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "			<div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;font-weight: bold;\">\r\n"
						+ "				Dear " + name + ", <br>Your Application has been " + status + ".</div>"
						+ "			<div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "					href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "			</div>\r\n"
						+ "			<hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "			<div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "				<div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "					Best Regards, </div>\r\n"
						+ "				<div style=\"padding-top: 3px;\">\r\n"
						+ "					<span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
						+ "					</span>\r\n"
						+ "					<span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "						team </span>\r\n" + "				</div>\r\n" + "			</div>\r\n"
						+ "			<div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "				<a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n"
						+ "				<a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n"
						+ "				<a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n"
						+ "				<a style=\"padding-right: 50px;\"\r\n"
						+ "					href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "						src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "						height=\"30\" /></a>\r\n" + "			</div>\r\n"
						+ "			<div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "				<span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "					reserved.</span>\r\n" + "			</div>\r\n" + "		</div> <br><br>\r\n"
						+ "	</div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(email);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - TANFUND Application Status");

				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendTanseedAssignedMail(String sender, long userid, String name, String email, String investorName) {
		final String methodName = "sendTanseedAssignedMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("TanseedAssigned").userid(userid).build();
		try {
			MimeMessage message = null;

			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}

			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			if (sender.equalsIgnoreCase("scst")) {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title>Register OTP</title>\r\n" + "    <style>\r\n" + "        .btn.btn-primary {\r\n"
						+ "            border-radius: 5px;\r\n" + "            padding: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            color: white;\r\n"
						+ "            text-decoration: none;\r\n" + "        }\r\n" + "    </style>\r\n"
						+ "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\">Dear <span style=\"font-weight: bold;\">"
						+ name + "</span>,<br><br>Greetings from StartupTN! <br></div>\r\n"
						+ "            <div style=\"text-align: center;font-size: 12px;padding: 10px;\"><span>This to inform you that your application has been assigned to our program management partner</span>\r\n"
						+ "                <span style=\"font-family: Arial Black;color: #253B80;\">'" + investorName
						+ "'"
						+ "                </span> for evaluation. You may track your application status at www.tanfund.in.</div>\r\n"
						+ "            <div style=\"text-align:center; padding:15px; text-decoration: none;\"><a href=\"https://tanfund.in/#/sign-in\"\r\n"
						+ "                    class=\"btn btn-primary\" style=\"text-decoration: none;\">Login</a></div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this,<br> you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                    Best Regards, </div>\r\n"
						+ "                <div style=\"padding-top: 3px;\">\r\n"
						+ "                    <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
						+ "                    </span>\r\n"
						+ "                    <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                        team </span>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 50px;\"\r\n"
						+ "                    href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n" + "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";

				helper.setTo(email);
				helper.setFrom(scstUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject(" SCST TANSEED 6.0 Application Status Update - Reg");

				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title>Register OTP</title>\r\n" + "    <style>\r\n" + "        .btn.btn-primary {\r\n"
						+ "            border-radius: 5px;\r\n" + "            padding: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            color: white;\r\n"
						+ "            text-decoration: none;\r\n" + "        }\r\n" + "    </style>\r\n"
						+ "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\">Dear <span style=\"font-weight: bold;\">"
						+ name + "</span>,<br><br>Greetings from StartupTN! <br></div>\r\n"
						+ "            <div style=\"text-align: center;font-size: 12px;padding: 10px;\"><span>This to inform you that your application has been assigned to our program management partner</span>\r\n"
						+ "                <span style=\"font-family: Arial Black;color: #253B80;\">'" + investorName
						+ "'"
						+ "                </span> for evaluation. You may track your application status at www.tanfund.in.</div>\r\n"
						+ "            <div style=\"text-align:center; padding:15px; text-decoration: none;\"><a href=\"https://tanfund.in/#/sign-in\"\r\n"
						+ "                    class=\"btn btn-primary\" style=\"text-decoration: none;\">Login</a></div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this,<br> you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                    Best Regards, </div>\r\n"
						+ "                <div style=\"padding-top: 3px;\">\r\n"
						+ "                    <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
						+ "                    </span>\r\n"
						+ "                    <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                        team </span>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n"
						+ "                <a style=\"padding-right: 50px;\"\r\n"
						+ "                    href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                        height=\"30\" /></a>\r\n" + "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";

				helper.setTo(email);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("TANSEED 6.0 Application Status Update - Reg");

				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}

			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendAdminCustomMail(long userid, String name, String email, String subject, String body) {
		final String methodName = "sendAdminCustomMail";
		logger.info("sendAdminCustomMail to " + email);
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("AdminCustomMail").userid(userid).build();
		try {
			MimeMessage message = tanfundMailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
					+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
					+ "    <title>Register OTP</title>\r\n" + "    <style>\r\n" + "        .btn.btn-primary {\r\n"
					+ "            border-radius: 5px;\r\n" + "            padding: 5px;\r\n"
					+ "            background: #17bebb;\r\n" + "            color: white;\r\n"
					+ "            text-decoration: none;\r\n" + "        }\r\n" + "    </style>\r\n" + "</head>\r\n"
					+ "\r\n" + "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
					+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
					+ "        <span>\r\n"
					+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
					+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
					+ "        </span>\r\n" + "        <div\r\n"
					+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
					+ "            <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\">Dear <span style=\"font-weight: bold;\">"
					+ name + "</span>,<br><br>Greetings from StartupTN! <br></div>\r\n"
					+ "            <div style=\"text-align: center;font-size: 12px;padding: 10px;\">" + body
					+ "</div>\r\n"
					+ "            <div style=\"text-align:center; padding:15px; text-decoration: none;\"><a href=\"https://tanfund.in/#/sign-in\"\r\n"
					+ "                    class=\"btn btn-primary\" style=\"text-decoration: none;\">Login</a></div>\r\n"
					+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
					+ "                Please feel free to contact us in case of any queries or if you didn't request this,<br> you can\r\n"
					+ "                ignore this or let us know</div>\r\n"
					+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
					+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
					+ "            </div>\r\n"
					+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
					+ "            <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
					+ "                <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
					+ "                    Best Regards, </div>\r\n"
					+ "                <div style=\"padding-top: 3px;\">\r\n"
					+ "                    <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
					+ "                    </span>\r\n"
					+ "                    <span style=\"color: #292E70; font-size: 13px;\">\r\n"
					+ "                        team </span>\r\n" + "                </div>\r\n"
					+ "            </div>\r\n" + "            <div style=\"text-align: right; padding-top: 15px;\">\r\n"
					+ "                <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
					+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
					+ "                        height=\"30\" /></a>\r\n"
					+ "                <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
					+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
					+ "                        height=\"30\" /></a>\r\n"
					+ "                <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
					+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
					+ "                        height=\"30\" /></a>\r\n"
					+ "                <a style=\"padding-right: 50px;\"\r\n"
					+ "                    href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
					+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
					+ "                        height=\"30\" /></a>\r\n" + "            </div>\r\n"
					+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
					+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
					+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
					+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";

			helper.setTo(email);
			helper.setFrom(tanfundUsername);
			helper.setText(htmlTemplate, true);
			helper.setSubject(subject);

			if (tanfundCC != null && !tanfundCC.isEmpty()) {
				helper.setCc(tanfundCC);
			}
			tanfundMailSender.send(message);

			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendZoomMeetingLink(String sender, long userid, String email, String subject, String meetLink) {
		final String methodName = "sendZoomMeetingLink";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("ZoomLink").userid(userid).build();
		try {
			MimeMessage message = null;

			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}

			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());
			String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
					+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
					+ "    <title>Register OTP</title>\r\n" + "    <style>\r\n" + "        .btn.btn-primary {\r\n"
					+ "            border-radius: 5px;\r\n" + "            padding: 5px;\r\n"
					+ "            background: #17bebb;\r\n" + "            color: white;\r\n"
					+ "            text-decoration: none;\r\n" + "        }\r\n" + "    </style>\r\n" + "</head>\r\n"
					+ "\r\n" + "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
					+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
					+ "        <span>\r\n"
					+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
					+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
					+ "        </span>\r\n" + "        <div\r\n"
					+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
					+ "            <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\">Dear User</span>,<br><br>Greetings from StartupTN! <br></div>\r\n"
					+ "            <div style=\"text-align: center;font-size: 12px;padding: 10px;\"><span>Join with our Zoom Meet</span>\r\n"
					+ "                <span style=\"font-family: Arial Black;color: #253B80;\">" + meetLink + ""
					+ "                </span></div>\r\n"
					+ "            <div style=\"text-align:center; padding:15px; text-decoration: none;\"><a href=\"https://tanfund.in/#/sign-in\"\r\n"
					+ "                    class=\"btn btn-primary\" style=\"text-decoration: none;\">Login</a></div>\r\n"
					+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
					+ "                Please feel free to contact us in case of any queries or if you didn't request this,<br> you can\r\n"
					+ "                ignore this or let us know</div>\r\n"
					+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
					+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
					+ "            </div>\r\n"
					+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
					+ "            <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
					+ "                <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
					+ "                    Best Regards, </div>\r\n"
					+ "                <div style=\"padding-top: 3px;\">\r\n"
					+ "                    <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left: 15px;\">STARTUPTN\r\n"
					+ "                    </span>\r\n"
					+ "                    <span style=\"color: #292E70; font-size: 13px;\">\r\n"
					+ "                        team </span>\r\n" + "                </div>\r\n"
					+ "            </div>\r\n" + "            <div style=\"text-align: right; padding-top: 15px;\">\r\n"
					+ "                <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
					+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
					+ "                        height=\"30\" /></a>\r\n"
					+ "                <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
					+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
					+ "                        height=\"30\" /></a>\r\n"
					+ "                <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
					+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
					+ "                        height=\"30\" /></a>\r\n"
					+ "                <a style=\"padding-right: 50px;\"\r\n"
					+ "                    href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
					+ "                        src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
					+ "                        height=\"30\" /></a>\r\n" + "            </div>\r\n"
					+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
					+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
					+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
					+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
			helper.setSubject(subject);
			helper.setText(htmlTemplate, true);
			if (email.contains(",")) {
				List<String> emailIds = Arrays.asList(email.split(","));
				helper.setTo(emailIds.toArray(String[]::new));
			} else {
				helper.setTo(email);
			}
			if (sender.equalsIgnoreCase("scst")) {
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

			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendInvestorConnectMail(Long userid, XSSFWorkbook workbooks, List<String> emailIdList) {
		final String methodName = "sendInvestorConnectMail";
		FileOutputStream fileOut = null;
		try {
			MimeMessage message = tanfundMailSender.createMimeMessage();

			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());
			String Subject = "StartupTN TANFUND Investor Connect";
			helper.setSubject(Subject);
			helper.setFrom(tanfundUsername);

			Multipart multipart = new MimeMultipart();

			BodyPart htmlBodyPart = new MimeBodyPart();
			String htmlContent = "<html>\r\n" + "\r\n" + "<head>\r\n"
					+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
					+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text {\r\n"
					+ "            font-size: 10px;\r\n" + "            color: #000000;\r\n"
					+ "            text-align: center;\r\n" + "        }\r\n" + "\r\n"
					+ "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
					+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
					+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
					+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
					+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
					+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
					+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
					+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
					+ "        <span>\r\n"
					+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
					+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
					+ "        </span>\r\n"
					+ "        <div style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius:\r\n"
					+ "                12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
					+ "            <div class=\"text\">\r\n"
					+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\">\r\n"
					+ "                    Dear <b> Investor</b>,<br>\r\n"
					+ "                    <div style=\"margin-top: 5px;\">Please find the attached document of Startups List Assigned to you by Admin. <br> Kindly Login to view more details.</div>\r\n"
					+ "                </div>\r\n" + "            </div>\r\n"
					+ "            <div style=\"text-align:center; padding:15px; text-decoration: none;\"><a href=\"https://tanfund.in/#/sign-in\"\r\n"
					+ "                    class=\"btn btn-primary\" style=\"text-decoration: none;\">Login</a></div>\r\n"
					+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
					+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
					+ "                ignore this or let us know</div>\r\n"
					+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
					+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
					+ "            </div>\r\n"
					+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
					+ "            <div>\r\n"
					+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
					+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
					+ "                        Best Regards, </div>\r\n"
					+ "                    <div style=\"padding-top: 3px;\">\r\n"
					+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
					+ "                                15px;\">STARTUPTN </span>\r\n"
					+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
					+ "                            team </span>\r\n" + "                    </div>\r\n"
					+ "                </div>\r\n"
					+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
					+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
					+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
					+ "                            height=\"30\" /></a>\r\n"
					+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
					+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\"\r\n"
					+ "                            width=\"30\" height=\"30\" /></a>\r\n"
					+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
					+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
					+ "                            height=\"30\" /></a>\r\n"
					+ "                    <a style=\"padding-right: 50px;\"\r\n"
					+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
					+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
					+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
					+ "            </div>\r\n" + "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
					+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
					+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
					+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
			htmlBodyPart.setContent(htmlContent, "text/html");

			multipart.addBodyPart(htmlBodyPart);

			String fileName = "TANFUND_InvestorConnect_Startups.xlsx";

			fileOut = new FileOutputStream(fileName);
			workbooks.write(fileOut);

			// Add attachment
			MimeBodyPart attachmentBodyPart = new MimeBodyPart();
			DataSource source = new FileDataSource(fileName);
			attachmentBodyPart.setDataHandler(new DataHandler(source));
			attachmentBodyPart.setFileName(fileName);
			multipart.addBodyPart(attachmentBodyPart);

			message.setContent(multipart);

			for (String email : emailIdList) {
				EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now())
						.sentto(email).type("InvestorConnect").userid(userid).build();
				try {
					helper.setTo(email);
					tanfundMailSender.send(message);

					emaillog.setStatus(true);
					emaillog.setMessage("Email Sent");
					emailLogRepository.save(emaillog);
				} catch (Exception e) {
					logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
					emaillog.setStatus(false);
					emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
					emailLogRepository.save(emaillog);
				}
			}

		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
		} finally {
			if (fileOut != null) {
				try {
					fileOut.close();
				} catch (IOException e) {
					logger.error("Exception in :: " + methodName + e.getMessage());
				}
			}
			if (workbooks != null) {
				try {
					workbooks.close();
				} catch (IOException e) {
					logger.error("Exception in :: " + methodName + e.getMessage());
				}
			}
		}
	}

	@Async
	public void sendTanseedMail(long startupid, String startupName, String foundName, String partnerName, String email,
			String partnerEmail) {
		final String methodName = "sendTanseedMail";

		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("TanseedMail").userid(startupid).build();

		try {
			MimeMessage message = tanfundMailSender.createMimeMessage();

			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());
			String Subject = "Update on your TANSEED 6.0 Application - Reg";
			helper.setSubject(Subject);
			helper.setFrom(tanfundUsername);

			BodyPart htmlBodyPart = new MimeBodyPart();
			String htmlContent = "<!DOCTYPE html>\n"
					+ "<html lang=\"en\" xmlns=\"http://www.w3.org/1999/xhtml\" xmlns:v=\"urn:schemas-microsoft-com:vml\" xmlns:o=\"urn:schemas-microsoft-com:office:office\">\n"
					+ "   <head>\n" + "      <meta charset=\"utf-8\">\n" + "      <!-- utf-8 works for most cases -->\n"
					+ "      <meta name=\"viewport\" content=\"width=device-width\">\n"
					+ "      <!-- Forcing initial-scale shouldn't be necessary -->\n"
					+ "      <meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\">\n"
					+ "      <!-- Use the latest (edge) version of IE rendering engine -->\n"
					+ "      <meta name=\"x-apple-disable-message-reformatting\">\n"
					+ "      <!-- Disable auto-scale in iOS 10 Mail entirely -->\n" + "      <title></title>\n"
					+ "      <!-- The title tag shows in email notifications, like Android 4.4. -->\n"
					+ "      <link href=\"https://fonts.googleapis.com/css?family=Poppins:200,300,400,500,600,700\" rel=\"stylesheet\">\n"
					+ "      <link rel=\"stylesheet\" href=\"https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css\">\n"
					+ "      <!-- CSS Reset : BEGIN -->\n" + "      <style>\n"
					+ "         /* What it does: Remove spaces around the email design added by some email clients. */\n"
					+ "         /* Beware: It can remove the padding / margin and add a background color to the compose a reply window. */\n"
					+ "         html,\n" + "         body {\n" + "         margin: 0 auto !important;\n"
					+ "         padding: 0 !important;\n" + "         height: 100% !important;\n"
					+ "         width: 100% !important;\n" + "         background: #f1f1f1;\n" + "         }\n"
					+ "         /* What it does: Stops email clients resizing small text. */\n" + "         * {\n"
					+ "         -ms-text-size-adjust: 100%;\n" + "         -webkit-text-size-adjust: 100%;\n"
					+ "         }\n" + "         /* What it does: Centers email on Android 4.4 */\n"
					+ "         div[style*=\"margin: 16px 0\"] {\n" + "         margin: 0 !important;\n"
					+ "         }\n"
					+ "         /* What it does: Stops Outlook from adding extra spacing to tables. */\n"
					+ "         table,\n" + "         td {\n" + "         mso-table-lspace: 0pt !important;\n"
					+ "         mso-table-rspace: 0pt !important;\n" + "         }\n"
					+ "         /* What it does: Fixes webkit padding issue. */\n" + "         table {\n"
					+ "         border-spacing: 0 !important;\n" + "         border-collapse: collapse !important;\n"
					+ "         table-layout: fixed !important;\n" + "         margin: 0 auto !important;\n"
					+ "         }\n"
					+ "         /* What it does: Uses a better rendering method when resizing images in IE. */\n"
					+ "         img {\n" + "         -ms-interpolation-mode:bicubic;\n" + "         }\n"
					+ "         /* What it does: Prevents Windows 10 Mail from underlining links despite inline CSS. Styles for underlined links should be inline. */\n"
					+ "         a {\n" + "         text-decoration: none;\n" + "         }\n"
					+ "         /* What it does: A work-around for email clients meddling in triggered links. */\n"
					+ "         *[x-apple-data-detectors],  /* iOS */\n" + "         .unstyle-auto-detected-links *,\n"
					+ "         .aBn {\n" + "         border-bottom: 0 !important;\n"
					+ "         cursor: default !important;\n" + "         color: inherit !important;\n"
					+ "         text-decoration: none !important;\n" + "         font-size: inherit !important;\n"
					+ "         font-family: inherit !important;\n" + "         font-weight: inherit !important;\n"
					+ "         line-height: inherit !important;\n" + "         }\n"
					+ "         /* What it does: Prevents Gmail from displaying a download button on large, non-linked images. */\n"
					+ "         .a6S {\n" + "         display: none !important;\n"
					+ "         opacity: 0.01 !important;\n" + "         }\n"
					+ "         /* What it does: Prevents Gmail from changing the text color in conversation threads. */\n"
					+ "         .im {\n" + "         color: inherit !important;\n" + "         }\n"
					+ "         /* If the above doesn't work, add a .g-img class to any image in question. */\n"
					+ "         img.g-img + div {\n" + "         display: none !important;\n" + "         }\n"
					+ "         /* What it does: Removes right gutter in Gmail iOS app: https://github.com/TedGoas/Cerberus/issues/89  */\n"
					+ "         /* Create one of these media queries for each additional viewport size you'd like to fix */\n"
					+ "         /* iPhone 4, 4S, 5, 5S, 5C, and 5SE */\n"
					+ "         @media only screen and (min-device-width: 320px) and (max-device-width: 374px) {\n"
					+ "         u ~ div .email-container {\n" + "         min-width: 320px !important;\n"
					+ "         }\n" + "         }\n" + "         /* iPhone 6, 6S, 7, 8, and X */\n"
					+ "         @media only screen and (min-device-width: 375px) and (max-device-width: 413px) {\n"
					+ "         u ~ div .email-container {\n" + "         min-width: 375px !important;\n"
					+ "         }\n" + "         }\n" + "         /* iPhone 6+, 7+, and 8+ */\n"
					+ "         @media only screen and (min-device-width: 414px) {\n"
					+ "         u ~ div .email-container {\n" + "         min-width: 414px !important;\n"
					+ "         }\n" + "         }\n" + "      </style>\n" + "      <!-- CSS Reset : END -->\n"
					+ "      <!-- Progressive Enhancements : BEGIN -->\n" + "      <style>\n" + "         .primary{\n"
					+ "         background: #17bebb;\n" + "         }\n" + "         .bg_white{\n"
					+ "         background: #ffffff;\n" + "         }\n" + "         .bg_light{\n"
					+ "         background: #f7fafa;\n" + "         }\n" + "         .bg_black{\n"
					+ "         background: #000000;\n" + "         }\n" + "         .bg_dark{\n"
					+ "         background: rgba(0,0,0,.8);\n" + "         }\n" + "         .email-section{\n"
					+ "         padding:2.5em;\n" + "         }\n" + "         /*BUTTON*/\n" + "         .btn{\n"
					+ "         padding: 10px 15px;\n" + "         align-items:center;\n" + "         }\n"
					+ "         .btn.btn-primary{\n" + "         border-radius: 5px;\n"
					+ "         background: #17bebb;\n" + "         color: #ffffff;\n" + "         }\n"
					+ "         .btn.btn-white{\n" + "         border-radius: 5px;\n"
					+ "         background: #ffffff;\n" + "         color: #000000;\n" + "         }\n"
					+ "         .btn.btn-white-outline{\n" + "         border-radius: 5px;\n"
					+ "         background: transparent;\n" + "         border: 1px solid #fff;\n"
					+ "         color: #fff;\n" + "         }\n" + "         .btn.btn-black-outline{\n"
					+ "         border-radius: 0px;\n" + "         background: transparent;\n"
					+ "         border: 2px solid #000;\n" + "         color: #000;\n" + "         font-weight: 700;\n"
					+ "         }\n" + "         .btn-custom{\n" + "         color: rgba(0,0,0,.3);\n"
					+ "         text-decoration: underline;\n" + "         }\n" + "         h1,h2,h3,h4,h5,h6{\n"
					+ "         font-family: 'Poppins', sans-serif;\n" + "         color: #000000;\n"
					+ "         margin-top: 0;\n" + "         font-weight: 400;\n" + "         }\n" + "         body{\n"
					+ "         font-family: 'Poppins', sans-serif;\n" + "         font-weight: 400;\n"
					+ "         font-size: 15px;\n" + "         line-height: 1.8;\n"
					+ "         color: rgba(0,0,0,.4);\n" + "         }\n" + "         a{\n"
					+ "         color: #17bebb;\n" + "         }\n" + "         table{\n" + "         }\n"
					+ "         /*LOGO*/\n" + "         .logo h1{\n" + "         margin: 0;\n" + "         }\n"
					+ "         .logo h1 a{\n" + "         color: #df204d;\n" + "         font-style: normal;\n"
					+ "         font-size: 25px;\n" + "         font-weight: 900;\n" + "         line-height: 65px;\n"
					+ "         font-family: Barlow Semi Condensed,sans-serif;\n" + "         }\n"
					+ "         /*HERO*/\n" + "         .hero{\n" + "         position: relative;\n"
					+ "         z-index: 0;\n" + "         }\n" + "         .hero .text{\n"
					+ "         color: rgba(0,0,0,.3);\n" + "         }\n" + "         .hero .text h2{\n"
					+ "         color: #000;\n" + "         font-size: 15px;\n" + "         margin-bottom: 0;\n"
					+ "         font-weight: 200;\n" + "         line-height: 1.4;\n" + "         }\n"
					+ "         .hero .text h3{\n" + "         font-size: 25px;\n" + "         font-weight: 300;\n"
					+ "         }\n" + "         .hero .text h2 span{\n" + "         font-weight: 600;\n"
					+ "         color: #000;\n" + "         }\n" + "         .text-author{\n"
					+ "         bordeR: 1px solid rgba(0,0,0,.05);\n" + "         max-width: 50%;\n"
					+ "         margin: 0 auto;\n" + "         padding: 2em;\n" + "         }\n"
					+ "         .text-author img{\n" + "         border-radius: 50%;\n"
					+ "         padding-bottom: 10px;\n" + "         }\n" + "         .text-author h3{\n"
					+ "         margin-bottom: 0;\n" + "         }\n" + "         ul.social{\n"
					+ "         padding: 0;\n" + "         }\n" + "         ul.social li{\n"
					+ "         display: inline-block;\n" + "         margin-right: 10px;\n" + "         }\n"
					+ "         /*FOOTER*/\n" + "         .footer{\n"
					+ "         border-top: 1px solid rgba(0,0,0,.05);\n" + "         color: rgba(0,0,0,.5);\n"
					+ "         }\n" + "         .footer .heading{\n" + "         color: #000;\n"
					+ "         font-size: 20px;\n" + "         }\n" + "         .footer ul{\n"
					+ "         margin: 0;\n" + "         padding: 0;\n" + "         }\n" + "         .footer ul li{\n"
					+ "         list-style: none;\n" + "         margin-bottom: 10px;\n" + "         }\n"
					+ "         .footer ul li a{\n" + "         color: rgba(0,0,0,1);\n" + "         }\n"
					+ "         @media screen and (max-width: 500px) {\n" + "         }\n" + "         .container {\n"
					+ "         display: flex;\n" + "         align-items: center;\n"
					+ "         justify-content: center\n" + "         }\n" + "         .image {\n"
					+ "         flex-basis: 11%\n" + "         }\n" + "         img {\n" + "         max-width:55%;\n"
					+ "         }\n" + "         .text {\n" + "         font-size: 10px;\n"
					+ "         color:#143060;\n" + "         text-align: left;\n" + "         }\n" + "      </style>\n"
					+ "   </head>\n"
					+ "   <body width=\"100%\" style=\"margin: 0; padding: 0 !important; mso-line-height-rule: exactly; background-color: #f1f1f1;\">\n"
					+ "      <center style=\"width: 100%; background-color: #f1f1f1;\">\n"
					+ "         <div style=\"display: none; font-size: 1px;max-height: 0px; max-width: 0px; opacity: 0; overflow: hidden; mso-hide: all; font-family: sans-serif;\">\n"
					+ "            &zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;\n"
					+ "         </div>\n"
					+ "         <div style=\"max-width: 600px; margin: 0 auto;\" class=\"email-container\">\n"
					+ "            <!-- BEGIN BODY -->\n"
					+ "            <table  role=\"presentation\" cellspacing=\"0\" cellpadding=\"0\" border=\"0\" width=\"100%\" style=\"margin: auto;\">\n"
					+ "               <tr>\n"
					+ "                  <td valign=\"top\" class=\"bg_white\" style=\"padding: 1em 2.5em 0 2.5em;\">\n"
					+ "                     <table align=\"center\" role=\"presentation\" border=\"0\" cellpadding=\"0\" cellspacing=\"0\" width=\"100%\">\n"
					+ "                        <tr>\n"
					+ "                           <td class=\"logo\" style=\"text-align: center;\">\n"
					+ "                              <h1><a href=\"https://startuptn.in/\"><img src='https://startuptn-public-files.s3.ap-south-1.amazonaws.com/startup-logo.png'></a></h1>\n"
					+ "                           </td>\n" + "                        </tr>\n"
					+ "                     </table>\n" + "                  </td>\n" + "               </tr>\n"
					+ "               <!-- end tr -->\n" + "               <tr>\n"
					+ "                  <td valign=\"middle\" class=\"hero bg_white\" style=\"padding: 2em 0 4em 0;\">\n"
					+ "                     <table role=\"presentation\" border=\"0\" cellpadding=\"0\" cellspacing=\"0\" width=\"100%\">\n"
					+ "                        <tr>\n"
					+ "                           <td style=\"padding: 0 2.5em; text-align: left; padding-bottom: 3em;\">\n"
					+ "                              <div class=\"text\">\n"
					+ "                                 <h2>Dear <span style=\"text-decoration:italic;\">" + startupName
					+ "</span>, <br><br>Greetings from <span style=\"text-decoration:italic;\">" + partnerName
					+ "</span>!<br><br>We regret to inform you that your startup application for TANSEED 6.0 was not shortlisted for the next round of evaluation. Nevertheless, we encourage you to apply for future editions of TANSEED, as this is not the end of the road."
					+ "<br><br>We will keep you posted with updates regarding the next edition of TANSEED.<br><br>We wish you all the best in your future endeavors.<br><br>"
					+ "Best regards,<br>" + partnerName + "</h2>\n" + "                              </div>\n"
					+ "                           </td>\n" + "                        </tr>\n"
					+ "                     </table>\n" + "                  </td>\n" + "               </tr>\n"
					+ "               <!-- end tr -->\n" + "               <!-- 1 Column Text + Button : END -->\n"
					+ "            </table>\n" + "         </div>\n" + "      </center>\n" + "   </body>\n" + "</html>";

			htmlBodyPart.setContent(htmlContent, "text/html");
			helper.setTo(email);
			helper.setCc(partnerEmail);
			tanfundMailSender.send(message);

			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendClarificationAndResponse(String sender, long startupId, String startupName, String email,
			String corporateName, String remarks, byte[] document, String documentName, String documentType) {
		final String methodName = "submitAddlInfoMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("SubmitAdditionalInfo").userid(startupId).build();
		try {
			MimeMessage message = null;
			if (sender.equalsIgnoreCase("Startup")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			Multipart multipart = new MimeMultipart();
			BodyPart htmlBodyPart = new MimeBodyPart();

			if (sender.equalsIgnoreCase("Startup")) {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text {\r\n"
						+ "            font-size: 10px;\r\n" + "            color: #000000;\r\n"
						+ "            text-align: center;\r\n" + "        }\r\n" + "\r\n"
						+ "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div class=\"text\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\"> <b>Dear\r\n"
						+ startupName + "</b> ,<br>'" + corporateName + "\r\n"
						+ "                    ' has requested below clarification. Kindly login and submit the\r\n"
						+ "                    response.<br><br>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"width: 500px; word-wrap: break-word; margin: 0 auto;\">\r\n"
						+ remarks + "\r\n" + "            </div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                        15px;\">STARTUPTN </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";

				htmlBodyPart.setContent(htmlTemplate, "text/html");
				multipart.addBodyPart(htmlBodyPart);

				helper.setTo(email);
				helper.setFrom(scstUsername);

				MimeBodyPart attachmentBodyPart = new MimeBodyPart();
				String outputPath = documentName;
				if (documentType.equalsIgnoreCase("pdf") || documentType.equalsIgnoreCase("docx")
						|| documentType.equalsIgnoreCase("doc") || documentType.equalsIgnoreCase("xlsx")) {
					// Pdf or Doc or Docx or xlsx
					byte[] pdfData = document;
					try (FileOutputStream fos = new FileOutputStream(outputPath)) {
						fos.write(pdfData);
						DataSource source = new FileDataSource(outputPath);
						attachmentBodyPart.setDataHandler(new DataHandler(source));
						attachmentBodyPart.setFileName(outputPath);
					} catch (Exception ex) {
						ex.printStackTrace();
					}
				} else if (documentType.equalsIgnoreCase("png") || documentType.equalsIgnoreCase("jpg")
						|| documentType.equalsIgnoreCase("jpeg")) {
					// png or jpg or jpeg
					BufferedImage img = ImageIO.read(new ByteArrayInputStream(document));
					ImageIO.write(img, documentType, new File(documentName));
					ByteArrayOutputStream baos = new ByteArrayOutputStream();
					ImageIO.write(img, documentType, baos);
					baos.flush();
					byte[] imageData = baos.toByteArray();
					DataSource dataSource = new ByteArrayDataSource(imageData, "image/" + documentType);
					attachmentBodyPart.setDataHandler(new DataHandler(dataSource));
					attachmentBodyPart.setFileName(documentName);
				} else if (documentType.equalsIgnoreCase("csv")) {
					// Csv
					String csvData = new String(document, StandardCharsets.UTF_8);
					try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {
						writer.write(csvData);
						DataSource source = new FileDataSource(outputPath);
						attachmentBodyPart.setDataHandler(new DataHandler(source));
						attachmentBodyPart.setFileName(outputPath);
					} catch (Exception ex) {
						ex.printStackTrace();
					}
				} else if (documentType.equalsIgnoreCase("zip")) {
					// zip
					try (FileOutputStream fos = new FileOutputStream(outputPath);
							ZipOutputStream zos = new ZipOutputStream(fos)) {
						ZipEntry zipEntry = new ZipEntry(outputPath);
						zos.putNextEntry(zipEntry);
						ByteArrayInputStream bais = new ByteArrayInputStream(document);
						byte[] buffer = new byte[1024];
						int length;
						while ((length = bais.read(buffer)) >= 0) {
							zos.write(buffer, 0, length);
						}
						zos.closeEntry();
						DataSource source = new FileDataSource(outputPath);
						attachmentBodyPart.setDataHandler(new DataHandler(source));
						attachmentBodyPart.setFileName(outputPath);
					} catch (Exception ex) {
						ex.printStackTrace();
					}
				}
				multipart.addBodyPart(attachmentBodyPart);
				message.setContent(multipart);
				message.setSubject("StartupTN - BDD Clarification");

				scstMailSender.send(message);
			} else {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text {\r\n"
						+ "            font-size: 10px;\r\n" + "            color: #000000;\r\n"
						+ "            text-align: center;\r\n" + "        }\r\n" + "\r\n"
						+ "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div class=\"text\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\"> <b>Dear\r\n"
						+ corporateName + "</b> ,<br>'" + startupName + "\r\n"
						+ "                    ' has submitted below response for clarification.<br><br>\r\n"
						+ "                </div>\r\n" + "            </div>\r\n"
						+ "            <div style=\"width: 500px; word-wrap: break-word; margin: 0 auto;\">\r\n"
						+ remarks + "\r\n" + "            </div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                        15px;\">STARTUPTN </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";

				htmlBodyPart.setContent(htmlTemplate, "text/html");
				multipart.addBodyPart(htmlBodyPart);

				helper.setTo(email);
				helper.setFrom(tanfundUsername);

				htmlBodyPart.setContent(htmlTemplate, "text/html");
				multipart.addBodyPart(htmlBodyPart);
				helper.setTo(email);
				helper.setFrom(scstUsername);
				helper.setSubject("StartupTN - BDD Clarification");
				MimeBodyPart attachmentBodyPart = new MimeBodyPart();
				String outputPath = documentName;
				if (documentType.equalsIgnoreCase("pdf") || documentType.equalsIgnoreCase("docx")
						|| documentType.equalsIgnoreCase("doc") || documentType.equalsIgnoreCase("xlsx")) {
					// PDF
					byte[] pdfData = document;
					try (FileOutputStream fos = new FileOutputStream(outputPath)) {
						fos.write(pdfData);
						DataSource source = new FileDataSource(outputPath);
						attachmentBodyPart.setDataHandler(new DataHandler(source));
						attachmentBodyPart.setFileName(outputPath);
					} catch (Exception ex) {
						ex.printStackTrace();
					}
				} else if (documentType.equalsIgnoreCase("png") || documentType.equalsIgnoreCase("jpg")
						|| documentType.equalsIgnoreCase("jpeg")) {
					// image
					BufferedImage img = ImageIO.read(new ByteArrayInputStream(document));
					ImageIO.write(img, documentType, new File(documentName));
					ByteArrayOutputStream baos = new ByteArrayOutputStream();
					ImageIO.write(img, documentType, baos);
					baos.flush();
					byte[] imageData = baos.toByteArray();
					DataSource dataSource = new ByteArrayDataSource(imageData, "image/" + documentType);
					attachmentBodyPart.setDataHandler(new DataHandler(dataSource));
					attachmentBodyPart.setFileName(documentName);
				} else if (documentType.equalsIgnoreCase("csv")) {
					// CSV
					String csvData = new String(document, StandardCharsets.UTF_8);
					try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {
						writer.write(csvData);
						DataSource source = new FileDataSource(outputPath);
						attachmentBodyPart.setDataHandler(new DataHandler(source));
						attachmentBodyPart.setFileName(outputPath);
					} catch (Exception ex) {
						ex.printStackTrace();
					}
				} else if (documentType.equalsIgnoreCase("zip")) {
					try (FileOutputStream fos = new FileOutputStream(outputPath);
							ZipOutputStream zos = new ZipOutputStream(fos)) {
						ZipEntry zipEntry = new ZipEntry(outputPath);
						zos.putNextEntry(zipEntry);
						ByteArrayInputStream bais = new ByteArrayInputStream(document);
						byte[] buffer = new byte[1024];
						int length;
						while ((length = bais.read(buffer)) >= 0) {
							zos.write(buffer, 0, length);
						}
						zos.closeEntry();
						DataSource source = new FileDataSource(outputPath);
						attachmentBodyPart.setDataHandler(new DataHandler(source));
						attachmentBodyPart.setFileName(outputPath);
					} catch (Exception ex) {
						ex.printStackTrace();
					}
				}
				multipart.addBodyPart(attachmentBodyPart);
				message.setContent(multipart);
				message.setSubject("StartupTN - Startup has requested a Response.");

				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);

		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendClarificationAndResponseV2(String sender, long startupId, String startupName, String email,
			String corporateName, String remarks) {
		final String methodName = "submitAddlInfoMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("SubmitAdditionalInfo").userid(startupId).build();
		try {
			MimeMessage message = null;
			if (sender.equalsIgnoreCase("Startup")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			if (sender.equalsIgnoreCase("Startup")) {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text {\r\n"
						+ "            font-size: 10px;\r\n" + "            color: #000000;\r\n"
						+ "            text-align: center;\r\n" + "        }\r\n" + "\r\n"
						+ "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div class=\"text\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\"> <b>Dear\r\n"
						+ startupName + "</b> ,<br>'" + corporateName + "\r\n"
						+ "                    ' has requested below clarification. Kindly login and submit the\r\n"
						+ "                    response.<br><br>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"width: 500px; word-wrap: break-word; margin: 0 auto;\">\r\n"
						+ remarks + "\r\n" + "            </div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                        15px;\">STARTUPTN </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";

				helper.setTo(email);
				helper.setFrom(scstUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - BDD Clarification");
				scstMailSender.send(message);
			} else {
				String htmlTemplate = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text {\r\n"
						+ "            font-size: 10px;\r\n" + "            color: #000000;\r\n"
						+ "            text-align: center;\r\n" + "        }\r\n" + "\r\n"
						+ "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n" + "        <div\r\n"
						+ "            style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius: 12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div class=\"text\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\"> <b>Dear\r\n"
						+ corporateName + "</b> ,<br>'" + startupName + "\r\n"
						+ "                    ' has submitted below response for clarification.<br><br>\r\n"
						+ "                </div>\r\n" + "            </div>\r\n"
						+ "            <div style=\"width: 500px; word-wrap: break-word; margin: 0 auto;\">\r\n"
						+ remarks + "\r\n" + "            </div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                        15px;\">STARTUPTN </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";

				helper.setTo(email);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - Startup has requested a Response.");
				tanfundMailSender.send(message);
			}
			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);

		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendStartupAppPDFMail(String sender, Long id, String startupName, String email,
			LinkedHashMap<String, byte[]> hashmap) {
		final String methodName = "sendStartupAppSubmitMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("ApplicationSubmit").userid(id).build();
		try {
			MimeMessage message = null;
			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
			} else {
				message = tanfundMailSender.createMimeMessage();
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			// Iterate through the hashmap to add multiple PDF attachments

			for (Map.Entry<String, byte[]> entry : hashmap.entrySet()) {
				String filename = entry.getKey();
				byte[] pdfBytes = entry.getValue();

				// Create the PDF attachment for each entry in the hashmap
				DataSource pdfSource = new ByteArrayDataSource(pdfBytes, "application/pdf");
				helper.addAttachment(filename, pdfSource); // Add the PDF attachment with the provided filename
			}

			// Setup email properties based on the sender type
			if (sender.equalsIgnoreCase("scst")) {
				String htmlContent = "<html>\r\n" + "\r\n" + "<head>\r\n"
						+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
						+ "    <title></title>\r\n" + "    <style>\r\n" + "        .text {\r\n"
						+ "            font-size: 10px;\r\n" + "            color: #000000;\r\n"
						+ "            text-align: center;\r\n" + "        }\r\n" + "\r\n"
						+ "        .btn.btn-primary {\r\n" + "            border-radius: 5px;\r\n"
						+ "            background: #17bebb;\r\n" + "            padding: 5px;\r\n"
						+ "            color: #ffffff;\r\n" + "            text-decoration: none;\r\n" + "        }\r\n"
						+ "    </style>\r\n" + "</head>\r\n" + "\r\n"
						+ "<body style=\"font-family: Arial;margin: auto;text-align: center;\">\r\n"
						+ "    <div style=\"width: auto; height: 160%;background: #EEEEEE; border-radius: 20px; margin: auto;\">\r\n"
						+ "        <div><img style=\" height: 40px;margin-top: 30px;margin-bottom: 20px;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" /></div>\r\n"
						+ "        <span>\r\n"
						+ "            <img style=\"height: 120px;width: 75%;margin-left: 12.5%;display: flex;\"\r\n"
						+ "                src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/OTP_Template_Image.png\" />\r\n"
						+ "        </span>\r\n"
						+ "        <div style=\"width: 75%; height: 70%;background: #ffffff; border-bottom-right-radius:\r\n"
						+ "                12px;border-bottom-left-radius: 12px; margin: auto;margin-bottom:30px;\">\r\n"
						+ "            <div class=\"text\">\r\n"
						+ "                <div style=\"padding-top: 3%;font-size: 14px;margin-bottom: 15px;\">\r\n"
						+ "                    Hi <b> Admin</b>,<br>\r\n"
						+ "                    <div style=\"margin-top: 5px;\">Please find the attached Application of the Startup of "
						+ startupName + " .</div>\r\n" + "                </div>\r\n" + "            </div>\r\n"
						+ "            <div style=\"opacity: 0.80;font-size: 14px; font-family: Poppins;margin-top: 20px;padding: 10px;\">\r\n"
						+ "                Please feel free to contact us in case of any queries or if you didn't request this, <br>you can\r\n"
						+ "                ignore this or let us know</div>\r\n"
						+ "            <div style=\"padding-top: 15px;\"><a style=\"color: #F63C3C; font-size: 16px;text-decoration:none\"\r\n"
						+ "                    href=\"https://startuptn.in/\">support@startuptn.com</a>\r\n"
						+ "            </div>\r\n"
						+ "            <hr style=\"margin-top: 25px;width: 90%;opacity: 0.50;\">\r\n"
						+ "            <div>\r\n"
						+ "                <div style=\"position: absolute; margin: 20px 25px;text-align: left;\">\r\n"
						+ "                    <div style=\"opacity: 0.90; color: black; font-size: 11px;padding-left: 15px;\">\r\n"
						+ "                        Best Regards, </div>\r\n"
						+ "                    <div style=\"padding-top: 3px;\">\r\n"
						+ "                        <span style=\"font-family: Arial Black;color: #292E70;font-size: 14px;padding-left:\r\n"
						+ "                                15px;\">STARTUPTN </span>\r\n"
						+ "                        <span style=\"color: #292E70; font-size: 13px;\">\r\n"
						+ "                            team </span>\r\n" + "                    </div>\r\n"
						+ "                </div>\r\n"
						+ "                <div style=\"text-align: right; padding-top: 15px;\">\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.facebook.com/TheStartupTN/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/facebook.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://www.instagram.com/thestartuptn/\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/Instagram.png\"\r\n"
						+ "                            width=\"30\" height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 10px;\" href=\"https://twitter.com/TheStartupTN\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/twitter.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n"
						+ "                    <a style=\"padding-right: 50px;\"\r\n"
						+ "                        href=\"https://www.linkedin.com/company/thestartuptn/?originalSubdomain=in\"><img\r\n"
						+ "                            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/LinkedIn.png\" width=\"30\"\r\n"
						+ "                            height=\"30\" /></a>\r\n" + "                </div>\r\n"
						+ "            </div>\r\n"
						+ "            <div style=\"position: relative;margin-top: 3%;\">\r\n"
						+ "                <span style=\"text-align: center;color: #253B80; font-size: 12px;\">2025 © StartupTN. All rights\r\n"
						+ "                    reserved.</span>\r\n" + "            </div>\r\n" + "        </div>\r\n"
						+ "        <br><br>\r\n" + "    </div>\r\n" + "</body>\r\n" + "\r\n" + "</html>";
				helper.setTo(email);
				helper.setFrom(scstUsername);
				helper.setText(htmlContent, true);
				helper.setSubject("StartupTN - SCSTFUND Application Submitted");

				if (scstCC != null && !scstCC.isEmpty()) {
					helper.setCc(scstCC);
				}
				scstMailSender.send(message);
			} else {
				String htmlTemplate = "Startup Application";
				helper.setTo(email);
				helper.setFrom(tanfundUsername);
				helper.setText(htmlTemplate, true);
				helper.setSubject("StartupTN - TANFUND Application Submitted");

				if (tanfundCC != null && !tanfundCC.isEmpty()) {
					helper.setCc(tanfundCC);
				}
				tanfundMailSender.send(message);
			}

			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	public void userManualImportCompleteMail(int total, int totalSuccess, int newUser, int existUser, int failedUser,
			String newUserEmails, String existingUserEmails, String failedUserEmails, String userName,
			List<String> ccAdmin) {
		final String methodName = "userManualImportCompleteMail";
		UserModel userModel = userRepository.findByUsernameAndActive(userName, true);
		String email = userModel.getEmail();
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("UserManualImportCompleted").userid(userModel.getId()).build();
		try {
			MimeMessage message = scstMailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());
			MimeBodyPart htmlBodyPart = new MimeBodyPart();

			String htmlTemplate = "<html><body><p>Dear Team,<br>Please find the report of users import<br><br>"
					+ "</p>Total number of users Submitted: <b>" + total
					+ "</b><br><br></p>Total number of users imported successfully: <b>" + totalSuccess
					+ "</b><br>&emsp;&nbsp;&nbsp;Number of new users: <b>" + newUser
					+ "</b><br>&emsp;&nbsp;&nbsp;Number of existing users:  <b>" + existUser
					+ "</b><br><br>Total number of users failed:  <b>" + failedUser

					+ "</b><br><br><b>List of users mail ID"

					+ "</b><br><br>New Users:  <b>" + newUserEmails

					+ "</b><br><br>Existing Users:  <b>" + existingUserEmails

					+ "</b><br><br>Failed Users:  <b>" + failedUserEmails

					+ "</b><br><br>Regards,<br>Team StartupTN";

			htmlBodyPart.setContent(htmlTemplate, "text/html");
			helper.setTo(email);
			helper.setFrom(scstUsername);
			helper.setSubject("SCST Users Import Report");
			helper.setBcc(generalConfigUtil.bcc().stream().toArray(String[]::new));
			helper.setText(htmlTemplate, true);
			if (ccAdmin != null && ccAdmin.size() > 0)
				helper.setCc(ccAdmin.stream().toArray(String[]::new));
			tanfundMailSender.send(message);

			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	public void userManualImportFailedMail(String error, String userName, List<String> ccAdmin) {
		final String methodName = "userManualImportFailedMail";
		UserModel userModel = userRepository.findByUsernameAndActive(userName, true);
		String email = userModel.getEmail();
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("UserManualImportFailed").userid(userModel.getId()).build();
		try {
			MimeMessage message = scstMailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());
			MimeBodyPart htmlBodyPart = new MimeBodyPart();

			String htmlTemplate = "<html><body><p>Dear Team,<br>Import users failed due to <b>" + error
					+ "</b><br><br>Regards,<br>Team StartupTN";

			htmlBodyPart.setContent(htmlTemplate, "text/html");
			helper.setTo(email);
			helper.setFrom(scstUsername);
			helper.setSubject("SCST Users Import Failed");
			helper.setText(htmlTemplate, true);
			helper.setBcc(generalConfigUtil.bcc().stream().toArray(String[]::new));
			if (ccAdmin != null && ccAdmin.size() > 0)
				helper.setCc(ccAdmin.stream().toArray(String[]::new));
			tanfundMailSender.send(message);

			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);
		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void scheduledMail(String subject, String email, long userId, ByteArrayOutputStream pdfStream) {
		final String methodName = "scstAdminMonthlyScheduledMail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("SubmitAdditionalInfo").userid(userId).build();
		try {
			MimeMessage message = scstMailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			BodyPart htmlBodyPart = new MimeBodyPart();

			String htmlTemplate = "<html><body><p>Dear Team,<br>Please find the attached weekly report."
					+ "<br><br><br>Regards,<br>Team StartupTN</html></body>";

			htmlBodyPart.setContent(htmlTemplate, "text/html");
			helper.setTo(email);
			helper.setFrom(scstUsername);
			helper.setText(htmlTemplate, true);
			helper.setSubject(subject);

			Multipart multipart = new MimeMultipart();

			multipart.addBodyPart(htmlBodyPart);

			MimeBodyPart attachmentBodyPart = new MimeBodyPart();
			attachmentBodyPart.setFileName(subject + ".pdf");
			DataSource source = new ByteArrayDataSource(pdfStream.toByteArray(), "application/pdf");
			attachmentBodyPart.setDataHandler(new DataHandler(source));
			multipart.addBodyPart(attachmentBodyPart);

			message.setContent(multipart);

			tanfundMailSender.send(message);

			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);

		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void scstUserRemove(String deletedEmail, String email, long userId, List<String> ccAdmin) {
		final String methodName = "scstUserRemove";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now()).sentto(email)
				.type("SubmitAdditionalInfo").userid(userId).build();

		try {
			MimeMessage message = tanfundMailSender.createMimeMessage();

			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());
			String Subject = "StartupTN TANFUND Investor Connect";
			helper.setSubject(Subject);
			helper.setFrom(tanfundUsername);

			BodyPart htmlBodyPart = new MimeBodyPart();
			String htmlTemplate = "<html>\r\n" + "\r\n" + "<body>\r\n" + "	<h3>Dear Team,<br></h3>\r\n"
					+ "	<p style=\"margin-left: 30px; font-size: large;\">User " + deletedEmail
					+ " email Successfully Removed for SCST Fund.\r\n"
					+ "		<p><br><br>Regards,<br>Team StartupTN\r\n" + "\r\n" + "</html>\r\n" + "</body>";

			htmlBodyPart.setContent(htmlTemplate, "text/html");

			helper.setTo(email);
			helper.setFrom(scstUsername);
			helper.setSubject("SCST Users Remove");
			helper.setText(htmlTemplate, true);
			helper.setBcc(generalConfigUtil.bcc().stream().toArray(String[]::new));
			if (ccAdmin != null && ccAdmin.size() > 0)
				helper.setCc(ccAdmin.stream().toArray(String[]::new));
			tanfundMailSender.send(message);

			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");
			emailLogRepository.save(emaillog);

		} catch (Exception e) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void sendExcelAdminExportEmail(XSSFWorkbook workbooks, UserModel userModel) {
		String methodName = "sendExcelExportEmail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now())
				.sentto(userModel.getEmail()).type("AdminExportEmail").userid(userModel.getId()).build();
		FileOutputStream fileOut = null;
		try {
			MimeMessage message = scstMailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			String Subject = "StartupTN SCST Startups Report";
			helper.setSubject(Subject);
			helper.setFrom(scstUsername);

			Multipart multipart = new MimeMultipart();
			BodyPart htmlBodyPart = new MimeBodyPart();

			String htmlTemplate = "<html><body><p>Hi Team,<br><br>Please Find the Attached Report Excel."
					+ "<br><br><br>Regards,<br>Team StartupTN</html></body>";

			htmlBodyPart.setContent(htmlTemplate, "text/html");
			multipart.addBodyPart(htmlBodyPart);

			String fileName = "Startups.xlsx";

			fileOut = new FileOutputStream(fileName);
			workbooks.write(fileOut);

			// Add attachment
			MimeBodyPart attachmentBodyPart = new MimeBodyPart();
			DataSource source = new FileDataSource(fileName);
			attachmentBodyPart.setDataHandler(new DataHandler(source));
			attachmentBodyPart.setFileName(fileName);
			multipart.addBodyPart(attachmentBodyPart);

			message.setContent(multipart);

			String email = userModel.getEmail();
			if (email != null && !email.isEmpty()) {
				helper.setTo(email);
				if (scstCC != null && !scstCC.isEmpty()) {
					if (!email.equals(scstCC)) {
						helper.setCc(scstCC);
					}
				}
			}
			scstMailSender.send(message);

			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");

			emaillog = emailLogRepository.save(emaillog);

		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Exception in :: " + methodName + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emaillog = emailLogRepository.save(emaillog);
		} finally {
			if (fileOut != null) {
				try {
					fileOut.close();
				} catch (IOException e) {
					logger.error("Exception in :: " + methodName + e.getMessage());
				}
			}
			if (workbooks != null) {
				try {
					workbooks.close();
				} catch (IOException e) {
					logger.error("Exception in :: " + methodName + e.getMessage());
				}
			}
		}
	}

	@Async
	public void sendExcelSCSTAdminExportEmail(XSSFWorkbook workbooks, UserModel userModel, String fileName,
			String subject) {
		String methodName = "sendExcelExportEmail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now())
				.sentto(userModel.getEmail()).type("SCST_Excel_Export_Email").userid(userModel.getId()).build();
		FileOutputStream fileOut = null;
		try {
			MimeMessage message = scstMailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			String Subject = subject;
			helper.setSubject(Subject);
			helper.setFrom(scstUsername);

			Multipart multipart = new MimeMultipart();
			BodyPart htmlBodyPart = new MimeBodyPart();

			String htmlTemplate = "<html><body><p>Hi Team,<br><br>Please Find the Attached Report Excel."
					+ "<br><br><br>Regards,<br>Team StartupTN</html></body>";

			htmlBodyPart.setContent(htmlTemplate, "text/html");

			multipart.addBodyPart(htmlBodyPart);

			if (fileName == null || fileName.isEmpty()) {
				fileName = "SCST_Report.xlsx";
			}
			fileOut = new FileOutputStream(fileName);
			workbooks.write(fileOut);

			// Add attachment
			MimeBodyPart attachmentBodyPart = new MimeBodyPart();
			DataSource source = new FileDataSource(fileName);
			attachmentBodyPart.setDataHandler(new DataHandler(source));
			attachmentBodyPart.setFileName(fileName);
			multipart.addBodyPart(attachmentBodyPart);

			message.setContent(multipart);

			String email = userModel.getEmail();
			if (email != null && !email.isEmpty()) {
				helper.setTo(email);
//				if (scstCC != null && !scstCC.isEmpty()) {
//					if (!email.equals(scstCC)) {
//						helper.setCc(scstCC);
//					}
//				}
			}
			scstMailSender.send(message);

			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");

			emaillog = emailLogRepository.save(emaillog);

		} catch (Exception e) {
			logger.error("Exception in :: " + methodName + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emaillog = emailLogRepository.save(emaillog);
		} finally {
			if (fileOut != null) {
				try {
					fileOut.close();
				} catch (IOException e) {
					logger.error("Exception in :: " + methodName + e.getMessage());
				}
			}
			if (workbooks != null) {
				try {
					workbooks.close();
				} catch (IOException e) {
					logger.error("Exception in :: " + methodName + e.getMessage());
				}
			}
		}
	}

	@Async
	public void sendExcelSCSTAdminExportEmailV2(XSSFWorkbook workbooks, UserModel userModel) {

		String methodName = "sendExcelExportEmail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now())
				.sentto(userModel.getEmail()).type("SCST_Excel_Export_Email").userid(userModel.getId()).build();

		try {
			// Set up the email message
			MimeMessage message = scstMailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			String Subject = "StartupTN SCST Report";
			helper.setSubject(Subject);
			helper.setFrom(scstUsername);

			Multipart multipart = new MimeMultipart();
			BodyPart htmlBodyPart = new MimeBodyPart();

			String htmlTemplate = "<html><body><p>Hi Team,<br><br>Please Find the Attached Report Excel."
					+ "<br><br><br>Regards,<br>Team StartupTN</html></body>";
			htmlBodyPart.setContent(htmlTemplate, "text/html");

			multipart.addBodyPart(htmlBodyPart);

			// Save the Excel file
			String fileName = "SCST_Report_" + ZonedDateTime.now().toInstant().toEpochMilli() + ".xlsx";
			File tempFile = File.createTempFile("SCST_Report_", ".xlsx");
			tempFile.deleteOnExit(); // Ensures the file is deleted after JVM exit
			FileOutputStream fileOut = null;
			try {
				fileOut = new FileOutputStream(tempFile);
				workbooks.write(fileOut);
			} catch (Exception e) {
				logger.error(e.getMessage());
			} finally {
				if (workbooks != null) {
					workbooks.close();
				}
				if (fileOut != null) {
					fileOut.close();
				}
			}

			// Add attachment
			MimeBodyPart attachmentBodyPart = new MimeBodyPart();
			DataSource source = new FileDataSource(tempFile);
			attachmentBodyPart.setDataHandler(new DataHandler(source));
			attachmentBodyPart.setFileName(fileName);
			multipart.addBodyPart(attachmentBodyPart);

			message.setContent(multipart);

			// Set recipient
			String email = userModel.getEmail();
			if (email != null && !email.isEmpty()) {
				helper.setTo(email);
			}

			// Send the email
			scstMailSender.send(message);

			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");

			emaillog = emailLogRepository.save(emaillog);

		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Exception in :: " + methodName + " " + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emaillog = emailLogRepository.save(emaillog);
		}

	}

	@Async
	public void updatePasswordAdminEmail(String sender, UserModel userModel, String startupEmail) {
		String methodName = "sendExcelExportEmail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now())
				.type("Reset Password").userid(userModel.getId()).build();
		try {
			MimeMessage message = null;
			String fromEmail = null;
			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
				fromEmail = scstUsername;
			} else {
				message = tanfundMailSender.createMimeMessage();
				fromEmail = tanfundUsername;
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			String Subject = "TANFUND - Password updated for " + startupEmail;
			helper.setSubject(Subject);
			helper.setFrom(fromEmail);

			BodyPart htmlBodyPart = new MimeBodyPart();

			String htmlTemplate = "<html><body><p>Hi Team,<br><br>Password for user <b>" + startupEmail
					+ "</b> has been updated by <b>" + userModel.getName() + "</b> from TANFUND Portal.</body>"
					+ "<br><br>Regards,<br>Team StartupTN</html></body>";

			htmlBodyPart.setContent(htmlTemplate, "text/html");
			helper.setText(htmlTemplate, true);

			String email = userModel.getEmail();
			String bcc = String.join(", ", generalConfigUtil.bcc().stream().toArray(String[]::new));
			if (email != null && !email.isEmpty()) {
				helper.setTo(email);

				String cc = generalConfigUtil.resetPasswordCC();
				if (cc != null && !cc.isEmpty()) {
					helper.setCc(cc);
				}
				helper.setBcc(generalConfigUtil.bcc().stream().toArray(String[]::new));
				emaillog.setSentto(email + ", " + bcc + ", " + scstCC);
			}
			scstMailSender.send(message);

			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent");

			emaillog = emailLogRepository.save(emaillog);

		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Exception in :: " + methodName + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emaillog = emailLogRepository.save(emaillog);
		}
	}

	@Async
	public void updatePasswordStartupEmail(String sender, String name, UserModel userModel, String password) {
		String methodName = "updatePasswordStartupEmail";
		EmailLogModel emaillog = EmailLogModel.builder().active(true).senttime(ZonedDateTime.now())
				.sentto(userModel.getEmail()).type("Password Upadted on StartupTN").userid(userModel.getId()).build();
		try {
			MimeMessage message = null;
			String fromEmail = null;
			if (sender.equalsIgnoreCase("scst")) {
				message = scstMailSender.createMimeMessage();
				fromEmail = scstUsername;
			} else {
				message = tanfundMailSender.createMimeMessage();
				fromEmail = tanfundUsername;
			}
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			String Subject = "TANFUND Portal - Password Updated";
			helper.setSubject(Subject);
			helper.setFrom(fromEmail);

			BodyPart htmlBodyPart = new MimeBodyPart();

			String htmlTemplate = "<html><body><p>Hi " + userModel.getName() + ",<br><br>Your Password has been "
					+ "updated for TANFUND Portal by Admin Team." + "Your New Password is <b>" + password
					+ "</b><br><br>Regards,<br>Team StartupTN</html></body>";

			htmlBodyPart.setContent(htmlTemplate, "text/html");
			helper.setText(htmlTemplate, true);

			if (userModel.getEmail() != null && !userModel.getEmail().isEmpty()) {
				helper.setTo(userModel.getEmail());
			}
			scstMailSender.send(message);

			emaillog.setStatus(true);
			emaillog.setMessage("Email Sent :: " + message.getContent());

			emaillog = emailLogRepository.save(emaillog);

		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Exception in :: " + methodName + e.getMessage());
			emaillog.setStatus(false);
			emaillog.setMessage("Email Not Sent due to error :: " + e.getMessage());
			emaillog = emailLogRepository.save(emaillog);
		}
	}
}
