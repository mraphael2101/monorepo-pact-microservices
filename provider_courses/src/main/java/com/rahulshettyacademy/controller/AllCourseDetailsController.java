package com.rahulshettyacademy.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.rahulshettyacademy.repository.CoursesRepository;


@RestController
public class AllCourseDetailsController {


@Autowired
CoursesRepository repository;



@CrossOrigin
	@GetMapping("/allCourseDetails")
	public List<AllCourseData> GetCourses()
	{

	return repository.findAll();
		
		
	}


@CrossOrigin
@GetMapping("/getCourseByName/{name}")
public AllCourseData getBookById(@PathVariable(value="name")String name)
{
	return repository.findById(name)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
}
	
	
	
	
	
}
