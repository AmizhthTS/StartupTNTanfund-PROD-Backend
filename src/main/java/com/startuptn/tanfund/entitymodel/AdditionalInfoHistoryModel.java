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
@Entity(name = "additionalinfohistory")
public class AdditionalInfoHistoryModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long userid;
	private long startupid;

	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String reason;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String remarks;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String documentName;
	
	private int status;
	private ZonedDateTime createdtime;
	private ZonedDateTime submittedtime;
	private boolean active;
}