package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.RemunerationPaidToDirectorsActivityModel;



@Repository
public interface RemunerationPaidToDirectorsActivityRepository extends JpaRepository<RemunerationPaidToDirectorsActivityModel, Long>{

}
