package com.design.student.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Data
@Entity
@Table(name = "major")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Major {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 专业名称
     */
    @Column(nullable = false, unique = true)
    private String majorName;

    /**
     * 专业代码
     */
    @Column(unique = true)
    private String majorCode;

    /**
     * 所属学院
     */
    private String college;

    /**
     * 专业描述
     */
    private String description;

    /**
     * 该专业下的班级列表
     */
    @OneToMany(mappedBy = "major", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<ClassEntity> classes;

    @JsonProperty("name")
    public String getMajorName() {
        return majorName;
    }

    @JsonProperty("name")
    @JsonAlias({"majorName"})
    public void setMajorName(String majorName) {
        this.majorName = majorName;
    }

    @JsonProperty("code")
    public String getMajorCode() {
        return majorCode;
    }

    @JsonProperty("code")
    @JsonAlias({"majorCode"})
    public void setMajorCode(String majorCode) {
        this.majorCode = majorCode;
    }

    @JsonProperty("college")
    public String getCollege() {
        return college;
    }

    @JsonProperty("college")
    public void setCollege(String college) {
        this.college = college;
    }
}
