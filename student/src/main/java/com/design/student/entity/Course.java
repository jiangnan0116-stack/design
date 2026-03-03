package com.design.student.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "course")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 课程代码
     */
    @Column(name = "course_code", nullable = false, unique = true)
    private String courseCode;

    /**
     * 课程名称
     */
    @Column(name = "course_name", nullable = false)
    private String courseName;

    /**
     * 学分
     */
    private Integer credit;

    /**
     * 学时
     */
    private Integer hours;



    /**
     * 归属专业
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "major_id")
    @JsonIgnore
    private Major major;

    @Transient
    private Long majorId;

    @Transient
    private String majorName;

    @JsonProperty("code")
    public String getCourseCode() {
        return courseCode;
    }

    @JsonProperty("code")
    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    @JsonProperty("name")
    public String getCourseName() {
        return courseName;
    }

    @JsonProperty("name")
    public void setCourseName(String courseName) {
        this.courseName = courseName;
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
}
