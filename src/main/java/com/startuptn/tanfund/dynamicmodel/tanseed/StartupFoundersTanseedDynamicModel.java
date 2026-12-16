package com.startuptn.tanfund.dynamicmodel.tanseed;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder

public class StartupFoundersTanseedDynamicModel {

	private long id;
	private long startupapplicationid;
	private String name;
	private String brief;
	private String linkedin;

	private boolean active;
}
