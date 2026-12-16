package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.DocumentRoomModel;

@Repository
public interface DocumentRoomRepository
		extends JpaRepository<DocumentRoomModel, Long>, JpaSpecificationExecutor<DocumentRoomModel> {

	DocumentRoomModel findByIdAndActive(long id, boolean b);

	List<DocumentRoomModel> findByStartupidAndStatusAndActive(long id, int i, boolean b);

}
