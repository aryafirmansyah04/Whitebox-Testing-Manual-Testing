package com.siakad.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;


import static org.junit.jupiter.api.Assertions.*;

/**
 * Test untuk memastikan Coverage 100% pada semua Model Class
 */
class ModelTest {

    @Test
    @DisplayName("Test 1.1: Student - Test Constructor, Getters, dan Setters")
    void testStudentModel() {
        // Inisialisasi menggunakan No-arg Constructor
        Student student = new Student();

        // Testing Setters
        student.setStudentId("S003");
        student.setName("Arya");
        student.setEmail("Arya@mail.com");
        student.setMajor("Hukum"); // <--- MENCAPAI setMajor()
        student.setSemester(3);    // <--- MENCAPAI setSemester()
        student.setGpa(3.8);
        student.setAcademicStatus("ACTIVE");

        // Testing Getters (Memastikan semua getter dipanggil)
        assertEquals("S003", student.getStudentId());
        assertEquals("Arya", student.getName());
        assertEquals("Arya@mail.com", student.getEmail());
        assertEquals("Hukum", student.getMajor());      // <--- MENCAPAI getMajor()
        assertEquals(3, student.getSemester());        // <--- MENCAPAI getSemester()
        assertEquals(3.8, student.getGpa());
        assertEquals("ACTIVE", student.getAcademicStatus());

        // Test Full-arg Constructor
        Student student2 = new Student("S004", "Dodi", "dodi@mail.com", "Teknik", 1, 3.0, "PROBATION");
        assertEquals("Dodi", student2.getName());
    }


    @Test
    @DisplayName("Test 2.1: CourseGrade - Test Constructor, Getters, dan Setters")
    void testCourseGradeModel() {
        // Test Constructor 1 (No-arg + Setters)
        CourseGrade grade1 = new CourseGrade();
        grade1.setCourseCode("MK01");
        grade1.setCredits(3);
        grade1.setGradePoint(4.0);

        assertEquals("MK01", grade1.getCourseCode());
        assertEquals(3, grade1.getCredits());
        assertEquals(4.0, grade1.getGradePoint());

        // Test Constructor 2 (Full-arg)
        CourseGrade grade2 = new CourseGrade("MK02", 2, 3.5);
        assertEquals(2, grade2.getCredits());
        assertEquals(3.5, grade2.getGradePoint());
    }



    @Test
    @DisplayName("Test 3.1: Course - Test Constructor, Getters, Setters, dan Prerequisites (100% Coverage)")
    void testCourseModel() {
        // 1. Inisialisasi menggunakan No-arg Constructor
        Course course = new Course();

        // 2. Testing Setters (Mencakup setCourseName dan setCredits)
        course.setCourseCode("K101");
        course.setCourseName("Pemrograman Web");
        course.setCredits(4);
        course.setCapacity(50);
        course.setEnrolledCount(40);
        course.setLecturer("Prof. Budi");

        // 3. Testing Getters (Mencakup semua getter)
        assertEquals("K101", course.getCourseCode());
        assertEquals("Pemrograman Web", course.getCourseName());
        assertEquals(4, course.getCredits());
        assertEquals(50, course.getCapacity());
        assertEquals(40, course.getEnrolledCount());
        assertEquals("Prof. Budi", course.getLecturer());

        // 4. Test Prereq handling (Mencakup setPrerequisites dan addPrerequisite)

        // Branch 1: Menguji addPrerequisite saat prerequisites diset null (walaupun constructor sudah menginisialisasi)
        course.setPrerequisites(null);
        course.addPrerequisite("Pra1");
        assertEquals(1, course.getPrerequisites().size());

        // Branch 2: Menguji addPrerequisite pada list yang sudah ada (list ini sekarang Mutable karena diinisiasi di addPrerequisite)
        course.addPrerequisite("Pra2");
        assertEquals(2, course.getPrerequisites().size());

        // 5. Test Full-arg Constructor (Hanya untuk coverage constructor)
        Course course2 = new Course("K102", "DDP", 4, 30, 20, "Prof. Cici");
        assertNotNull(course2.getPrerequisites(), "Constructor harus menginisialisasi list prerequisites.");
        assertEquals(0, course2.getPrerequisites().size());

        // JANGAN memanggil setPrerequisites(Collections.emptyList()) diikuti addPrerequisite()
        // karena akan menyebabkan UnsupportedOperationException.
    }


    @Test
    @DisplayName("Test 4.1: Enrollment - Test Constructor, Getters, dan Setters (100% Coverage)")
    void testEnrollmentModel() {
        LocalDateTime now = LocalDateTime.now();

        // Inisialisasi menggunakan No-arg Constructor
        Enrollment enrollment = new Enrollment();

        // Testing Setters
        enrollment.setEnrollmentId("E001");
        enrollment.setStudentId("S001");       // <--- MENCAPAI setStudentId()
        enrollment.setCourseCode("K101");      // <--- MENCAPAI setCourseCode()
        enrollment.setEnrollmentDate(now);
        enrollment.setStatus("PENDING");

        // Testing Getters (Memastikan semua getter dipanggil)
        assertEquals("E001", enrollment.getEnrollmentId());
        assertEquals("S001", enrollment.getStudentId());       // <--- MENCAPAI getStudentId()
        assertEquals("K101", enrollment.getCourseCode());      // <--- MENCAPAI getCourseCode()
        assertEquals(now, enrollment.getEnrollmentDate());
        assertEquals("PENDING", enrollment.getStatus());

        // Test Full-arg Constructor
        Enrollment enrollment2 = new Enrollment("E002", "S002", "K102", now.minusDays(1), "APPROVED");
        assertEquals("E002", enrollment2.getEnrollmentId());
    }
}