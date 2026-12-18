package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.CompanyInvestmentsOrLoanModel;


@Repository
public interface CompanyInvestmentsOrLoanRepository extends JpaRepository<CompanyInvestmentsOrLoanModel, Integer> {

	List<CompanyInvestmentsOrLoanModel> findByStartupapplicationidAndActive(long id, boolean b);

	CompanyInvestmentsOrLoanModel findByIdAndActive(long id, boolean b);

}
