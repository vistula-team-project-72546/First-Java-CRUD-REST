package pl.vistula.crud;
import jakarta.validation.constraints.*;
public record CustomerInput(
 @NotBlank @Size(max = 80) String firstName,
 @NotBlank @Size(max = 80) String lastName,
 @NotBlank @Email @Size(max = 254) String email
) {}
