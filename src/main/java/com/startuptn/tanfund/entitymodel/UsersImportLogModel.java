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
@Entity(name = "usersimportlog")
public class UsersImportLogModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private boolean status;

	@Column(columnDefinition = "TEXT")
	private String message;
	@Column(columnDefinition = "TEXT")
	private String newemails;
	@Column(columnDefinition = "TEXT")
	private String existingemails;
	@Column(columnDefinition = "TEXT")
	private String failedemails;

	private int newusers;
	private int existingusers;
	private int totalusers;
	private int failedusers;

	private ZonedDateTime createdtimestamp;
}