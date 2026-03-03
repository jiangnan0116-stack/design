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
@Table(name = "class")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ClassEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 班级名称
     */
    @Column(nullable = false, unique = true)
    private String className;

    /**
     * 年级
     */
    private String grade;

    /**
     * 班级描述
     */
    private String description;

    /**
     * 所属专业
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "major_id")
    @JsonIgnore
    private Major major;

    /**
     * 班级学生列表
     */
    @OneToMany(mappedBy = "classEntity", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Student> students;

    /**
     * 前端使用的专业名称
     */
    @Transient
    private String majorName;

    /**
     * 前端使用的专业ID
     */
    @Transient
    private Long majorId;

    @JsonProperty("majorName")
    public String getMajorName() {
        if (majorName != null) {
            return majorName;
        }
        return major != null ? major.getMajorName() : null;
    }

    @JsonProperty("majorName")
    public void setMajorName(String majorName) {
        this.majorName = majorName;
    }

    @JsonProperty("majorId")
    public Long getMajorId() {
        if (majorId != null) {
            return majorId;
        }
        return major != null ? major.getId() : null;
    }

    @JsonProperty("majorId")
    public void setMajorId(Long majorId) {
        this.majorId = majorId;
    }

    @JsonProperty("name")
    public String getClassName() {
        return className;
    }

    @JsonProperty("name")
    @JsonAlias({"className"})
    public void setClassName(String className) {
        this.className = className;
    }
}
