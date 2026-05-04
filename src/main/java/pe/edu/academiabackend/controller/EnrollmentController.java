package pe.edu.academiabackend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.academiabackend.dto.EnrollmentDTO;
import pe.edu.academiabackend.dto.EnrollmentDetailDTO;
import pe.edu.academiabackend.model.Enrollment;
import pe.edu.academiabackend.service.IEnrollmentService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final IEnrollmentService enrollmentService;

    @GetMapping("/courses-students")
    public ResponseEntity<Map<String, List<String>>> getCourseStudentMap() {
        return ResponseEntity.ok(enrollmentService.getCourseStudentMap());
    }

    @PostMapping
    public ResponseEntity<EnrollmentDTO> save(@Valid @RequestBody EnrollmentDTO dto) throws Exception {
        Enrollment saved = enrollmentService.save(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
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
