package com.startuptn.tanfund.dynamicmodel.tanseed;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class StartupFundHistoryTanseedDynamicModel {
	private long id;
	private long startupapplicationid;

	private String fundraised;
	private String organisationname;
	private String instrumenttype;

	private boolean active;
}
