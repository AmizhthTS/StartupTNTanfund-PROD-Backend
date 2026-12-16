package com.startuptn.tanfund.dynamicmodel.tanseed;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class StartupProductsTanseedDynamicModel {

	private int id;
	private long startupapplicationid;
	private boolean active;

	private String name;
	private String link;
	private String productimagename;
	private String productroadmap;
}
