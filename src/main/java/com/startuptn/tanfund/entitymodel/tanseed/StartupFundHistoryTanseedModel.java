package com.startuptn.tanfund.entitymodel.tanseed;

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
@Entity(name = "startupfundhistorytanseed")
public class StartupFundHistoryTanseedModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupapplicationid;

	@Column(columnDefinition = "TEXT")
	private String fundraised;
	@Column(columnDefinition = "TEXT")
	private String organisationname;
	@Column(columnDefinition = "TEXT")
	private String instrumenttype;

	private boolean active;
}
