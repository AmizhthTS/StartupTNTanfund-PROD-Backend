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
@Entity(name = "vendor")
public class VendorModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupapplicationid;

	private String name;
	private String email;
	private String phone;

	private boolean active;
	@Column(columnDefinition = "TEXT")
	private String createdby;
	@Column(columnDefinition = "TEXT")
	private String modifiedby;
	private ZonedDateTime createdtimestamp;
	private ZonedDateTime modifiedtimestamp;
}
