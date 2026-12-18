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
@Entity(name = "startupcurrentstage")
public class StartupCurrentStageModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupid;

	@Column(columnDefinition = "TEXT")
	private String comment;
	@Column(columnDefinition = "TEXT")
	private String stage;
	@Column(columnDefinition = "TEXT")
	private String type;

	private long status;

	@Column(columnDefinition = "TEXT")
	private String createdby;
	@Column(columnDefinition = "TEXT")
	private String modifiedby;

	private ZonedDateTime createdtime;
	private ZonedDateTime modifiedtime;

	private boolean active;
}