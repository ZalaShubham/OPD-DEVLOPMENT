package com.opd.repository;

import com.opd.entity.Patient;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    @Query("select p from Patient p where lower(p.name) like lower(concat('%', :keyword, '%')) "
            + "or p.phone like concat('%', :keyword, '%') order by p.id desc")
    List<Patient> search(@Param("keyword") String keyword);
}
