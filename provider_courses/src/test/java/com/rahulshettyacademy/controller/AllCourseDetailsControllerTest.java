package com.rahulshettyacademy.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.rahulshettyacademy.repository.CoursesRepository;

class AllCourseDetailsControllerTest {
    private final CoursesRepository repository = mock(CoursesRepository.class);
    private final AllCourseDetailsController controller = new AllCourseDetailsController();

    AllCourseDetailsControllerTest() {
        controller.repository = repository;
    }

    @Test
    void returnsCourseWhenPresent() {
        AllCourseData course = new AllCourseData();
        when(repository.findById("Appium")).thenReturn(Optional.of(course));
        assertSame(course, controller.getBookById("Appium"));
    }

    @Test
    void returnsNotFoundWhenCourseIsMissing() {
        when(repository.findById("Appium")).thenReturn(Optional.empty());
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.getBookById("Appium"));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatus());
    }

    @Test
    void propagatesRepositoryFailures() {
        when(repository.findById("Appium")).thenThrow(new IllegalStateException("database unavailable"));
        assertThrows(IllegalStateException.class, () -> controller.getBookById("Appium"));
    }
}