package pe.edu.academiabackend.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.EqualsAndHashCode;

@Embeddable
@EqualsAndHashCode
public class EnrollmentDetailPK {
    @ManyToOne
    @JoinColumn(nullable = false, name = "course_id", foreignKey = @ForeignKey(name = "ENROLLMENT_DETAIL_COURSE"))
    private Course course;

    @ManyToOne
    @JoinColumn(nullable = false, name = "enrollment_id", foreignKey = @ForeignKey(name = "ENROLLMENT_DETAIL_ENR"))
    private Enrollment enrollment;
}
