package com.startuptn.tanfund.controller;

import com.startuptn.tanfund.dto.startup.DashboardYearDTO;
import com.startuptn.tanfund.service.CommonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/common")
public class CommonController {

	@Autowired
	private CommonService commonService;

	// SCST
	@GetMapping(value = "/dashboard/listyears", produces = { MediaType.APPLICATION_JSON_VALUE })
	public DashboardYearDTO dashboardYearList(@RequestParam Integer startyear) {
		return commonService.dashboardYearList(startyear);
	}

}