package com.siakad.service;

import com.siakad.model.CourseGrade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GradeCalculatorTest {

    private GradeCalculator gradeCalculator;

    @BeforeEach
    void setUp() {
        gradeCalculator = new GradeCalculator();
    }


// Pengujian CLASS Dengan TEST UNIT BIASA


    // 1. calculateGPA Tests
    @Test
    @DisplayName("Test 1.1: Hitung IPK dengan data valid (harus dibulatkan 2 desimal)")
    void calculateGPA_ValidData_ShouldReturnRoundedGPA() {
        // Data: (12.0 + 12.0 + 4.0) / (3 + 4 + 2) = 28.0 / 9 = 3.1111... -> 3.11
        List<CourseGrade> grades = Arrays.asList(
                new CourseGrade("A101", 3, 4.0), // 3 SKS, A (4.0)
                new CourseGrade("B202", 4, 3.0), // 4 SKS, B (3.0)
                new CourseGrade("C303", 2, 2.0)  // 2 SKS, C (2.0)
        );

        double result = gradeCalculator.calculateGPA(grades);
        assertEquals(3.11, result, "IPK harus dibulatkan menjadi 3.11");
    }

    @Test
    @DisplayName("Test 1.2: Hitung IPK dengan daftar nilai kosong, null, atau SKS nol")
    void calculateGPA_EdgeCases_ShouldReturnZero() {
        assertEquals(0.0, gradeCalculator.calculateGPA(null), "IPK harus 0.0 untuk list null");
        assertEquals(0.0, gradeCalculator.calculateGPA(Collections.emptyList()), "IPK harus 0.0 untuk list kosong");

        // Kasus total SKS nol
        List<CourseGrade> zeroCredits = Arrays.asList(
                new CourseGrade("A101", 0, 4.0),
                new CourseGrade("B202", 0, 3.0)
        );
        assertEquals(0.0, gradeCalculator.calculateGPA(zeroCredits), "IPK harus 0.0 jika total SKS nol");
    }

    @ParameterizedTest(name = "Test 1.3: Grade Point Invalid ({0}) harus melempar IllegalArgumentException")
    @ValueSource(doubles = {-0.1, 4.1})
    void calculateGPA_InvalidGradePoint_ShouldThrowException(double invalidGrade) {
        List<CourseGrade> grades = Arrays.asList(
                new CourseGrade("A101", 3, invalidGrade)
        );

        assertThrows(IllegalArgumentException.class, () -> gradeCalculator.calculateGPA(grades),
                "Harus melempar IllegalArgumentException untuk Grade Point invalid.");
    }


    // 2. determineAcademicStatus Tests (Memastikan semua jalur if-else tercakup)
    @ParameterizedTest(name = "Test 2.1: Invalid Input (GPA={0}, Semester={1}) harus melempar IllegalArgumentException")
    @CsvSource({
            "4.1, 1", // GPA > 4.0
            "3.0, 0", // Semester < 1
    })
    void determineAcademicStatus_InvalidInput_ShouldThrowException(double gpa, int semester) {
        assertThrows(IllegalArgumentException.class, () -> gradeCalculator.determineAcademicStatus(gpa, semester),
                "Harus melempar IllegalArgumentException untuk input invalid.");
    }

    @ParameterizedTest(name = "Test 2.2: Semester 1-2 (GPA={0}, Smt={1}) -> Status: {2}")
    @CsvSource({
            "2.0, 1, ACTIVE",
            "1.99, 2, PROBATION"
    })
    void determineAcademicStatus_Semester1_2_ShouldReturnCorrectStatus(double gpa, int semester, String expectedStatus) {
        assertEquals(expectedStatus, gradeCalculator.determineAcademicStatus(gpa, semester));
    }

    @ParameterizedTest(name = "Test 2.3: Semester 3-4 (GPA={0}, Smt={1}) -> Status: {2}")
    @CsvSource({
            "2.25, 3, ACTIVE",
            "2.24, 4, PROBATION", // Batas atas Probation
            "2.0, 3, PROBATION",  // Batas bawah Probation
            "1.99, 4, SUSPENDED"
    })
    void determineAcademicStatus_Semester3_4_ShouldReturnCorrectStatus(double gpa, int semester, String expectedStatus) {
        assertEquals(expectedStatus, gradeCalculator.determineAcademicStatus(gpa, semester));
    }

    @ParameterizedTest(name = "Test 2.4: Semester 5+ (GPA={0}, Smt={1}) -> Status: {2}")
    @CsvSource({
            "2.5, 5, ACTIVE",
            "2.49, 6, PROBATION", // Batas atas Probation
            "2.0, 5, PROBATION",  // Batas bawah Probation
            "1.99, 7, SUSPENDED"
    })
    void determineAcademicStatus_Semester5Plus_ShouldReturnCorrectStatus(double gpa, int semester, String expectedStatus) {
        assertEquals(expectedStatus, gradeCalculator.determineAcademicStatus(gpa, semester));
    }


    // 3. calculateMaxCredits Tests (Memastikan semua jalur if-else tercakup)
    @ParameterizedTest(name = "Test 3.1: GPA Invalid ({0}) harus melempar IllegalArgumentException")
    @ValueSource(doubles = {-0.1, 4.1})
    void calculateMaxCredits_InvalidGPA_ShouldThrowException(double invalidGpa) {
        assertThrows(IllegalArgumentException.class, () -> gradeCalculator.calculateMaxCredits(invalidGpa),
                "Harus melempar IllegalArgumentException untuk GPA invalid.");
    }

    @ParameterizedTest(name = "Test 3.2: GPA {0} -> Maks SKS {1}")
    @CsvSource({
            "3.0, 24", // IPK >= 3.0
            "2.99, 21", // IPK 2.5-2.99
            "2.5, 21",
            "2.49, 18", // IPK 2.0-2.49
            "2.0, 18",
            "1.99, 15" // IPK < 2.0
    })
    void calculateMaxCredits_ValidGPA_ShouldReturnCorrectCredits(double gpa, int expectedCredits) {
        assertEquals(expectedCredits, gradeCalculator.calculateMaxCredits(gpa));
    }
}