package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.startuptn.tanfund.entitymodel.DocumentsModel;

public interface DocumentsRepository extends JpaRepository<DocumentsModel, Long> {

	DocumentsModel findByParentidAndTypeAndActive(long id, String type, boolean b);

	List<DocumentsModel> findByParentidAndActive(long id, boolean b);

	@Query(value = "select count(*) from documents where active = :active and type = :type and parentid in (:ids)", nativeQuery = true)
	Integer getCountByParentidInAndTypeAndActive(List<Long> ids, String type, boolean active);

}