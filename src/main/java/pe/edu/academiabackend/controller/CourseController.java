package pe.edu.academiabackend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.academiabackend.dto.CourseDTO;
import pe.edu.academiabackend.model.Course;
import pe.edu.academiabackend.service.ICourseService;

import java.util.List;

@RestController
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseController {

    private final ICourseService service;

    @GetMapping
    public ResponseEntity<List<CourseDTO>> findAll() throws Exception {
        List<CourseDTO> result = service.findAll().stream()
                .map(this::toDTO)
                .toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseDTO> findById(@PathVariable Long id) throws Exception {
        return ResponseEntity.ok(toDTO(service.findById(id)));
    }

    @PostMapping
    public ResponseEntity<CourseDTO> save(@Valid @RequestBody CourseDTO dto) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(service.save(toEntity(dto))));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseDTO> update(@PathVariable Long id, @Valid @RequestBody CourseDTO dto) throws Exception {
        return ResponseEntity.ok(toDTO(service.update(id, toEntity(dto))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) throws Exception {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private CourseDTO toDTO(Course c) {
        return new CourseDTO(c.getId(), c.getName(), c.getAcronym(), c.isState());
    }

    private Course toEntity(CourseDTO dto) {
        return new Course(dto.idCourse(), dto.name(), dto.acronym(), dto.state());
    }
}
