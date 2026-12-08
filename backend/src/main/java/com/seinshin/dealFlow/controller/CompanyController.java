package com.seinshin.dealFlow.controller;

import com.seinshin.dealFlow.domain.company.dto.CompanyRequest;
import com.seinshin.dealFlow.domain.company.dto.CompanyResponse;
import com.seinshin.dealFlow.domain.company.dto.CompanySearchCondition;
import com.seinshin.dealFlow.domain.company.service.CompanyService;
import com.seinshin.dealFlow.global.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;


/**
 * 거래상대방 API.
 * 예외 처리는 GlobalExceptionHandler가 하므로 여기에는 try-catch가 없다.
 */
@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    /** 목록+검색+페이징. 기본 : 20건, 최신 등록순 */
    @GetMapping
    public PageResponse<CompanyResponse> search(
            @ModelAttribute CompanySearchCondition cond,
            @PageableDefault(size = 20, sort="id", direction = Sort.Direction.DESC)
            Pageable pageable
            ){
        return companyService.search(cond, pageable);
    }

    @GetMapping("/{id}")
    public CompanyResponse get(@PathVariable Long id){
        return companyService.get(id);
    }

    /** 등록 성공 시 201 Created + Location 헤더 */
    @PostMapping
    public ResponseEntity<CompanyResponse> create(@Valid @RequestBody CompanyRequest req){
        CompanyResponse companyResponse = companyService.create(req);
        return ResponseEntity.created(URI.create("/api/companies/" + companyResponse.id())).body(companyResponse);
    }

    @PutMapping("/{id}")
    public CompanyResponse update(@PathVariable Long id, @Valid @RequestBody CompanyRequest req) {
        return companyService.update(id, req);
    }

    /** 삭제 성공 시 204 No Content */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        companyService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
