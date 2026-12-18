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
@Entity(name = "relatedpartytransactions")
public class RelatedPartyTransactionsModel {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupapplicationid;
	
	@Column(columnDefinition = "TEXT")
	private String name;
	@Column(columnDefinition = "TEXT")
	private String nature;
	
	private double amount;
	@Column(columnDefinition = "TEXT")
	private String fy;
	@Column(columnDefinition = "TEXT")
	private String boardauthdate;
	private Boolean dpt3Filed;
	@Column(columnDefinition = "TEXT")
	private String directorloandeclarationdoc;
	
	private boolean active;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
	private ZonedDateTime createdtimestamp;
}
