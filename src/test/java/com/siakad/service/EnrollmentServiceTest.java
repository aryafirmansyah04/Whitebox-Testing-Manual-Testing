package com.siakad.service;

import com.siakad.exception.*;
import com.siakad.model.Course;
import com.siakad.model.Enrollment;
import com.siakad.model.Student;
import com.siakad.repository.CourseRepository;
import com.siakad.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Pengujian CLASS EnrollmentService Dengan Pengujian Stub & Mock

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    // Mocking Dependencies
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private NotificationService notificationService;
    @Mock
    private GradeCalculator gradeCalculator;

    // Injecting Mocks ke EnrollmentService
    @InjectMocks
    private EnrollmentService enrollmentService;

    // Dummy Data
    private Student activeStudent;
    private Student suspendedStudent;
    private Course availableCourse;
    private Course fullCourse;
    private Course prereqCourse;

    @BeforeEach
    void setUp() {
        // Setup Active Student
        activeStudent = new Student("S001", "Ani", "ani@mail.com", "TI", 4, 3.5, "ACTIVE");

        // Setup Suspended Student (Status SUSPENDED untuk menguji pengecualian)
        suspendedStudent = new Student("S002", "Budi", "budi@mail.com", "TI", 5, 1.5, "SUSPENDED");

        // Setup Available Course (Capacity 5, Enrolled 3)
        availableCourse = new Course("K101", "P.O.O.", 3, 5, 3, "Dosen X");
        availableCourse.setPrerequisites(Collections.emptyList());

        // Setup Full Course (Capacity 5, Enrolled 5)
        fullCourse = new Course("K102", "Jaringan", 3, 5, 5, "Dosen Y");

        // Setup Course with Prerequisites (Requires K103)
        prereqCourse = new Course("K201", "AI", 3, 5, 0, "Dosen Z");
        prereqCourse.addPrerequisite("K103");
    }


    // 1. enrollCourse Tests ( Pendaftaran Mata Kuliah )
    @Test
    @DisplayName("Test 1.1: Pendaftaran Berhasil (Happy Path)")
    void enrollCourse_Success() {
        // Stubbing: Semua kondisi harus terpenuhi
        when(studentRepository.findById(activeStudent.getStudentId())).thenReturn(activeStudent);
        when(courseRepository.findByCourseCode(availableCourse.getCourseCode())).thenReturn(availableCourse);
        when(courseRepository.isPrerequisiteMet(activeStudent.getStudentId(), availableCourse.getCourseCode())).thenReturn(true);

        // Call Method
        Enrollment enrollment = enrollmentService.enrollCourse(activeStudent.getStudentId(), availableCourse.getCourseCode());

        // Assertion
        assertNotNull(enrollment, "Enrollment object tidak boleh null");
        assertEquals("APPROVED", enrollment.getStatus(), "Status enrollment harus APPROVED");
        assertEquals(4, availableCourse.getEnrolledCount(), "Jumlah peserta harus bertambah (3 -> 4)");

        // Verification: Memastikan side effect Notification Service dilakukan
        verify(courseRepository, times(1)).update(availableCourse);
        verify(notificationService, times(1)).sendEmail(
                eq(activeStudent.getEmail()),
                eq("Enrollment Confirmation"),
                contains("P.O.O.")
        );
    }

    @Test
    @DisplayName("Test 1.2: Gagal - Mahasiswa tidak ditemukan (StudentNotFoundException)")
    void enrollCourse_StudentNotFound_ShouldThrowException() {
        when(studentRepository.findById(anyString())).thenReturn(null);

        assertThrows(StudentNotFoundException.class,
                () -> enrollmentService.enrollCourse("S999", availableCourse.getCourseCode()),
                "Harus melempar StudentNotFoundException");
    }

    @Test
    @DisplayName("Test 1.3: Gagal - Mahasiswa SUSPENDED (EnrollmentException)")
    void enrollCourse_StudentSuspended_ShouldThrowException() {
        when(studentRepository.findById(suspendedStudent.getStudentId())).thenReturn(suspendedStudent);

        assertThrows(EnrollmentException.class,
                () -> enrollmentService.enrollCourse(suspendedStudent.getStudentId(), availableCourse.getCourseCode()),
                "Harus melempar EnrollmentException");
    }

    @Test
    @DisplayName("Test 1.4: Gagal - Mata Kuliah tidak ditemukan (CourseNotFoundException)")
    void enrollCourse_CourseNotFound_ShouldThrowException() {
        when(studentRepository.findById(activeStudent.getStudentId())).thenReturn(activeStudent);
        when(courseRepository.findByCourseCode(anyString())).thenReturn(null);

        assertThrows(CourseNotFoundException.class,
                () -> enrollmentService.enrollCourse(activeStudent.getStudentId(), "K999"),
                "Harus melempar CourseNotFoundException");
    }

    @Test
    @DisplayName("Test 1.5: Gagal - Mata Kuliah sudah penuh (CourseFullException)")
    void enrollCourse_CourseIsFull_ShouldThrowException() {
        when(studentRepository.findById(activeStudent.getStudentId())).thenReturn(activeStudent);
        when(courseRepository.findByCourseCode(fullCourse.getCourseCode())).thenReturn(fullCourse);

        assertThrows(CourseFullException.class,
                () -> enrollmentService.enrollCourse(activeStudent.getStudentId(), fullCourse.getCourseCode()),
                "Harus melempar CourseFullException");
    }

    @Test
    @DisplayName("Test 1.6: Gagal - Prasyarat tidak terpenuhi (PrerequisiteNotMetException)")
    void enrollCourse_PrerequisiteNotMet_ShouldThrowException() {
        when(studentRepository.findById(activeStudent.getStudentId())).thenReturn(activeStudent);
        when(courseRepository.findByCourseCode(prereqCourse.getCourseCode())).thenReturn(prereqCourse);
        when(courseRepository.isPrerequisiteMet(activeStudent.getStudentId(), prereqCourse.getCourseCode())).thenReturn(false);

        assertThrows(PrerequisiteNotMetException.class,
                () -> enrollmentService.enrollCourse(activeStudent.getStudentId(), prereqCourse.getCourseCode()),
                "Harus melempar PrerequisiteNotMetException");
    }

    // 2. validateCreditLimit Tests ( Pengambilan SKS )
    @Test
    @DisplayName("Test 2.1: Validasi SKS - Mahasiswa tidak ditemukan")
    void validateCreditLimit_StudentNotFound_ShouldThrowException() {
        when(studentRepository.findById(anyString())).thenReturn(null);

        assertThrows(StudentNotFoundException.class,
                () -> enrollmentService.validateCreditLimit("S999", 24),
                "Harus melempar StudentNotFoundException");
    }

    @Test
    @DisplayName("Test 2.2: Validasi SKS - Credit di dalam batas (True)")
    void validateCreditLimit_WithinLimit_ShouldReturnTrue() {
        // Student GPA 3.5 -> Max SKS 24
        when(studentRepository.findById(activeStudent.getStudentId())).thenReturn(activeStudent);
        when(gradeCalculator.calculateMaxCredits(activeStudent.getGpa())).thenReturn(24); // Stub GradeCalculator

        assertTrue(enrollmentService.validateCreditLimit(activeStudent.getStudentId(), 21),
                "Harus True karena 21 SKS <= 24 SKS");
    }

    @Test
    @DisplayName("Test 2.3: Validasi SKS - Credit melebihi batas (False)")
    void validateCreditLimit_ExceedsLimit_ShouldReturnFalse() {
        // Student GPA 3.5 -> Max SKS 24
        when(studentRepository.findById(activeStudent.getStudentId())).thenReturn(activeStudent);
        when(gradeCalculator.calculateMaxCredits(activeStudent.getGpa())).thenReturn(24); // Stub GradeCalculator

        assertFalse(enrollmentService.validateCreditLimit(activeStudent.getStudentId(), 25),
                "Harus False karena 25 SKS > 24 SKS");
    }

    // 3. dropCourse Tests ( Pembatalan Pendaftaran )
    @Test
    @DisplayName("Test 3.1: Drop Course Berhasil")
    void dropCourse_Success() {
        availableCourse.setEnrolledCount(3); // Awal 3 peserta

        // Stubbing
        when(studentRepository.findById(activeStudent.getStudentId())).thenReturn(activeStudent);
        when(courseRepository.findByCourseCode(availableCourse.getCourseCode())).thenReturn(availableCourse);

        // Call Method
        enrollmentService.dropCourse(activeStudent.getStudentId(), availableCourse.getCourseCode());

        // Assertion
        assertEquals(2, availableCourse.getEnrolledCount(), "Jumlah peserta mata kuliah harus berkurang menjadi 2");

        // Verification
        verify(courseRepository, times(1)).update(availableCourse);
        verify(notificationService, times(1)).sendEmail(
                eq(activeStudent.getEmail()),
                eq("Course Drop Confirmation"),
                contains("P.O.O.")
        );
    }

    @Test
    @DisplayName("Test 3.2: Drop Course Gagal - Mahasiswa tidak ditemukan")
    void dropCourse_StudentNotFound_ShouldThrowException() {
        when(studentRepository.findById(anyString())).thenReturn(null);

        assertThrows(StudentNotFoundException.class,
                () -> enrollmentService.dropCourse("S999", availableCourse.getCourseCode()));
    }

    @Test
    @DisplayName("Test 3.3: Drop Course Gagal - Mata Kuliah tidak ditemukan")
    void dropCourse_CourseNotFound_ShouldThrowException() {
        when(studentRepository.findById(activeStudent.getStudentId())).thenReturn(activeStudent);
        when(courseRepository.findByCourseCode(anyString())).thenReturn(null);

        assertThrows(CourseNotFoundException.class,
                () -> enrollmentService.dropCourse(activeStudent.getStudentId(), "K999"));
    }
}