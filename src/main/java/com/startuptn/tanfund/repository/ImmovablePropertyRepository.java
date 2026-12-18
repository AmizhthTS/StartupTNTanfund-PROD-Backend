package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.ImmovablePropertyModel;


@Repository
public interface ImmovablePropertyRepository extends JpaRepository<ImmovablePropertyModel, Long>{

	ImmovablePropertyModel findByIdAndActive(long id, boolean b);

	List<ImmovablePropertyModel> findByStartupapplicationidAndActive(long id, boolean b);

}
