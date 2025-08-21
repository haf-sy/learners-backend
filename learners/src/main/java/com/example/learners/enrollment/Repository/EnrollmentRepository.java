package com.example.learners.enrollment.Repository;




import com.example.learners.auth.model.User;
import com.example.learners.enrollment.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, String> {

    Optional<Enrollment> findByPaystackReference(String reference);
    List<Enrollment> findByLearner(User learner);
}

