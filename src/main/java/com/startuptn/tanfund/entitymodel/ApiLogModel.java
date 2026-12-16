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
@Entity(name = "apilogs")
public class ApiLogModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@Column(columnDefinition = "TEXT")
	private String path;
	@Column(columnDefinition = "TEXT")
	private String method;
	@Column(columnDefinition = "TEXT")
	private String ipAddress;
	private int responseStatus;
	@Column(columnDefinition = "TEXT")
	private String requestBody;
	@Column(columnDefinition = "TEXT")
	private String responseBody;
	private ZonedDateTime createdtimestamp;
}
