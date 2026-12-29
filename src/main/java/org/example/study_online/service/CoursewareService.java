package org.example.study_online.service;

import org.example.study_online.entity.Courseware;

import java.util.List;
import java.util.Optional;

public interface CoursewareService {

    List<Courseware> listByCourse(Long courseId);

    Optional<Courseware> findById(Long id);

    void deleteById(Long id);

    Courseware save(Courseware courseware);

}
