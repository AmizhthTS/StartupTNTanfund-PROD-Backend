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
@Entity(name = "startupfdd")
public class StartupFddModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long fddconfigid;
	private long startupid;

	@Column(columnDefinition = "TEXT")
	private String clarification;
	@Column(columnDefinition = "TEXT")
	private String response;
	@Column(columnDefinition = "TEXT")
	private String documentName;
	private int status;
	@Column(columnDefinition = "TEXT")
	private String round;

	private ZonedDateTime submittedtime;

	private boolean active;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
	private ZonedDateTime createdtimestamp;
}
