package com.startuptn.tanfund.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.startuptn.tanfund.service.DownloadTemplate;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping(value = "/export")
public class ExportExcelController {

	@Autowired
	private DownloadTemplate downloadTemplate;

	@RequestMapping(value = "/template/download")
	public void downloadTemplate(HttpServletResponse response, @RequestParam("roleid") long roleid) {
		downloadTemplate.downloadTemplate(response, roleid);
	}
}
