package com.startuptn.tanfund.dynamicmodel.tanseed;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class StartupOrganizationalSupportTanseedDynamicModel {

	private long id;
	private long startupapplicationid;
	private boolean active;
	private String organisationname;
	private String natureofsupport;
}
