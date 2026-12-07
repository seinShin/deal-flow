package com.seinshin.dealFlow.domain.company.service;


import com.seinshin.dealFlow.domain.company.dto.CompanyRequest;
import com.seinshin.dealFlow.domain.company.dto.CompanyResponse;
import com.seinshin.dealFlow.domain.company.entity.Company;
import com.seinshin.dealFlow.domain.company.entity.CompanyType;
import com.seinshin.dealFlow.domain.company.repository.CompanyRepository;
import com.seinshin.dealFlow.global.error.BusinessException;
import com.seinshin.dealFlow.global.error.ErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;


/**
 * 서비스 단위 테스트. DB 없이 Repository를 가짜(Mock)로 바꿔서 로직만 검증한다.
 */
@ExtendWith(MockitoExtension.class)
class CompanyServiceTest {

    @Mock
    CompanyRepository companyRepository;

    @InjectMocks
    CompanyService companyService;

    private CompanyRequest request(String bizRegNo) {
        return new CompanyRequest("세운전자(주)", bizRegNo, CompanyType.SMALL,
                "A", "", "010-1234-5678", null);
    }

    @Test
    @DisplayName("등록: 사업자등록번호의 하이픈을 지우고 저장한다")
    void create_normalizesBizRegNo() {
        when(companyRepository.existsByBizRegNo("1234567890")).thenReturn(false);
        when(companyRepository.save(any(Company.class))).thenAnswer(inv -> inv.getArgument(0));

        CompanyResponse res = companyService.create(request("123-45-67890"));

        ArgumentCaptor<Company> captor = ArgumentCaptor.forClass(Company.class);
        verify(companyRepository).save(captor.capture());
        assertThat(captor.getValue().getBizRegNo()).isEqualTo("1234567890");
        assertThat(captor.getValue().getContactName()).isNull(); // 빈 문자열은 null로
        assertThat(res.companyTypeLabel()).isEqualTo("중소기업");
    }

    @Test
    @DisplayName("등록: 이미 있는 사업자등록번호면 DUPLICATE_BIZ_REG_NO 예외")
    void create_duplicate() {
        when(companyRepository.existsByBizRegNo("1234567890")).thenReturn(true);

        assertThatThrownBy(() -> companyService.create(request("123-45-67890")))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.DUPLICATE_BIZ_REG_NO);
        verify(companyRepository, never()).save(any());
    }

    @Test
    @DisplayName("수정: 없는 id면 COMPANY_NOT_FOUND 예외")
    void update_notFound() {
        when(companyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> companyService.update(99L, request("1234567890")))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.COMPANY_NOT_FOUND);
    }

    @Test
    @DisplayName("수정: 다른 기업이 쓰는 사업자등록번호로 바꾸면 예외")
    void update_duplicateWithOther() {
        Company existing = Company.create("기존", "1111111111", CompanyType.MID, null, null, null, null);
        when(companyRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(companyRepository.existsByBizRegNoAndIdNot("1234567890", 1L)).thenReturn(true);

        assertThatThrownBy(() -> companyService.update(1L, request("1234567890")))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.DUPLICATE_BIZ_REG_NO);
    }
}
