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
@Entity(name = "documentroom")
public class DocumentRoomModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupid;
	private long userid;

	@Column(columnDefinition = "TEXT")
	private String subject;
	@Column(columnDefinition = "TEXT")
	private String body;
	private long status;
	@Column(columnDefinition = "TEXT")
	private String requestedby;
	@Column(columnDefinition = "TEXT")
	private String documentname;
	private LocalDateTime submittedtime;

	@Column(columnDefinition = "TEXT")
	private String createdby;
	private LocalDateTime createdtime;
	@Column(columnDefinition = "TEXT")
	private String modifiedby;
	private LocalDateTime modifiedtime;

	private boolean active;
}