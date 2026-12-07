package com.seinshin.dealFlow.domain.company.entity;


import com.seinshin.dealFlow.global.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 거래상대방(기업).
 *
 * - setter를 두지 않고, 값 변경은 create()/update() 메서드로만 한다.
 *   → "어디서 값이 바뀌는지"가 한 곳에 모여서 추적하기 쉽다.
 * - 기본 생성자는 JPA용이라 protected로 막아 둔다.
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name="companies")
public class Company extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length =100)
    private String name;

    /** 하이픈 없이 숫자 10자리 */
    @Column(name = "biz_reg_no", nullable = false, unique = true, length = 10)
    private String bizRegNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "company_type", nullable = false, length = 20)
    private CompanyType companyType;

    @Column(name = "credit_grade", length = 10)
    private String creditGrade;

    @Column(name = "contact_name", length = 50)
    private String contactName;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(length = 1000)
    private String memo;

    public static Company create(String name, String bizRegNo, CompanyType companyType,
                                 String creditGrade, String contactName, String contactPhone, String memo) {
        Company company = new Company();
        company.apply(name, bizRegNo, companyType, creditGrade, contactName, contactPhone, memo);
        return company;
    }

    public void update(String name, String bizRegNo, CompanyType companyType,
                       String creditGrade, String contactName, String contactPhone, String memo) {
        apply(name, bizRegNo, companyType, creditGrade, contactName, contactPhone, memo);
    }

    private void apply(String name, String bizRegNo, CompanyType companyType,
                       String creditGrade, String contactName, String contactPhone, String memo) {
        this.name = name;
        this.bizRegNo = bizRegNo;
        this.companyType = companyType;
        this.creditGrade = creditGrade;
        this.contactName = contactName;
        this.contactPhone = contactPhone;
        this.memo = memo;
    }
}
