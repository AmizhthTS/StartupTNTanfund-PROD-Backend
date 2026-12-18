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
@Entity(name = "startuppartner")
public class StartupPartnerModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupid;
	private long partnerorinvestorid;
	private long fundingprogramversionconfigid;

	private int score;

	// 0 Pending Validation
	// 1 Approved
	// 2 Rejected
	// 3 recommended to bdd first connect
	// 4 recommended to mentorship or other schemes
	// 5 bdd first connect in progress
	// 6 Approved for bdd deep deive
	private int selected;
	private int juriesavgscore;
	@Column(columnDefinition = "TEXT")
	private String remarks;

	// additional Document
	private boolean additionalinfo;
	@Column(columnDefinition = "TEXT")
	private String comments;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String additionaldocname;

	@Column(columnDefinition = "TEXT", nullable = true)
	private String startupcomments;

	private int round;
	private String fund;

	private String startupname;
	private String partnername;
	private boolean imported;
	private String entitytype;
	private boolean active;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	private ZonedDateTime createdtimestamp;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
	private String district;
	private boolean manuallyupdated;
}
