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
@Entity(name = "workflowactivity")
public class WorkflowActivityModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	private long startupid;
	private long partnerid;
	private long juryid;

	@Column(columnDefinition = "TEXT")
	private String activity;
	@Column(columnDefinition = "TEXT")
	private String message;
	@Column(columnDefinition = "TEXT")
	private String type;
	@Column(columnDefinition = "TEXT")
	private String time;

	private boolean active;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	private ZonedDateTime createdtimestamp;
}
