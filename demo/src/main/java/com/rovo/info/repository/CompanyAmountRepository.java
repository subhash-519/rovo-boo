package com.rovo.info.repository;

import com.rovo.info.entity.CompanyAmount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface CompanyAmountRepository extends JpaRepository<CompanyAmount, UUID> {


    List<CompanyAmount> findTop10ByOrderByEntryDateDescIdDesc();


    List<CompanyAmount> findAllByOrderByEntryDateDescIdDesc();


    @Query("SELECT COUNT(DISTINCT c.companyName) FROM CompanyAmount c")
    long countDistinctCompanyName();

    @Query("SELECT SUM(c.amount) FROM CompanyAmount c")
    BigDecimal sumTotalCollection();


    @Query("SELECT SUM(c.amount) FROM CompanyAmount c WHERE c.entryDate = :date")
    BigDecimal sumTodayCollection(LocalDate date);

}
