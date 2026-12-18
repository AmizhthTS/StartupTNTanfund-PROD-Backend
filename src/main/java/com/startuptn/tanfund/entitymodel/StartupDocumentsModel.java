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
@Entity(name = "startupdocuments")
public class StartupDocumentsModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupid;
	private boolean active;

	@Column(columnDefinition = "TEXT")
	private String bankstacomfinyearsdoc;
	@Column(columnDefinition = "TEXT")
	private String bankstacomfinyearsexcel;
	@Column(columnDefinition = "TEXT")
	private String disofrelaparty;
	@Column(columnDefinition = "TEXT")
	private String quotationsdoc;
	@Column(columnDefinition = "TEXT")
	private String textsummarydoc;
	@Column(columnDefinition = "TEXT")
	private String businessplandoc;

	@Column(columnDefinition = "TEXT")
	private String auditfinancialdoc;
	@Column(columnDefinition = "TEXT")
	private String aoadoc;
	@Column(columnDefinition = "TEXT")
	private String startupindiadoc;
	@Column(columnDefinition = "TEXT")
	private String gstlogin;
	@Column(columnDefinition = "TEXT")
	private String gstpassword;
	@Column(columnDefinition = "TEXT")
	private String inctaxlogin;
	@Column(columnDefinition = "TEXT")
	private String inctaxpassword;
	@Column(columnDefinition = "TEXT")
	private String filedcopiesdoc;
	@Column(columnDefinition = "TEXT")
	private String dir3kycdoc;
	@Column(columnDefinition = "TEXT")
	private String inc20adoc;
	@Column(columnDefinition = "TEXT")
	private String formaocdoc;
	@Column(columnDefinition = "TEXT")
	private String formmgtdoc;
	@Column(columnDefinition = "TEXT")
	private String formdptdoc;
	@Column(columnDefinition = "TEXT")
	private String esichllansdoc;
	@Column(columnDefinition = "TEXT")
	private String pfchallansdoc;
	@Column(columnDefinition = "TEXT")
	private String detailsofshopdoc;
	@Column(columnDefinition = "TEXT")
	private String detailsofprofdoc;
	@Column(columnDefinition = "TEXT")
	private String companyloandoc;
	@Column(columnDefinition = "TEXT")
	private String auditorconfirmdoc;
	@Column(columnDefinition = "TEXT")
	private String auditorconfirm;
	@Column(columnDefinition = "TEXT")
	private String employmentagreedoc;
	@Column(columnDefinition = "TEXT")
	private String employeebreakup;
	@Column(columnDefinition = "TEXT")
	private String llpincorporationdoc;
	@Column(columnDefinition = "TEXT")
	private String llpagreedoc;
	@Column(columnDefinition = "TEXT")
	private String dpinofalldesigpartners;
	@Column(columnDefinition = "TEXT")
	private String fillipdoc;
	@Column(columnDefinition = "TEXT")
	private String runllpdoc;
	@Column(columnDefinition = "TEXT")
	private String form3llpdoc;
	@Column(columnDefinition = "TEXT")
	private String form8sasdoc;
	@Column(columnDefinition = "TEXT")
	private String form11llpdoc;
	@Column(columnDefinition = "TEXT")
	private String dinnos;


	private Boolean existingcustomerpresent;

	@Column(columnDefinition = "TEXT")
	private String createdby;
	@Column(columnDefinition = "TEXT")
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
	private ZonedDateTime createdtimestamp;
}