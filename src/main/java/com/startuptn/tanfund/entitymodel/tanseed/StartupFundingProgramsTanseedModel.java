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
@Entity(name = "startupfundingprogramtanseed")
public class StartupFundingProgramsTanseedModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupapplicationid;
	private boolean active;

	@Column(columnDefinition = "TEXT")
	private String type;
	@Column(columnDefinition = "TEXT")
	private String partner;
	@Column(columnDefinition = "TEXT")
	private String program;
}
