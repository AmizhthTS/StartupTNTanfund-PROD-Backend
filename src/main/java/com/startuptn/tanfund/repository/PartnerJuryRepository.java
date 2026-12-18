package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.startuptn.tanfund.entitymodel.PartnerJuryModel;

public interface PartnerJuryRepository extends JpaRepository<PartnerJuryModel, Integer> {

	List<PartnerJuryModel> findByPartnerorinvestoridAndActive(long id, boolean active);

	PartnerJuryModel findByIdAndActive(long id, boolean active);

	PartnerJuryModel findByPartnerorinvestoridAndJuryidAndActive(long partnerid, long juryId, boolean active);

	List<PartnerJuryModel> findByActiveAndJuryid(boolean active, long startupId);

	@Query(value = "select juryid from partnerjury where active =:active and partnerorinvestorid = :investorid", nativeQuery = true)
	List<Long> getByInvestorid(long investorid, boolean active);

	List<PartnerJuryModel> findByPartnerorinvestoridInAndActive(List<Long> ids, boolean active);

	List<PartnerJuryModel> findByPartnerorinvestoridAndAbsentAndActive(long id, boolean b, boolean c);

	PartnerJuryModel findByPartnerorinvestoridAndJuryidAndAbsentAndActive(long partnerId, long juryId, boolean b,
			boolean c);


}