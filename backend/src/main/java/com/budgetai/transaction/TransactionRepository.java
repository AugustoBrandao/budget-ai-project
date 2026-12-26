package com.budgetai.transaction;

import java.time.LocalDate;
import java.util.List;

import com.budgetai.transaction.dto.CategoryTotal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface TransactionRepository extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {

	@Query("""
			select new com.budgetai.transaction.TypeTotal(t.type, sum(t.amount))
			from Transaction t
			where t.date between :start and :end
			group by t.type
			""")
	List<TypeTotal> sumByType(@Param("start") LocalDate start, @Param("end") LocalDate end);

	@Query("""
			select new com.budgetai.transaction.dto.CategoryTotal(t.category, sum(t.amount))
			from Transaction t
			where t.type = :type and t.date between :start and :end
			group by t.category
			order by sum(t.amount) desc, t.category
			""")
	List<CategoryTotal> sumByCategory(@Param("type") TransactionType type, @Param("start") LocalDate start,
			@Param("end") LocalDate end);

	@Query("""
			select new com.budgetai.transaction.MonthlyTypeTotal(year(t.date), month(t.date), t.type, sum(t.amount))
			from Transaction t
			where t.date between :start and :end
			group by year(t.date), month(t.date), t.type
			""")
	List<MonthlyTypeTotal> sumByMonth(@Param("start") LocalDate start, @Param("end") LocalDate end);

}
