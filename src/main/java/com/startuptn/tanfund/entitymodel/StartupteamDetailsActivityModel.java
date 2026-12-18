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
@Entity(name = "startupteamdetailsactivity")
public class StartupteamDetailsActivityModel {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupapplicationid;

	@Column(columnDefinition = "TEXT")
	private String name;
	@Column(columnDefinition = "TEXT")
	private String role;
	@Column(columnDefinition = "TEXT")
	private String responsibility;
	@Column(columnDefinition = "TEXT")
	private String education;
	@Column(columnDefinition = "TEXT")
	private String professionalexperience;
	@Column(columnDefinition = "TEXT")
	private String relevantexperience;
	
	
	@Column(columnDefinition = "TEXT")
	private String coveredunderpf;
	@Column(columnDefinition = "TEXT")
	private String type;


	private boolean active;
	@Column(columnDefinition = "TEXT")
	private String createdby;
	private ZonedDateTime createdtimestamp;
	@Column(columnDefinition = "TEXT")
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
}
