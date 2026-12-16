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
@Entity(name = "cpadditionalinfohistory")
public class CPAdditionalInfoHistoryModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long userid;
	private long startupid;

	@Column(columnDefinition = "TEXT")
	private String createdby;
	@Column(columnDefinition = "TEXT")
	private String reason;
	@Column(columnDefinition = "TEXT")
	private String remarks;
	@Column(columnDefinition = "TEXT")
	private String documentName;
	@Column(columnDefinition = "TEXT")
	private String type;
	@Column(columnDefinition = "TEXT")
	private String diligencearea;
	@Column(columnDefinition = "TEXT")
	private String observations;
	@Column(columnDefinition = "TEXT")
	private String impact;
	@Column(columnDefinition = "TEXT")
	private String risk;
	@Column(columnDefinition = "TEXT")
	private String clarification;
	@Column(columnDefinition = "TEXT")
	private String startupcomments;
	@Column(columnDefinition = "TEXT")
	private String proposeaction;

	private int status;
	private ZonedDateTime createdtime;
	private ZonedDateTime submittedtime;
	private boolean active;
}