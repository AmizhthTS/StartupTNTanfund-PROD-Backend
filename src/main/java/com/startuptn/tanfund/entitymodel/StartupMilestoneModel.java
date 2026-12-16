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
@Entity(name = "startupmilestone")
public class StartupMilestoneModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupid;

	@Column(columnDefinition = "TEXT")
	private String name;
	@Column(columnDefinition = "TEXT")
	private String metrictrack;
	private long target;
	private long currentlyachieved;
	@Column(columnDefinition = "TEXT")
	private String duedate;
	private long milestonenumber;
	private boolean favourite;
	private ZonedDateTime completiondate;
	private boolean status;

	private boolean active;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
	private ZonedDateTime createdtimestamp;
}
