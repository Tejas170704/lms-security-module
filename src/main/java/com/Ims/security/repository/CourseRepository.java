
package com.Ims.security.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.Ims.security.entity.Course;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

}
