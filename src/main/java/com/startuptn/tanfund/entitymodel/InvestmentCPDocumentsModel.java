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
@Entity(name = "investmentcpdocuments")
public class InvestmentCPDocumentsModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupid;

	// for CP Stage
	@Column(columnDefinition = "TEXT")
	private String bankaccountdetailsdoc;
	@Column(columnDefinition = "TEXT")
	private String fundsanctionletterdoc;
	@Column(columnDefinition = "TEXT")
	private String fundsanctionaccletterdoc;
	@Column(columnDefinition = "TEXT")
	private String pas4andpas5cpdoc;
	@Column(columnDefinition = "TEXT")
	private String mgt14fileddoc;
	@Column(columnDefinition = "TEXT")
	private String indemnitybondsdoc;

	private boolean active;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
	private ZonedDateTime createdtimestamp;
}
