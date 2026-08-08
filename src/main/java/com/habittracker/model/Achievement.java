package com.habittracker.model;

import jakarta.persistence.*;

@Entity
@Table(name = "achievements")
public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    private String description;

    private String icon;

    @Column(nullable = false)
    private Integer xpReward = 0;

    @Column(nullable = false)
    private Integer gemReward = 0;

    public Achievement() {}

    public Achievement(String code, String name, String description, String icon, Integer xpReward, Integer gemReward) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.xpReward = xpReward;
        this.gemReward = gemReward;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getIcon() { return icon; }
    public Integer getXpReward() { return xpReward; }
    public Integer getGemReward() { return gemReward; }
}
