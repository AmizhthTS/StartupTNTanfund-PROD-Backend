package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.PanelRoundsModel;

@Repository
public interface PanelRoundsRepository extends JpaRepository<PanelRoundsModel, Long> {

	List<PanelRoundsModel> findByPartneridAndActiveOrderById(long id, boolean active);

	PanelRoundsModel findByIdAndActive(long id, boolean active);

	@Query(value = "select id from panelrounds where partnerid = :id and active =:active order by id asc", nativeQuery = true)
	List<Long> getPanelRoundId(boolean active, Long id);

	@Query(value = "select distinct(partnerid) from panelrounds where id in (:idlist) and active =:active", nativeQuery = true)
	List<Long> getByActiveAndId(boolean active, List<Long> idlist);

	@Query(value = "select id from panelrounds where partnerid = :id and active =:active order by id asc limit 1", nativeQuery = true)
	Long getFirstPanelRound(boolean active, Long id);

	@Query(value = "select id from panelrounds where partnerid = :id and active =:active order by seq asc limit 1", nativeQuery = true)
	Long getFirstPanelRoundV1(boolean active, Long id);

	@Query(value = "select id from panelrounds where partnerid = :id and active =:active order by id asc limit 1 offset :offset", nativeQuery = true)
	Long getNextPanelRound(boolean active, Long id, int offset);

	@Query(value = "select id from panelrounds where partnerid = :id and active =:active order by seq asc limit 1 offset :offset", nativeQuery = true)
	Long getNextPanelRoundV2(boolean active, Long id, int offset);

	@Query(value = "select id from panelrounds where partnerid = :id and active =:active order by id desc limit 1", nativeQuery = true)
	Long getLastPanelRound(boolean active, Long id);

	@Query(value = "SELECT p.id FROM panelrounds p "
			+ "WHERE p.active = :active AND p.partnerid = :partnerId AND p.seq < :currentSeq "
			+ "ORDER BY p.seq DESC LIMIT 1", nativeQuery = true)
	Long getPreviousPanelRound(boolean active, Long partnerId, Long currentSeq);

	PanelRoundsModel findByPartneridAndNameContainsAndActive(long partnerorinvestorid, String string, boolean b);

	@Query(value = "SELECT pr.id FROM panelrounds pr WHERE pr.partnerid = :partnerid AND pr.active = :active", nativeQuery = true)
	List<Long> getPanelRoundsIdByPartnerId(long partnerid, boolean active);

	@Query(value = "SELECT * FROM panelrounds WHERE partnerid = :partnerId AND active = :active ORDER BY CASE WHEN seq IS NULL THEN 1 ELSE 0 END, seq ASC", nativeQuery = true)
	List<PanelRoundsModel> findValidPanelRounds(Long partnerId, boolean active);

	@Query(value = "SELECT * FROM panelrounds WHERE seq = :seq AND active = :active AND partnerid = :partnerId AND name IS NOT NULL AND name <> ''", nativeQuery = true)
	PanelRoundsModel findValidPanelRoundbySeq( Integer seq,  Boolean active, Long partnerId);

}
