package pe.edu.academiabackend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@IdClass(EnrollmentDetailPK.class)
public class EnrollmentDetail {

    @Id
    private Enrollment enrollment;

    @Id
    private Course course;

    private String classRoom;


}
