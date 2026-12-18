package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.RemunerationPaidToDirectorsModel;


@Repository
public interface RemunerationDirectorsRepository  extends JpaRepository<RemunerationPaidToDirectorsModel, Long>{

	RemunerationPaidToDirectorsModel findByIdAndActive(long id, boolean b);

	List<RemunerationPaidToDirectorsModel> findByStartupapplicationidAndActive(long id, boolean b);


}
