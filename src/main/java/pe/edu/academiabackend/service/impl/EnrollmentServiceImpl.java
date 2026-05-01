package pe.edu.academiabackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.academiabackend.model.Enrollment;
import pe.edu.academiabackend.repo.IEnrollmentRepo;
import pe.edu.academiabackend.service.IEnrollmentService;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements IEnrollmentService {

    private final IEnrollmentRepo enrollmentRepo;

    @Override
    public Enrollment save(Enrollment enrollment) throws Exception {
        return enrollmentRepo.save(enrollment);
    }
}
