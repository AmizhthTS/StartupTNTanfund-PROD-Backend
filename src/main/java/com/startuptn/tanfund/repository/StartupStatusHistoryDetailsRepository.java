package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupStatusHistoryDetailsModel;

@Repository
public interface StartupStatusHistoryDetailsRepository extends JpaRepository<StartupStatusHistoryDetailsModel, Long> {

	@Query(value = "select ssh.*  from startupstatushistory ss join startupstatushistorydetails ssh on ss.id = ssh.startupstatusid where ss.active =:active \r\n"
			+ "and ss.startup_id =:startupId and ss.to_status =:status and ss.clarification =:clarification and ssh.requestuserid =:userId and ssh.responded =:responded order by ssh.id asc limit 1", nativeQuery = true)
	StartupStatusHistoryDetailsModel getByActiveAndStartupIdAndStatusAndClarification(boolean active, long startupId,
			int status, boolean clarification, long userId, boolean responded);

	@Query(value = "select ssh.*  from startupstatushistory ss join startupstatushistorydetails ssh on ss.id = ssh.startupstatusid where ss.active =:active \r\n"
			+ "and ss.startup_id =:startupId and ss.to_status =:status and ss.clarification =:clarification and ssh.requestuserid =:userId \r\n"
			+ "and ssh.responded =:responded and ssh.parentid =:parentId and ssh.type =:type order by ssh.id asc limit 1", nativeQuery = true)
	StartupStatusHistoryDetailsModel getByActiveAndStartupIdAndStatusAndClarificationAndParentIdAndType(boolean active,
			long startupId, int status, boolean clarification, long userId, boolean responded, long parentId,
			String type);
}
