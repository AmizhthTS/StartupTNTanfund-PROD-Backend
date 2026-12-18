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
@Entity(name = "materialagreementsactivity")
public class MaterialAgreementsActivityModel {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	private long startupapplicationid;
	
	@Column(columnDefinition = "TEXT")
	private String partyname;
	@Column(columnDefinition = "TEXT")
	private String contracttype;
	@Column(columnDefinition = "TEXT")
	private String valueperannum;
	@Column(columnDefinition = "TEXT")
	private String validityperiod;
	
	private boolean active;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
	private ZonedDateTime createdtimestamp;
}
