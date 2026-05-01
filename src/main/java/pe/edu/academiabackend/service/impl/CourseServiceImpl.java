package pe.edu.academiabackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.academiabackend.model.Course;
import pe.edu.academiabackend.repo.ICourseRepo;
import pe.edu.academiabackend.repo.IGenericRepo;
import pe.edu.academiabackend.service.ICourseService;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl extends CRUDImpl<Course,Long> implements ICourseService {

    private final ICourseRepo courseRepo;

    @Override
    protected IGenericRepo<Course, Long> getRepo() {
        return courseRepo;
    }
}
