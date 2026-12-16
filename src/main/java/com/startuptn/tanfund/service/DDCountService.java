package com.startuptn.tanfund.service;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;

public interface DDCountService {
	public int getFddDetailsCount(StartupApplicationModel startupApplicationModel) ;
	public int getFddPriorityDocCount(StartupApplicationModel startupApplicationModel) ;
	public int getBddDeepDiveCount(StartupApplicationModel startupApplicationModel) ;
	public int getLddDetailsCount(StartupApplicationModel startupApplicationModel) ;

}
