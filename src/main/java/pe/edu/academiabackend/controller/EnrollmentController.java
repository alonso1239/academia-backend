package pe.edu.academiabackend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.academiabackend.dto.EnrollmentDTO;
import pe.edu.academiabackend.dto.EnrollmentDetailDTO;
import pe.edu.academiabackend.model.Course;
import pe.edu.academiabackend.model.Enrollment;
import pe.edu.academiabackend.model.EnrollmentDetail;
import pe.edu.academiabackend.model.Student;
import pe.edu.academiabackend.service.ICourseService;
import pe.edu.academiabackend.service.IEnrollmentService;
import pe.edu.academiabackend.service.IStudentService;

import java.util.List;

@RestController
@RequestMapping("/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final IEnrollmentService enrollmentService;
    private final IStudentService studentService;
    private final ICourseService courseService;

    @PostMapping
    public ResponseEntity<EnrollmentDTO> save(@Valid @RequestBody EnrollmentDTO dto) throws Exception {
        Enrollment saved = enrollmentService.save(toEntity(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    private Enrollment toEntity(EnrollmentDTO dto) throws Exception {
        Student student = studentService.findById(dto.studentId());

        Enrollment enrollment = new Enrollment();
        enrollment.setId(dto.idEnrollment());
        enrollment.setEnrollmentDate(dto.enrollmentDate());
        enrollment.setStudent(student);
        enrollment.setState(dto.state());

        if (dto.details() != null) {
            List<EnrollmentDetail> details = new java.util.ArrayList<>();
            for (EnrollmentDetailDTO detailDTO : dto.details()) {
                Course course = courseService.findById(detailDTO.courseId());
                EnrollmentDetail detail = new EnrollmentDetail(enrollment, course, detailDTO.classRoom());
                details.add(detail);
            }
            enrollment.setDetails(details);
        }

        return enrollment;
    }

    private EnrollmentDTO toDTO(Enrollment e) {
        List<EnrollmentDetailDTO> details = e.getDetails() == null ? null :
                e.getDetails().stream()
                        .map(d -> new EnrollmentDetailDTO(
                                d.getEnrollment().getId(),
                                d.getCourse().getId(),
                                d.getClassRoom()))
                        .toList();

        return new EnrollmentDTO(e.getId(), e.getEnrollmentDate(), e.getStudent().getId(), details, e.isState());
    }
}
