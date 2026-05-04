package pe.edu.academiabackend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.academiabackend.dto.EnrollmentDTO;
import pe.edu.academiabackend.dto.EnrollmentDetailDTO;
import pe.edu.academiabackend.model.*;
import pe.edu.academiabackend.repo.IEnrollmentRepo;
import pe.edu.academiabackend.service.impl.EnrollmentServiceImpl;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceImplTest {

    @Mock private IEnrollmentRepo enrollmentRepo;
    @Mock private IStudentService studentService;
    @Mock private ICourseService courseService;

    @InjectMocks
    private EnrollmentServiceImpl service;

    @Test
    void getCourseStudentMap_groupsStudentsByCourse() {
        Student student1 = new Student(1L, "Jaime", "Medina", "12345678", (byte) 22);
        Student student2 = new Student(2L, "Mito", "Lopez", "87654321", (byte) 19);

        Course prog = new Course(1L, "Programación", "PROG", true);
        Course bdd  = new Course(2L, "Base de Datos", "BDD",  true);

        Enrollment e1 = new Enrollment();
        e1.setStudent(student1);
        e1.setDetails(List.of(
                new EnrollmentDetail(e1, prog, "Aula A"),
                new EnrollmentDetail(e1, bdd,  "Aula B")
        ));

        Enrollment e2 = new Enrollment();
        e2.setStudent(student2);
        e2.setDetails(List.of(
                new EnrollmentDetail(e2, prog, "Aula A")
        ));

        when(enrollmentRepo.findAll()).thenReturn(List.of(e1, e2));

        Map<String, List<String>> result = service.getCourseStudentMap();

        assertThat(result).containsOnlyKeys("Programación", "Base de Datos");
        assertThat(result.get("Programación")).containsExactlyInAnyOrder("Jaime Medina", "Mito Lopez");
        assertThat(result.get("Base de Datos")).containsExactly("Jaime Medina");
    }

    @Test
    void save_assignsCurrentDateTimeWhenEnrollmentDateIsNull() throws Exception {
        Student student = new Student(1L, "Jaime", "Medina", "12345678", (byte) 22);
        Course course   = new Course(1L, "Programación", "PROG", true);

        EnrollmentDTO dto = new EnrollmentDTO(
                null, null, 1L,
                List.of(new EnrollmentDetailDTO(null, 1L, "Aula A")),
                true
        );

        when(studentService.findById(1L)).thenReturn(student);
        when(courseService.findById(1L)).thenReturn(course);

        ArgumentCaptor<Enrollment> captor = ArgumentCaptor.forClass(Enrollment.class);
        when(enrollmentRepo.save(captor.capture())).thenAnswer(i -> i.getArgument(0));

        service.save(dto);

        assertThat(captor.getValue().getEnrollmentDate()).isNotNull();
    }

    @Test
    void save_buildsDetailsCorrectly() throws Exception {
        Student student = new Student(1L, "Jaime", "Medina", "12345678", (byte) 22);
        Course prog = new Course(1L, "Programación", "PROG", true);
        Course bdd  = new Course(2L, "Base de Datos", "BDD",  true);

        EnrollmentDTO dto = new EnrollmentDTO(
                null, null, 1L,
                List.of(
                        new EnrollmentDetailDTO(null, 1L, "Aula A"),
                        new EnrollmentDetailDTO(null, 2L, "Aula B")
                ),
                true
        );

        when(studentService.findById(1L)).thenReturn(student);
        when(courseService.findById(1L)).thenReturn(prog);
        when(courseService.findById(2L)).thenReturn(bdd);

        ArgumentCaptor<Enrollment> captor = ArgumentCaptor.forClass(Enrollment.class);
        when(enrollmentRepo.save(captor.capture())).thenAnswer(i -> i.getArgument(0));

        service.save(dto);

        Enrollment saved = captor.getValue();
        assertThat(saved.getStudent()).isEqualTo(student);
        assertThat(saved.getDetails()).hasSize(2);
        assertThat(saved.getDetails()).extracting(d -> d.getCourse().getName())
                .containsExactlyInAnyOrder("Programación", "Base de Datos");
    }
}
