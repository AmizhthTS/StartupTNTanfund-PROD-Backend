package com.startuptn.tanfund.dto.startup;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class StartupFoundersDTO {

	private long id;
	private String name;
	private String linkedIn;
	private String brief;

	//private String background;
	private String email;
	private String phone;
	private String gender;
	private String community;
	private String caste;
	private String profilePictureName;
	private byte[] profilePicture;
	private String communityCertificateName;
	private byte[] communityCertificate;
	private String aadharCertificateName;
	private byte[] aadharCertificate;
	private boolean holdingSharegt50;
	private boolean aadharConcern;
	private String aadhaarNumber;
	private String panNumber;
	private String panDocName;
	private byte[] panDoc;
	private boolean panConcern;
	private String communityCertificateNo;
	private String mentorName;
	private String casteOthers;
	private String cumulativePercent;
	private String designation;
	
	private boolean differentlyAbled;
	private String companiesOwned;
	private String education;
	private String experience;
	private boolean nri;
	private String passport;
	private String passportDocName;
	private byte[] passportDoc;
	
}