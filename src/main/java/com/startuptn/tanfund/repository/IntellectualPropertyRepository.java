package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.IntellectualPropertyModel;


@Repository
public interface IntellectualPropertyRepository extends JpaRepository<IntellectualPropertyModel, Long>{

	IntellectualPropertyModel findByIdAndActive(long id, boolean b);

	List<IntellectualPropertyModel> findByStartupapplicationidAndActive(long id, boolean b);

}
