
package com.futurepath.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CourseFinderController {

    @GetMapping("/student/course-finder")
    public String courseFinder() {
        return "course-finder";
    }

    @GetMapping("/student/college-finder")
    public String collegeFinder() {
        return "college-finder";
    }
}
