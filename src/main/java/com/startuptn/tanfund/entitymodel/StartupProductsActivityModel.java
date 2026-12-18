package com.startuptn.tanfund.entitymodel;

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
@Entity(name = "startupproductsactivity")
public class StartupProductsActivityModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	private long startupapplicationid;
	private boolean active;

	@Column(columnDefinition = "TEXT")
	private String name;
	@Column(columnDefinition = "TEXT")
	private String link;
	@Column(columnDefinition = "TEXT")
	private String productimagename;
	@Column(columnDefinition = "TEXT")
	private String productroadmap;
	@Column(name = "startupproductsid")
	private long startupproductsid;
}
