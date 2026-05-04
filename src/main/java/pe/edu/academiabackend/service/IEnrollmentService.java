package pe.edu.academiabackend.service;

import pe.edu.academiabackend.dto.EnrollmentDTO;
import pe.edu.academiabackend.model.Enrollment;

import java.util.List;
import java.util.Map;

public interface IEnrollmentService {

    Enrollment save(EnrollmentDTO dto) throws Exception;

    Map<String, List<String>> getCourseStudentMap();
}
