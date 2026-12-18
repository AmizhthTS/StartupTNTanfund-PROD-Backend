package com.startuptn.tanfund.service;

import java.util.LinkedHashMap;

import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.UserModel;

public interface StartupApplicationPDFService {

	public LinkedHashMap<String, byte[]> startupDetailsPdf(StartupApplicationModel startupApplicationModel,
			UserModel userModel);

	public void allDocuments(StartupApplicationModel startupApplicationModel, UserModel userModel, UserModel scstTeamUserModel);
	
}