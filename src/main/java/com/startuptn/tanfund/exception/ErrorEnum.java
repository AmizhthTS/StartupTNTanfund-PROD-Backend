package com.startuptn.tanfund.exception;

public enum ErrorEnum {

	USER_ALREADY_EXISTS(1001, "User Already Exists"), INVALID_EMAIL(1002, "Invalid Email"),
	INVALID_PHONE(1003, "Invalid Phone Number"), INVALID_PASSWORD(1004, "Invalid Password"),
	INVALID_NAME(1005, "Invalid Name"), INVALID_USERNAME(1006, "Invalid User Name"),
	FIRSTNAME_OR_STARTUPNAME_REQUIRED(1007, "First Name or Startup Name is Required"),
	INACTIVE_USER(1008, "Account Deactivated"),
	LOCKED_ACCOUNT(1009, "Account Locked, reset your password using forgot password to enable account"),
	INVALID_FILE_SIZE(1010, "File size should be lesser than mentioned size"),
	USER_VERIFIED(1011, "Account Already Verified, Kindly Login"), USER_ALREADY_REMOVED(1012, "User Already Removed"),
	EMAIL_ALREADY_EXISTS(1013, "Email Already Exists"),
	REGISTRATION_FAILED(1014, "Registration not completed, please close and open browser then try again"),
	INVALID_TYPE(1015, "Invalid Type"), INVALID_OLD_PASSWORD(1016, "Invalid Old Password"),
	INVALID_USERID(1017, "Invalid User ID"), OTP_INVALID(1018, "Invalid Otp"), OTP_EXPIRED(1019, "Otp Expired"),
	ORGANIZATION_ALREADY_EXISTS(1020, "Organization already registered in different email"),
	TANSEED_ALREADY_APPLIED(1021, "Application already submitted for TANSEED"),
	INVALID_CREDINTIALS(1022, "Incorrect Username or Password"),
	JURY_ALREADY_EXISTS(1023, "Jury Already Exists, Please contact administrator to associate to you"),
	ROUNDS_NOT_EXIST(1024, "No Rounds Exists, Please Add Rounds"), INVALID_ID(1025, "Invalid ID"),
	INVALID_EMAIL_FOR_JURY(1026, "This email has been registered as startup or investor"),
	JURY_NOT_EXIST(1027, "No Jury Exists, Please Add Jury before Adding Rounds"),
	FOUNDER_SHARE_PERCENTAGE_NOT_EXIST(1028,
			"Please add / update the founders information to achieve 100% share holding percentage."),
	INVALID_ROLE(100, "Invalid Role"), FILE_UPLOAD_FAILED(101, "File Upload Failed"),
	INVALID_FILE_NAME(102, "Invalid File Name"), IMAGE_URL_FAILED(103, "Get Image File URL Failed"),
	INVALID_TEMPLATE(104, "Invalid Template"), APPLICATION_NOT_FOUND(104, "Application not found"),
	STATUS_CANNOT_UPDATED(104, "Status Cannot be Updated to previous stage"),
	VERSION_ALREADY_CLOSED(104, "Version Already Closed"), INVALID_VERSION(104, "Invalid Version"),
	EXISTING_VERSION_NOT_CLOSED(104, "Existing Version Not Closed"),
	VERSION_ALREADY_EXIST(104, "Version already Exist"), REGISTRATION_CLOSED(104, "Registration Already Closed"),
	INALID_SEQUENCE(104, "Duplicate panel round sequence found"),
	MINIMUM_TWO_JURIES(104, "There must be at least two juries present for a hub. Cannot mark the jury as absent.");

	private final String errorMessage;
	private final int errorCode;

	ErrorEnum(int errorCode, String errorMessage) {
		this.errorCode = errorCode;
		this.errorMessage = errorMessage;
	}

	public int getErrorCode() {
		return this.errorCode;
	}

	public String getErrorMessage() {
		return this.errorMessage;
	}
}
