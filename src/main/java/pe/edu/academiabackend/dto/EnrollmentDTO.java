package pe.edu.academiabackend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EnrollmentDTO(

        Long idEnrollment,

        LocalDateTime enrollmentDate,

        @NotNull(message = "El estudiante es obligatorio")
        Long studentId,

        @NotNull(message = "Los detalles son obligatorios")
        @NotEmpty(message = "Debe tener al menos un curso")
        List<EnrollmentDetailDTO> details,

        @NotNull(message = "El estado es obligatorio")
        Boolean state
) {}
