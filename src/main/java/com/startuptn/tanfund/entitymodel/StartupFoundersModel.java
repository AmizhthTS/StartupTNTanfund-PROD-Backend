package com.startuptn.tanfund.entitymodel;

import java.time.ZonedDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Entity(name = "startupfounders")
public class StartupFoundersModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupapplicationid;
	private boolean active;

	@Column(columnDefinition = "TEXT")
	private String email;
	@Column(columnDefinition = "TEXT")
	private String phone;
	@Column(columnDefinition = "TEXT")
	private String community;
	@Column(columnDefinition = "TEXT")
	private String caste;
	@Column(columnDefinition = "TEXT")
	private String casteothers;
	@Column(columnDefinition = "TEXT")
	private String communitycertificate;
	@Column(columnDefinition = "TEXT")
	private String aadharcertificate;
	@Column(columnDefinition = "TEXT")
	private String gender;
	@Column(columnDefinition = "TEXT")
	private String cumulativepercent;
	private boolean holdingsharegt50;
	private boolean aadharconcern;

	@Column(columnDefinition = "TEXT")
	private String pannumber;
	@Column(columnDefinition = "TEXT")
	private String pandocname;
	@Column(columnDefinition = "TEXT")
	private boolean panconcern;
	private String aadhaarnumber;
	@Column(columnDefinition = "TEXT")
	private String communitycertificateno;

	@Column(columnDefinition = "TEXT")
	private String name;
	@Column(columnDefinition = "TEXT")
	private String brief;
	@Column(columnDefinition = "TEXT")
	private String linkedin;
	@Column(columnDefinition = "TEXT")
	private String profilepicture;
	@Column(columnDefinition = "TEXT")
	private String mentorname;
	@Column(columnDefinition = "TEXT")
	private String designation;
	//@Column(columnDefinition = "TEXT")
	//private String background;

	private boolean differentlyabled;

	@Column(columnDefinition = "TEXT")
	private String createdby;
	private ZonedDateTime createdtimestamp;
	@Column(columnDefinition = "TEXT")
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
	@Column(columnDefinition = "TEXT")
	private String companiesowned;
	@Column(columnDefinition = "TEXT")
	private String education;
	@Column(columnDefinition = "TEXT")
	private String experience;
	private boolean nri;
	@Column(columnDefinition = "TEXT")
	private String passport;
	@Column(columnDefinition = "TEXT")
	private String passportdocname;

}
