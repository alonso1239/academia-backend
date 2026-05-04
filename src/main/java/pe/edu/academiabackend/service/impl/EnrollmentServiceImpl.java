package pe.edu.academiabackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.academiabackend.dto.EnrollmentDTO;
import pe.edu.academiabackend.dto.EnrollmentDetailDTO;
import pe.edu.academiabackend.model.Course;
import pe.edu.academiabackend.model.Enrollment;
import pe.edu.academiabackend.model.EnrollmentDetail;
import pe.edu.academiabackend.model.Student;
import pe.edu.academiabackend.repo.IEnrollmentRepo;
import pe.edu.academiabackend.service.ICourseService;
import pe.edu.academiabackend.service.IEnrollmentService;
import pe.edu.academiabackend.service.IStudentService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements IEnrollmentService {

    private final IEnrollmentRepo enrollmentRepo;
    private final IStudentService studentService;
    private final ICourseService courseService;

    @Override
    public Enrollment save(EnrollmentDTO dto) throws Exception {
        Student student = studentService.findById(dto.studentId());

        Enrollment enrollment = new Enrollment();
        enrollment.setEnrollmentDate(dto.enrollmentDate() != null ? dto.enrollmentDate() : LocalDateTime.now());
        enrollment.setStudent(student);
        enrollment.setState(dto.state());

        if (dto.details() != null) {
            List<EnrollmentDetail> details = new ArrayList<>();
            for (EnrollmentDetailDTO detailDTO : dto.details()) {
                Course course = courseService.findById(detailDTO.courseId());
                details.add(new EnrollmentDetail(enrollment, course, detailDTO.classRoom()));
            }
            enrollment.setDetails(details);
        }

        return enrollmentRepo.save(enrollment);
    }

    @Override
    public Map<String, List<String>> getCourseStudentMap() {
        return enrollmentRepo.findAll().stream()
                .flatMap(enrollment -> enrollment.getDetails().stream()
                        .map(detail -> Map.entry(
                                detail.getCourse().getName(),
                                enrollment.getStudent().getName() + " " + enrollment.getStudent().getLastName()
                        ))
                )
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())
                ));
    }
}
