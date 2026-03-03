package com.design.student.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(
        name = "student_course",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "course_id"})
)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class StudentCourse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 成绩
     */
    private Double score;

    /**
     * 绩点
     */
    private Double gradePoint;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    @JsonIgnore
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    @JsonIgnore
    private Course course;

    @Transient
    private Long studentId;

    @Transient
    private Long courseId;

    @Transient
    private String studentName;

    @Transient
    private String courseName;

    @JsonProperty("studentId")
    public Long getStudentId() {
        if (studentId != null) {
            return studentId;
        }
        return student != null ? student.getId() : null;
    }

    @JsonProperty("studentId")
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    @JsonProperty("courseId")
    public Long getCourseId() {
        if (courseId != null) {
            return courseId;
        }
        return course != null ? course.getId() : null;
    }

    @JsonProperty("courseId")
    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    @JsonProperty("studentName")
    public String getStudentName() {
        if (studentName != null) {
            return studentName;
        }
        return student != null ? student.getName() : null;
    }

    @JsonProperty("studentName")
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    @JsonProperty("courseName")
    public String getCourseName() {
        if (courseName != null) {
            return courseName;
        }
        return course != null ? course.getCourseName() : null;
    }

    @JsonProperty("courseName")
    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }
}
