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
@Entity(name = "documents")
public class DocumentsModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long parentid;
	
	@Column(columnDefinition = "TEXT")
	private String type;
	@Column(columnDefinition = "TEXT")
	private String name;
	@Column(columnDefinition = "TEXT")
	private String remarks;
	@Column(columnDefinition = "TEXT")
	private String comments;
	
	private boolean active;
	private String createdby;
	private ZonedDateTime createdtime;
	private String modifiedby;
	private ZonedDateTime modifiedtime;
}
