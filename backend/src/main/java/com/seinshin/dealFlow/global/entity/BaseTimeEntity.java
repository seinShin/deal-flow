package com.seinshin.dealFlow.global.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 모든 엔티티가 상속하는 공통 부모 클래스.
 * 저장/수정 시각을 JPA Auditing이 자동으로 채운다.
 *
 * @MappedSuperclass : 테이블을 생성하지 않고 상속한 엔티티의 테이블에 컬럼만 물려줌
 * @EntityListeners(AuditingEntityListener.class) : 저장/수정 시 시간을 채워주는 리스너 연결 (@EnableJpaAuditing이 켜져 있을 때 동작)
 * 사용법: public class Company extends BaseTimeEntity { ... }
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
public  abstract class BaseTimeEntity {

    @CreatedDate
    @Column(name="created_at", nullable = false, updatable=false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name="updated_at", nullable=false)
    private LocalDateTime updatedAt;


}
