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
@Entity(name = "startupmarketcompetitorsactivity")
public class StartupMarketCompetitorsActivityModel {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupapplicationid;

	@Column(columnDefinition = "TEXT", nullable = true)
	private String targetcustomers;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String marketsize;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String marketsizesource;
	private Boolean surveysconducted;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String surveydetail;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String competitors;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String awardsorprojects;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String acquirecustomers;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String  betterthancompetitiors;

	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	private boolean active;
	private ZonedDateTime createdtimestamp;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
}
