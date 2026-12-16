package com.startuptn.tanfund.entitymodel;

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
@Entity(name = "startupfundhistoryactivity")
public class StartupFundHistoryActivityModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupapplicationid;
	private boolean active;

	@Column(columnDefinition = "TEXT")
	private String fundraised;
	@Column(columnDefinition = "TEXT")
	private String organisationname;
	@Column(columnDefinition = "TEXT")
	private String instrumenttype;
	@Column(columnDefinition = "TEXT")
	private String remarks;

	@Column(columnDefinition = "TEXT")
	private String externalfunding;
}
