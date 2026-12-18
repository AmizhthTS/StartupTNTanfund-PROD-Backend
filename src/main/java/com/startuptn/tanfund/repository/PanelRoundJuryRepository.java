package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.startuptn.tanfund.entitymodel.PanelRoundJuryModel;

public interface PanelRoundJuryRepository extends JpaRepository<PanelRoundJuryModel, Long> {

	List<PanelRoundJuryModel> findByJuryidAndActive(long juryid, boolean active);

	List<PanelRoundJuryModel> findByPanelroundsidAndActiveOrderById(long partnerid, boolean active);

	PanelRoundJuryModel findByJuryidAndPanelroundsidAndActive(long juryid, long partnerid, boolean active);

	PanelRoundJuryModel findByIdAndActive(long id, boolean active);

	@Query(value = "select id from panelroundjury where panelroundsid =:panelroundsid and active =:active order by id asc", nativeQuery = true)
	List<Long> getByActiveAndPanelroundsid(boolean active, long panelroundsid);

	@Query(value = "select distinct(panelroundsid) from panelroundjury where juryid =:juryid and active =:active", nativeQuery = true)
	List<Long> getByActiveAndjuryid(boolean active, long juryid);

	@Query(value = "select id from panelroundjury where juryid =:juryid and active =:active order by id desc limit 1", nativeQuery = true)
	Long getByActiveAndjuryidLimit1(boolean active, long juryid);

	List<PanelRoundJuryModel> findByJuryidAndActiveAndPanelroundsid(long juryid, boolean active, long panelroundid);

	List<PanelRoundJuryModel> findByPanelroundsidAndActiveAndJuryidIn(long partnerid, boolean active,
			List<Long> juryids);

	@Query(value = "select id from panelroundjury where juryid in (:juryid) and active =:active and panelroundsid =:panelroundsid", nativeQuery = true)
	List<Long> getByActiveAndjuryidIn(boolean active, long panelroundsid, List<Long> juryid);
	
	@Query(value = "SELECT id FROM panelroundjury WHERE panelroundsid IN (:panelroundsid) AND active = :active", nativeQuery = true)
	List<Long> getByActiveAndPanelroundsidIn(List<Long> panelroundsid,boolean active);

	@Query(value = "SELECT * FROM panelroundjury WHERE juryid = :juryid AND active = :active AND panelroundsid = :panelroundsid order by id desc limit 1", nativeQuery = true)
	PanelRoundJuryModel getByJuryidAndPanelroundsidAndActive(long juryid, long panelroundsid, boolean active);

}
