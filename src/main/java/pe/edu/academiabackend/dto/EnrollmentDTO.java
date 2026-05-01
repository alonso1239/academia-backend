package pe.edu.academiabackend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EnrollmentDTO(

        Long idEnrollment,

        @NotNull(message = "La fecha de matrícula es obligatoria")
        LocalDate enrollmentDate,

        @NotNull(message = "El estudiante es obligatorio")
        Long studentId,

        @NotNull(message = "Los detalles son obligatorios")
        @NotEmpty(message = "Debe tener al menos un curso")
        List<EnrollmentDetailDTO> details,

        @NotNull(message = "El estado es obligatorio")
        Boolean state
) {}
