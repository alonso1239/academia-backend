package pe.edu.academiabackend.dto;

import jakarta.validation.constraints.*;

public record StudentDTO(

        Long idStudent,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 50)
        String name,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(min = 3, max = 50)
        String lastName,

        @NotBlank(message = "El DNI es obligatorio")
        @Size(min = 3, max = 8)
        @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "El DNI solo puede contener números y letras")
        String document,

        @NotNull(message = "La edad es obligatoria")
        @Positive(message = "La edad debe ser positiva")
        Byte age
) {
}
