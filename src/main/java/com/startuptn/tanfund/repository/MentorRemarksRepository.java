package com.startuptn.tanfund.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.MentorRemarksModel;

@Repository
public interface MentorRemarksRepository extends JpaRepository<MentorRemarksModel, Long> {

	Page<MentorRemarksModel> findByStartupidAndActive(int startupid, boolean b, Pageable paging);

	Page<MentorRemarksModel> findByStartupidAndActiveOrderByCreatedtime(int startupId, boolean b, Pageable paging);

}
