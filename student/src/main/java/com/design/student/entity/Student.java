package com.design.student.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "student")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 学生姓名
     */
    @Column(nullable = false)
    private String name;

    /**
     * 学号
     */
    @Column(name = "student_no", unique = true)
    private String studentNo;

    /**
     * 性别：男 / 女
     */
    private String gender;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 入学年份
     */
    private Integer enrollYear;

    /**
     * 预计毕业年份
     */
    private Integer graduateYear;

    /**
     * 身份证号（可选）
     */
    private String idCard;
    /**
     * 专业
     */
    private String major;

    /**
     * 所属班级
     * 多个学生 -> 一个班级
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id")
    @JsonIgnore
    private ClassEntity classEntity;

    /**
     * 前端使用的班级ID
     */
    @Transient
    private Long classId;

    /**
     * 前端展示的班级名称
     */
    @Transient
    private String className;

    @JsonProperty("classId")
    public Long getClassId() {
        if (classId != null) {
            return classId;
        }
        return classEntity != null ? classEntity.getId() : null;
    }

    @JsonProperty("classId")
    public void setClassId(Long classId) {
        this.classId = classId;
    }

    @JsonProperty("className")
    public String getClassName() {
        if (className != null) {
            return className;
        }
        return classEntity != null ? classEntity.getClassName() : null;
    }

    @JsonProperty("className")
    public void setClassName(String className) {
        this.className = className;
    }
}
