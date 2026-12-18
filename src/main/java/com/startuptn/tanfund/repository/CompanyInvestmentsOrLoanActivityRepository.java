package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.CompanyInvestmentsOrLoanActivityModel;


@Repository
public interface CompanyInvestmentsOrLoanActivityRepository extends JpaRepository<CompanyInvestmentsOrLoanActivityModel, Integer>{

}
