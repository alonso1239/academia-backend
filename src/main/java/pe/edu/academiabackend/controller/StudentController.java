package pe.edu.academiabackend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.academiabackend.dto.StudentDTO;
import pe.edu.academiabackend.model.Student;
import pe.edu.academiabackend.service.IStudentService;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/students")
@RequiredArgsConstructor
public class StudentController {

    private final IStudentService service;

    @GetMapping
    public ResponseEntity<List<StudentDTO>> findAll() throws Exception {
        List<StudentDTO> result = service.findAll().stream()
                .map(this::toDTO)
                .toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDTO> findById(@PathVariable Long id) throws Exception {
        return ResponseEntity.ok(toDTO(service.findById(id)));
    }

    @PostMapping
    public ResponseEntity<StudentDTO> save(@Valid @RequestBody StudentDTO dto) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(service.save(toEntity(dto))));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentDTO> update(@PathVariable Long id, @Valid @RequestBody StudentDTO dto) throws Exception {
        return ResponseEntity.ok(toDTO(service.update(id, toEntity(dto))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) throws Exception {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/sorted-by-age")
    public ResponseEntity<List<StudentDTO>> findAllSortedByAge() throws Exception {
        List<StudentDTO> result = service.findAll().stream()
                .sorted(Comparator.comparingInt(Student::getAge).reversed())
                .map(this::toDTO)
                .toList();
        return ResponseEntity.ok(result);
    }

    private StudentDTO toDTO(Student s) {
        return new StudentDTO(s.getId(), s.getName(), s.getLastName(), s.getDocument(), s.getAge());
    }

    private Student toEntity(StudentDTO dto) {
        return new Student(dto.idStudent(), dto.name(), dto.lastName(), dto.document(), dto.age());
    }
}
