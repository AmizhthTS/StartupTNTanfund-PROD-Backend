package com.startuptn.tanfund.service;

import jakarta.servlet.http.HttpServletResponse;

public interface DownloadTemplate {

	void downloadTemplate(HttpServletResponse response,long roleid);
}
