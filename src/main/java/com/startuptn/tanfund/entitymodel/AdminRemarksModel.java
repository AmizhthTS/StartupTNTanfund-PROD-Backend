package com.startuptn.tanfund.entitymodel;

import java.time.LocalDateTime;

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
@Entity(name = "adminremarks")
public class AdminRemarksModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long userid;
	private long startupid;
	private long status;

	@Column(columnDefinition = "TEXT", nullable = true)
	private String remarks;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String remarksby;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	private LocalDateTime createdtime;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private LocalDateTime modifiedtime;
	private boolean active;
}