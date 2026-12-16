package com.startuptn.tanfund.entitymodel;

import java.time.LocalDate;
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
@Entity(name = "notificationtemplate")
public class NotificationTemplateModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String mode;
	private String type;
	private String subject;
	private String message;
	private String displayName;

	private int priority;
	private LocalDate startdate;
	private LocalDate enddate;

	private boolean active;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	private ZonedDateTime createdtimestamp;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
}
