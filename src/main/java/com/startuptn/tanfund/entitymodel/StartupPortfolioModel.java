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
@Entity(name = "startupportfolio")
public class StartupPortfolioModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupid;

	@Column(columnDefinition = "TEXT")
	private String description;
	@Column(columnDefinition = "TEXT")
	private String month;
	private int year;

	private double revenue;
	private long orders;
	private double totalexpenses;
	private double cashbalance;
	private double monthlyburnrate;
	private double netincome;
	private long totalheadcount;
	private double mrr;
	private double arr;
	private double ebtida;
	private boolean draft;
	private boolean submit;

	private long totalcustomers;
	private long totalorders;
	private double totalrevenue;
	private long newcustomers;
	private long activecustomers;
	private long churnedcustomers;
	// Customer Acquisition Cost
	private double cac;
	private int averagecustomerlifetime;
	private double averagelifetimevalue;

	private String submitteddate;

	private boolean active;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
	private ZonedDateTime createdtimestamp;
}
