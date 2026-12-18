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
@Entity(name = "intellectualproperty")
public class IntellectualPropertyModel {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	private long startupapplicationid;

	@Column(columnDefinition = "TEXT")
	private String property;
	@Column(columnDefinition = "TEXT")
	private String details;
	@Column(columnDefinition = "TEXT")
	private String status;
	@Column(columnDefinition = "TEXT")
	private String ownedby;
	@Column(columnDefinition = "TEXT")
	private String filedoc;

	private boolean active;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
	private ZonedDateTime createdtimestamp;
}
