package pe.edu.academiabackend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EnrollmentDetailDTO(

        @NotNull(message = "El ID de la matrícula es obligatorio")
        Long enrollmentId,

        @NotNull(message = "El ID del curso es obligatorio")
        Long courseId,

        @NotBlank(message = "El aula es obligatoria")
        String classRoom
) {}
