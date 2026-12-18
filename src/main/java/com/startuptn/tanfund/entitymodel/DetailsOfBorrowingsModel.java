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
@Entity(name = "detailsofborrowings")
public class DetailsOfBorrowingsModel {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupapplicationid;
	
	
	private LocalDate date;
	@Column(columnDefinition = "TEXT")
	private String name;
	private double amount;
	@Column(columnDefinition = "TEXT")
	private String secured;
	@Column(columnDefinition = "TEXT")
	private String termsorinterest;
	@Column(columnDefinition = "TEXT")
	private String dpt3filed;
	@Column(columnDefinition = "TEXT")
	private String boardauthdate;
	
	private boolean active;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
	private ZonedDateTime createdtimestamp;
}
