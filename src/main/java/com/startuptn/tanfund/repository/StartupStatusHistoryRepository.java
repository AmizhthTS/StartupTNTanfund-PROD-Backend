package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.startuptn.tanfund.entitymodel.StartupStatusHistoryModel;

@Repository
public interface StartupStatusHistoryRepository extends JpaRepository<StartupStatusHistoryModel, Long> {

	StartupStatusHistoryModel findByActiveAndToStatusAndStartupId(boolean active, int status, long startupid);

	StartupStatusHistoryModel findByActiveAndFromStatusAndToStatusAndStartupId(boolean active, int fromStatus,
			int toStatus, long startupid);

	@Query(value = "select * from startupstatushistory where active =:active and from_status =:fromStatus "
			+ "and to_status =:toStatus and startup_id =:startupid order by Id desc limit 1", nativeQuery = true)
	StartupStatusHistoryModel getDetailsUsingStartupId(boolean active, int fromStatus, int toStatus, long startupid);

	@Transactional
	@Query(value = "select COALESCE(MAX(CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24))), 0) AS days "
			+ "from startupstatushistory t0, startupstatushistory t1 where t0.id != t1.id AND t0.to_status =:fromStatus AND t0.active =:active "
			+ "AND t0.startup_id =:startupid AND t1.to_status =:toStatus AND t1.active =:active AND t1.startup_id =:startupid", nativeQuery = true)
	int getDaysofStartupApplication(boolean active, int fromStatus, int toStatus, long startupid);

	@Transactional
	@Query(value = "select coalesce(max(ceil(extract(EPOCH from (d.createdtime - t0.createdtime)) / (3600 * 24))), 0) as days "
			+ "from startupstatushistory t0, startupstatushistory t1, documents d, startuppartner sp where t0.id != t1.id "
			+ "and t0.to_status =:fromStatus and t0.active =:active and t0.startup_id =:startupid and sp.active = true "
			+ "and t0.startup_id = sp.startupid and d.active =:active and d.parentid = sp.id and d.type =:type", nativeQuery = true)
	int getDaysofLddAndFddStartupApplication(boolean active, int fromStatus, long startupid, String type);

//	@Query(value = "select "
//			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) = 0  "
//			+ "		    AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 1 THEN 1 END) AS \"0_to_1_Days\", "
//			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) >= 1  "
//			+ "		    AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 2 THEN 1 END) AS \"1_to_2_Days\", "
//			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) >= 2  "
//			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 4 THEN 1 END) AS \"3_to_4_Days\", "
//			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) >= 4  "
//			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 6 THEN 1 END) AS \"5_to_6_Days\", "
//			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) >= 6  "
//			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 8 THEN 1 END) AS \"7_to_8_Days\", "
//			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) >= 8  "
//			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 10 THEN 1 END) AS \"9_to_10_Days\", "
//			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) >= 10  "
//			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 12 THEN 1 END) AS \"11_to_12_Days\", "
//			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) >= 12  "
//			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 14 THEN 1 END) AS \"13_to_14_Days\", "
//			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) > 14 THEN 1 END) AS \"Greater_14_Days\"			 "
//			+ "FROM ( SELECT DISTINCT ON (t0.startup_id) t0.startup_id, t0.createdtime AS t0_createdtime, t1.createdtime AS t1_createdtime "
//			+ "FROM startupstatushistory t0 JOIN startupstatushistory t1 ON t0.startup_id = t1.startup_id AND t0.id != t1.id WHERE  "
//			+ "t0.to_status =:fromStatus AND t0.active = :active AND t1.to_status =:toStatus  AND t1.active =:active "
//			+ "AND t0.createdtime BETWEEN CAST(:fromDate AS timestamp) AND CAST(:toDate AS timestamp) "
//			+ "AND t1.createdtime BETWEEN CAST(:fromDate AS timestamp) AND CAST(:toDate AS timestamp) "
//			+ "ORDER BY t0.startup_id, t0.createdtime) AS DistinctStartup", nativeQuery = true)
//	List<Object[]> getBddDaywiseCountUsingDateFilter(boolean active, int fromStatus, int toStatus, String fromDate,
//			String toDate);

	@Query(value = "SELECT "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) = 0 THEN 1 END) AS \"0_to_1_Days\", "
			+ "COUNT(CASE WHEN EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24) >= 1 "
			+ "            AND EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24) < 2 THEN 1 END) AS \"1_to_2_Days\", "
			+ "COUNT(CASE WHEN EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24) >= 2 "
			+ "            AND EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24) < 4 THEN 1 END) AS \"3_to_4_Days\", "
			+ "COUNT(CASE WHEN EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24) >= 4 "
			+ "            AND EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24) < 6 THEN 1 END) AS \"5_to_6_Days\", "
			+ "COUNT(CASE WHEN EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24) >= 6 "
			+ "            AND EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24) < 8 THEN 1 END) AS \"7_to_8_Days\", "
			+ "COUNT(CASE WHEN EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24) >= 8 "
			+ "            AND EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24) < 10 THEN 1 END) AS \"9_to_10_Days\", "
			+ "COUNT(CASE WHEN EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24) >= 10 "
			+ "            AND EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24) < 12 THEN 1 END) AS \"11_to_12_Days\", "
			+ "COUNT(CASE WHEN EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24) >= 12 "
			+ "            AND EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24) < 14 THEN 1 END) AS \"13_to_14_Days\", "
			+ "COUNT(CASE WHEN EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24) > 14 THEN 1 END) AS \"Greater_14_Days\" "
			+ "FROM (SELECT DISTINCT ON (t0.startup_id) t0.startup_id, t0.createdtime AS t0_createdtime, t1.createdtime AS t1_createdtime "
			+ "FROM startupstatushistory t0 "
			+ "JOIN startupstatushistory t1 ON t0.startup_id = t1.startup_id AND t0.id != t1.id "
			+ "WHERE t0.to_status = :fromStatus AND t0.active = :active "
			+ "AND t1.to_status = :toStatus AND t1.active = :active "
			+ "AND t0.createdtime BETWEEN CAST(:fromDate AS timestamp) AND CAST(:toDate AS timestamp) "
			+ "AND t1.createdtime BETWEEN CAST(:fromDate AS timestamp) AND CAST(:toDate AS timestamp) "
			+ "ORDER BY t0.startup_id, t0.createdtime) AS DistinctStartup", nativeQuery = true)
	List<Object[]> getBddDaywiseCountUsingDateFilter(boolean active, int fromStatus, int toStatus, String fromDate,
			String toDate);

	@Query(value = "SELECT  "
			+ "COUNT(CASE WHEN FLOOR(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) = 0 THEN 1 END) AS \"0_to_1_Days\", "
			+ "COUNT(CASE WHEN FLOOR(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) = 1 THEN 1 END) AS \"1_to_2_Days\", "
			+ "COUNT(CASE WHEN FLOOR(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) BETWEEN 2 AND 3 THEN 1 END) AS \"2_to_4_Days\", "
			+ "COUNT(CASE WHEN FLOOR(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) BETWEEN 4 AND 5 THEN 1 END) AS \"4_to_6_Days\", "
			+ "COUNT(CASE WHEN FLOOR(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) BETWEEN 6 AND 7 THEN 1 END) AS \"6_to_8_Days\", "
			+ "COUNT(CASE WHEN FLOOR(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) BETWEEN 8 AND 9 THEN 1 END) AS \"8_to_10_Days\", "
			+ "COUNT(CASE WHEN FLOOR(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) BETWEEN 10 AND 11 THEN 1 END) AS \"10_to_12_Days\", "
			+ "COUNT(CASE WHEN FLOOR(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) BETWEEN 12 AND 13 THEN 1 END) AS \"12_to_14_Days\", "
			+ "COUNT(CASE WHEN FLOOR(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) > 14 THEN 1 END) AS \"Greater_14_Days\" "
			+ "FROM ( " + "  SELECT DISTINCT ON (t0.startup_id) " + "    t0.startup_id, "
			+ "    t0.createdtime AS t0_createdtime, " + "    t1.createdtime AS t1_createdtime "
			+ "  FROM startupstatushistory t0 " + "  JOIN startupstatushistory t1 "
			+ "    ON t0.startup_id = t1.startup_id AND t0.id != t1.id " + "  WHERE t0.to_status = :fromStatus "
			+ "    AND t0.active = :active " + "    AND t1.to_status = :toStatus " + "    AND t1.active = :active "
			+ "  ORDER BY t0.startup_id, t0.createdtime " + ") AS DistinctStartup", nativeQuery = true)
	List<Object[]> getBddDaywiseCount(boolean active, int fromStatus, int toStatus);

	@Query(value = "select "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) = 0  "
			+ "		    AND CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) < 1 THEN 1 END) AS \"0_to_1_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) >= 1  "
			+ "		    AND CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) < 2 THEN 1 END) AS \"1_to_2_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) >= 2  "
			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) < 4 THEN 1 END) AS \"3_to_4_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) >= 4  "
			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) < 6 THEN 1 END) AS \"5_to_6_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) >= 6  "
			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) < 8 THEN 1 END) AS \"7_to_8_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) >= 8  "
			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) < 10 THEN 1 END) AS \"9_to_10_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) >= 10  "
			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) < 12 THEN 1 END) AS \"11_to_12_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) >= 12  "
			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) < 14 THEN 1 END) AS \"13_to_14_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1.createdtime - t0.createdtime)) / (3600 * 24)) > 14 THEN 1 END) AS \"Greater_14_Days\" "
			+ "from startupstatushistory t0, startupstatushistory t1, startuppartner sp, documents t2 where t2.type =:type "
			+ "and t0.startup_id = sp.startupid and sp.id = t2.parentid and t0.id != t1.id  AND t0.startup_id = t1.startup_id "
			+ "and t0.to_status =:fromStatus and t0.active =:active and t1.active =:active  and sp.active =:active and t2.active =:active and  "
			+ "t0.createdtime between cast(:fromDate as timestamp) and cast(:toDate as timestamp) ", nativeQuery = true)
	List<Object[]> getDdDaywiseCountUsingDateFilter(String type, boolean active, int fromStatus, String fromDate,
			String toDate);

	@Query(value = "SELECT "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) = 0  "
			+ "		    AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 1 THEN 1 END) AS \"0_to_1_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) >= 1  "
			+ "		    AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 2 THEN 1 END) AS \"1_to_2_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) >= 2  "
			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 4 THEN 1 END) AS \"3_to_4_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) >= 4  "
			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 6 THEN 1 END) AS \"5_to_6_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) >= 6  "
			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 8 THEN 1 END) AS \"7_to_8_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) >= 8  "
			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 10 THEN 1 END) AS \"9_to_10_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) >= 10  "
			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 12 THEN 1 END) AS \"11_to_12_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) >= 12  "
			+ "			AND CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) < 14 THEN 1 END) AS \"13_to_14_Days\", "
			+ "COUNT(CASE WHEN CEIL(EXTRACT(EPOCH FROM (t1_createdtime - t0_createdtime)) / (3600 * 24)) > 14 THEN 1 END) AS \"Greater_14_Days\"	 "
			+ "FROM ( SELECT DISTINCT ON (t0.startup_id) t0.startup_id, t0.createdtime AS t0_createdtime, t1.createdtime AS t1_createdtime "
			+ "from startupstatushistory t0, startupstatushistory t1, startuppartner sp, documents t2 where t2.type =:type "
			+ "and t0.startup_id = sp.startupid and sp.id = t2.parentid and t0.id != t1.id  AND t0.startup_id = t1.startup_id "
			+ "and t0.to_status =:fromStatus and t0.active =:active and t1.active =:active and sp.active =:active and t2.active =:active "
			+ "ORDER BY t0.startup_id, t0.createdtime) AS DistinctStartup", nativeQuery = true)
	List<Object[]> getDdDaywiseCount(String type, boolean active, int fromStatus);

//	@Transactional
//	@Query(value = "select COALESCE(CEIL(EXTRACT(EPOCH FROM (MAX(ssd.respondedtime) - MIN(ssd.createdtime))) / (3600 * 24)), 0) AS days "
//			+ "from startupstatushistory ssh, startupstatushistorydetails ssd where ssh.active =:active and ssh.startup_id =:startupid and "
//			+ "ssh.clarification =:active and ssd.active =:active and ssd.startupstatusid = ssh.id and ssh.to_status =:status", nativeQuery = true)
//	int getDaysofStartupClarification(boolean active, int status, long startupid);

//	@Transactional
//	@Query(value = "select COALESCE(CEIL(EXTRACT(EPOCH FROM (MAX(ssd.respondedtime) - MIN(ssd.createdtime))) / (3600 * 24)), 0) AS days "
//			+ "from startupstatushistory ssh, startupstatushistorydetails ssd where ssh.active =:active and ssh.startup_id =:startupid and "
//			+ "ssh.clarification =:active and ssd.active =:active and ssd.startupstatusid = ssh.id and ssh.to_status =:status and ssd.type =:type", nativeQuery = true)
//	int getDaysofStartupClarificationUsingType(boolean active, int status, long startupid, String type);

	@Transactional
	@Query(value = """
			    SELECT COALESCE(
			        MAX(DATE(ssd.respondedtime)) - MIN(DATE(ssd.createdtime)) + 1,
			        0
			    ) AS days
			    FROM startupstatushistory ssh
			    JOIN startupstatushistorydetails ssd
			        ON ssd.startupstatusid = ssh.id
			    WHERE ssh.active = :active
			    AND ssh.startup_id = :startupid
			    AND ssh.clarification = :active
			    AND ssd.active = :active
			    AND ssh.to_status = :status
			    AND ssd.type = :type
			""", nativeQuery = true)
	int getDaysofStartupClarificationUsingType(boolean active, int status, long startupid, String type);

	@Transactional
	@Query(value = """
			    SELECT COALESCE(
			        MAX(DATE(ssd.respondedtime)) - MIN(DATE(ssd.createdtime)) + 1,
			        0
			    ) AS days
			    FROM startupstatushistory ssh
			    JOIN startupstatushistorydetails ssd
			        ON ssd.startupstatusid = ssh.id
			    WHERE ssh.active = :active
			    AND ssh.startup_id = :startupid
			    AND ssh.clarification = :active
			    AND ssd.active = :active
			    AND ssh.to_status = :status
			""", nativeQuery = true)
	int getDaysofStartupClarification(boolean active, int status, long startupid);

	@Modifying
	@Transactional
	@Query(value = "UPDATE startupstatushistory " + "SET active = false " + "WHERE startup_id = :startupId "
			+ "AND to_status > :tostatus", nativeQuery = true)
	void deactivateStatus(int tostatus, long startupId);

	@Modifying
	@Transactional
	@Query(value = "UPDATE startupstatushistory " + "SET active = false " + "WHERE startup_id = :startupId "
			+ "AND to_status > :tostatus AND to_status != 28", nativeQuery = true)
	void deactivateStatusFrom6(int tostatus, long startupId);

//	List<StartupStatusHistoryModel> findByStartupIdAndActive(long startupId, boolean b);

	List<StartupStatusHistoryModel> findByStartupIdAndActiveOrderById(long startupId, boolean b);

	List<StartupStatusHistoryModel> findByStartupIdAndActiveOrderByCreatedtimeAsc(long startupId, boolean b);

}
