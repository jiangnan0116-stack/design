package com.design.student.service;

import com.design.student.entity.Major;
import com.design.student.repository.MajorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MajorService {

    private final MajorRepository majorRepository;

    public MajorService(MajorRepository majorRepository) {
        this.majorRepository = majorRepository;
    }

    public Page<Major> getAllMajors(String name, String code, String college, Pageable pageable) {
        if ((name != null && !name.trim().isEmpty())
                || (code != null && !code.trim().isEmpty())
                || (college != null && !college.trim().isEmpty())) {
            return majorRepository.findByNameCodeCollege(
                    name != null ? name : "",
                    code != null ? code : "",
                    college != null ? college : "",
                    pageable
            );
        }
        return majorRepository.findAll(pageable);
    }

    public List<Major> getAllMajorsList(String name, String code, String college) {
        Page<Major> page = getAllMajors(name, code, college, Pageable.unpaged());
        return page.getContent();
    }

    public Major saveMajor(Major major) {
        if (major.getMajorName() == null || major.getMajorName().trim().isEmpty()) {
            throw new IllegalArgumentException("专业名称不能为空");
        }
        if (majorRepository.existsByMajorName(major.getMajorName())) {
            throw new IllegalArgumentException("专业名称已存在");
        }
        if (major.getMajorCode() != null && majorRepository.existsByMajorCode(major.getMajorCode())) {
            throw new IllegalArgumentException("专业代码已存在");
        }
        return majorRepository.save(major);
    }

    public Optional<Major> getMajorById(Long id) {
        return majorRepository.findById(id);
    }

    public Major updateMajor(Long id, Major major) {
        if (!majorRepository.existsById(id)) {
            throw new IllegalArgumentException("专业不存在");
        }
        major.setId(id);
        return majorRepository.save(major);
    }

    public void deleteMajor(Long id) {
        majorRepository.deleteById(id);
    }

    public List<Object[]> getStudentStatisticsByMajor() {
        return majorRepository.getStudentCountByMajor();
    }
}
