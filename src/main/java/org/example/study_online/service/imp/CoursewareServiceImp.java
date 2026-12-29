package org.example.study_online.service.imp;

import org.example.study_online.entity.Courseware;
import org.example.study_online.repository.CoursewareRepository;
import org.example.study_online.service.CoursewareService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CoursewareServiceImp implements CoursewareService {

    @Autowired
    private CoursewareRepository coursewareRepository;

    @Override
    public List<Courseware> listByCourse(Long courseId) {
        return coursewareRepository.findByCourseIdOrderByUploadTimeDesc(courseId);
    }

    @Override
    public Optional<Courseware> findById(Long id) {
        return coursewareRepository.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        coursewareRepository.deleteById(id);
    }

    @Override
    public Courseware save(Courseware courseware) {
        return coursewareRepository.save(courseware);
    }
}
