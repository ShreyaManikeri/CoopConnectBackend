package com.coop_connect.entities;

import com.coop_connect.enums.SocietyLevel;
import com.coop_connect.enums.SocietyStatus;

//public class CooperativeSociety {
//
//}
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cooperative_societies")
@Getter
@Setter
@NoArgsConstructor
public class CooperativeSociety {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Self-referencing relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_society_id")
    private CooperativeSociety parentSociety;

    @Column(nullable = false)
    private String name;

    @Column(name = "reg_no", unique = true)
    private String registrationNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SocietyLevel level;

    private String city;

    private String pincode;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SocietyStatus status;
}