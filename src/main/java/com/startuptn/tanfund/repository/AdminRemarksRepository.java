package com.startuptn.tanfund.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.AdminRemarksModel;

@Repository
public interface AdminRemarksRepository extends JpaRepository<AdminRemarksModel, Long> {

	Page<AdminRemarksModel> findByStartupidAndActive(int startupid, boolean b, Pageable paging);

	Page<AdminRemarksModel> findByStartupidAndActiveOrderByCreatedtime(int startupId, boolean b, Pageable paging);

}
