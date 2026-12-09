package com.udayan.hirehub.repository;

import com.udayan.hirehub.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    // Pass an empty string to match everything for that field.
    @Query("""
           SELECT j FROM Job j
           WHERE LOWER(j.title) LIKE LOWER(CONCAT('%', :title, '%'))
             AND LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))
           ORDER BY j.postedAt DESC
           """)
    List<Job> search(@Param("title") String title, @Param("location") String location);
}
