package pe.edu.academiabackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CourseDTO(

        Long idCourse,

        @NotBlank(message = "El nombre es obligatorio")
        String name,

        @NotBlank(message = "Las siglas son obligatorias")
        @Size(min = 3, max = 10)
        @Pattern(regexp = "^[A-Z0-9]+$", message = "Las siglas deben ser mayúsculas")
        String acronym,

        @NotNull(message = "El estado es obligatorio")
        Boolean state
) {
}
