package com.startuptn.tanfund.entitymodel;

import java.time.LocalDate;
import java.time.LocalDateTime;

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
@Entity(name = "confignotificationtemplate")
public class ConfigNotificationTemplateModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	@Column(columnDefinition = "TEXT")
	private String mode;
	@Column(columnDefinition = "TEXT")
	private String type;
	@Column(columnDefinition = "TEXT")
	private String subject;
	@Column(columnDefinition = "TEXT")
	private String body;
	
	private int priority;
	private LocalDate startdate;
	private LocalDate enddate;

	private boolean active;
	@Column(columnDefinition = "TEXT")
	private String createdby;
	private LocalDateTime createdtime;
}
