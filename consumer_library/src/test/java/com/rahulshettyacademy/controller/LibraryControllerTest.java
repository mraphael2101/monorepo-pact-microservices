package com.rahulshettyacademy.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

class LibraryControllerTest {
    @Test
    void fetchesCoursesOnceToCalculatePrices() throws Exception {
        LibraryController controller = spy(new LibraryController());
        controller.productPrices = new ProductsPrices();
        AllCourseDetails course = new AllCourseDetails();
        course.setPrice(10);
        doReturn(new AllCourseDetails[] { course, course, course }).when(controller).getAllCoursesDetails();

        ProductsPrices prices = controller.getProductPrices();

        assertEquals(250, prices.getBooksPrice());
        assertEquals(30, prices.getCoursesPrice());
        verify(controller, times(1)).getAllCoursesDetails();
    }
}