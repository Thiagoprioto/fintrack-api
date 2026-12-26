package com.thiago.fintrack.repository;

import com.thiago.fintrack.dto.response.transaction.report.ReportTotalResponse;
import com.thiago.fintrack.entity.Transaction;
import com.thiago.fintrack.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    boolean existsByCategory_IdAndUser_Id(Long categoryId, Long userId);

    Optional<Transaction> findByIdAndUserId(Long categoryId, Long userId);

    List<Transaction> findByUserIdAndDateBetween(Long userId, LocalDate start, LocalDate end);

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user.id = :userId
          AND t.type = :type
          AND t.date BETWEEN :start AND :end
        """)
    BigDecimal sumByType(@Param("userId") Long userId,
                         @Param("type") TransactionType type,
                         @Param("start") LocalDate start,
                         @Param("end") LocalDate end);

    @Query("""
        SELECT new com.thiago.fintrack.dto.response.transaction.report.ReportTotalResponse(c.name, SUM(t.amount))
        FROM Transaction t
        JOIN t.category c
        WHERE t.user.id = :userId
          AND t.type = :type
          AND t.date BETWEEN :start AND :end
        GROUP BY c.name
        """)
    List<ReportTotalResponse> totalByCategory(@Param("userId") Long userId,
                                              @Param("type") TransactionType type,
                                              @Param("start") LocalDate start,
                                              @Param("end") LocalDate end);
}
