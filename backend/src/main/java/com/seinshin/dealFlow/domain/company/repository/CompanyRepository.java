package com.seinshin.dealFlow.domain.company.repository;

import com.seinshin.dealFlow.domain.company.entity.Company;
import com.seinshin.dealFlow.domain.company.entity.CompanyType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface CompanyRepository extends JpaRepository<Company, Long> {

    /** 등록 시 중복 검사 */
    boolean existsByBizRegNo(String bizRegNo);

    /** 수정 시 중복 검사 (자기 자신 제외) */
    boolean existsByBizRegNoAndIdNot(String bizRegNo, Long id);

    /**
     * 목록 검색. 조건이 null이면 그 조건은 무시한다.
     * (딜 목록처럼 조건이 많아지면 그때 QueryDSL로 바꾼다)
     */
    @Query("""
            select c from Company c
            where (:name is null or c.name like concat('%', :name, '%'))
              and (:bizRegNo is null or c.bizRegNo = :bizRegNo)
              and (:companyType is null or c.companyType = :companyType)
            """)
    Page<Company> search(@Param("name") String name,
                         @Param("bizRegNo") String bizRegNo,
                         @Param("companyType") CompanyType companyType,
                         Pageable pageable);
}
