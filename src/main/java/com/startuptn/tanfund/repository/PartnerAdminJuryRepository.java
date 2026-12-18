package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.startuptn.tanfund.entitymodel.PartnerAdminJuryModel;

public interface PartnerAdminJuryRepository extends JpaRepository<PartnerAdminJuryModel, Integer> {

	PartnerAdminJuryModel findByPartneradminidAndJuryidAndActive(long partnerid, long juryid, boolean active);

	List<PartnerAdminJuryModel> findByPartneradminidAndActive(long partnerid, boolean active);
}