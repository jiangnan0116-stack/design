package com.design.student.service;

import com.design.student.entity.ClassEntity;
import com.design.student.entity.Major;
import com.design.student.repository.ClassRepository;
import com.design.student.repository.MajorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClassService {

    private final ClassRepository classRepository;
    private final MajorRepository majorRepository;

    public ClassService(ClassRepository classRepository, MajorRepository majorRepository) {
        this.classRepository = classRepository;
        this.majorRepository = majorRepository;
    }

    public Page<ClassEntity> getAllClasses(String name, String grade, String majorName, String college, Pageable pageable) {
        String safeName = name != null ? name : "";
        String safeGrade = grade != null ? grade : "";
        String safeMajorName = majorName != null ? majorName : "";
        String safeCollege = college != null ? college : "";

        boolean hasFilters = (!safeName.trim().isEmpty())
                || (!safeGrade.trim().isEmpty())
                || (!safeMajorName.trim().isEmpty())
                || (!safeCollege.trim().isEmpty());

        if (!hasFilters) {
            return classRepository.findAll(pageable);
        }

        if (!safeCollege.trim().isEmpty()) {
            List<Long> majorIds = majorRepository.findIdsByCollege(safeCollege);
            if (majorIds.isEmpty()) {
                return Page.empty(pageable);
            }
            return classRepository.findByNameGradeMajorNameAndMajorIds(
                    safeName, safeGrade, safeMajorName, majorIds, pageable
            );
        }

        List<Long> allMajorIds = majorRepository.findIdsByCollege("");
        if (allMajorIds.isEmpty()) {
            return Page.empty(pageable);
        }
        return classRepository.findByNameGradeMajorNameAndMajorIds(
                safeName, safeGrade, safeMajorName, allMajorIds, pageable
        );
    }

    public List<ClassEntity> getAllClassesList(String name, String grade, String majorName, String college) {
        Page<ClassEntity> page = getAllClasses(name, grade, majorName, college, Pageable.unpaged());
        return page.getContent();
    }

    public ClassEntity saveClass(ClassEntity classEntity) {
        if (classEntity.getClassName() == null || classEntity.getClassName().trim().isEmpty()) {
            throw new IllegalArgumentException("班级名称不能为空");
        }
        if (classRepository.existsByClassName(classEntity.getClassName())) {
            throw new IllegalArgumentException("班级名称已存在");
        }
        applyMajorMapping(classEntity);
        return classRepository.save(classEntity);
    }

    public Optional<ClassEntity> getClassById(Long id) {
        return classRepository.findById(id);
    }

    public ClassEntity updateClass(Long id, ClassEntity classEntity) {
        if (!classRepository.existsById(id)) {
            throw new IllegalArgumentException("班级不存在");
        }
        classEntity.setId(id);
        applyMajorMapping(classEntity);
        return classRepository.save(classEntity);
    }

    public void deleteClass(Long id) {
        classRepository.deleteById(id);
    }

    public List<ClassEntity> getClassesByMajor(Long majorId) {
        return classRepository.findByMajorId(majorId);
    }

    public List<Object[]> getClassStatistics() {
        return classRepository.getStudentCountByClass();
    }

    private void applyMajorMapping(ClassEntity classEntity) {
        if (classEntity.getMajorId() != null) {
            Major major = majorRepository.findById(classEntity.getMajorId())
                    .orElseThrow(() -> new IllegalArgumentException("专业不存在"));
            classEntity.setMajor(major);
            return;
        }
        String majorName = classEntity.getMajorName();
        if (majorName != null && !majorName.trim().isEmpty()) {
            Major major = majorRepository.findByMajorName(majorName);
            if (major == null) {
                throw new IllegalArgumentException("专业不存在");
            }
            classEntity.setMajor(major);
        }
    }
}
