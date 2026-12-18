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
@Entity(name = "partneradminjury")
public class PartnerAdminJuryModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long partneradminid;
	private long juryid;

	private String juryname;
	private String partneradminname;

	private boolean active;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	private ZonedDateTime createdtimestamp;
}
