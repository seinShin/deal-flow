package com.seinshin.dealFlow.domain.company.service;


import com.seinshin.dealFlow.domain.company.dto.CompanyRequest;
import com.seinshin.dealFlow.domain.company.dto.CompanyResponse;
import com.seinshin.dealFlow.domain.company.dto.CompanySearchCondition;
import com.seinshin.dealFlow.domain.company.entity.Company;
import com.seinshin.dealFlow.domain.company.repository.CompanyRepository;
import com.seinshin.dealFlow.global.common.PageResponse;
import com.seinshin.dealFlow.global.error.BusinessException;
import com.seinshin.dealFlow.global.error.ErrorCode;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 거래상대방 비즈니스 로직.
 * 클래스에 readOnly = true를 걸고, 데이터를 바꾸는 메서드에만 @Transactional을 다시 붙인다.
 */
@Service
@Transactional(readOnly=true)
public class CompanyService {
    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public PageResponse<CompanyResponse> search(CompanySearchCondition cond, Pageable pageable) {
        String bizRegNo = cond.bizRegNo() == null ? null : normalize(cond.bizRegNo());
        String name = (cond.name() == null || cond.name().isBlank()) ? null : cond.name().trim();
        return PageResponse.from(
                companyRepository.search(name, bizRegNo, String.valueOf(cond.companyType()), pageable)
                        .map(CompanyResponse::from)
        );
    }

    public CompanyResponse get(Long id) {
        return CompanyResponse.from(findCompany(id));
    }

    @Transactional
    public CompanyResponse create(CompanyRequest req) {
        String bizRegNo = normalize(req.bizRegNo());
        if (companyRepository.existsByBizRegNo(bizRegNo)) {
            throw new BusinessException(ErrorCode.DUPLICATE_BIZ_REG_NO);
        }
        Company company = Company.create(
                req.name().trim(), bizRegNo, req.companyType(),
                blankToNull(req.creditGrade()), blankToNull(req.contactName()),
                blankToNull(req.contactPhone()), blankToNull(req.memo())
        );
        return CompanyResponse.from(companyRepository.save(company));
    }

    @Transactional
    public CompanyResponse update(Long id, CompanyRequest req) {
        var company = findCompany(id);
        String bizRegNo = normalize(req.bizRegNo());
        if (companyRepository.existsByBizRegNoAndIdNot(bizRegNo, id)) {
            throw new BusinessException(ErrorCode.DUPLICATE_BIZ_REG_NO);
        }
        company.update(
                req.name().trim(), bizRegNo, req.companyType(),
                blankToNull(req.creditGrade()), blankToNull(req.contactName()),
                blankToNull(req.contactPhone()), blankToNull(req.memo())
        );
        // save()를 부르지 않아도 트랜잭션이 끝날 때 바뀐 값이 자동으로 UPDATE 된다 (변경 감지)
        return CompanyResponse.from(company);
    }

    @Transactional
    public void delete(Long id) {
        // 딜 기능을 만든 뒤에는 "진행 중인 딜이 있으면 삭제 불가" 규칙을 여기에 추가한다
        companyRepository.delete(findCompany(id));
    }

    private Company findCompany(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.COMPANY_NOT_FOUND));
    }

    /** 123-45-67890 → 1234567890 (하이픈, 공백 제거) */
    private String normalize(String bizRegNo) {
        String digits = bizRegNo.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? null : digits;
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
