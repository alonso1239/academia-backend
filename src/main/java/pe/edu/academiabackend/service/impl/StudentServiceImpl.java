package pe.edu.academiabackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.academiabackend.model.Student;
import pe.edu.academiabackend.repo.IGenericRepo;
import pe.edu.academiabackend.repo.IStudentRepo;
import pe.edu.academiabackend.service.IStudentService;


@Service
@RequiredArgsConstructor
public class StudentServiceImpl extends CRUDImpl<Student, Long> implements IStudentService {

    private final IStudentRepo studentRepo;

    @Override
    protected IGenericRepo<Student, Long> getRepo() {
        return studentRepo;
    }
}
