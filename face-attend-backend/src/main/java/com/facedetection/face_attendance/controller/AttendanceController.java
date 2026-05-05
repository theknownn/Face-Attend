package com.facedetection.face_attendance.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.facedetection.face_attendance.entity.AttendanceReport;
import com.facedetection.face_attendance.service.AttendanceService;


@RestController
@RequestMapping("/api/attendance")
@CrossOrigin(origins = "*")
public class AttendanceController {

    @Autowired
    private AttendanceService service;

    @PostMapping("/mark")
    public String markAttendance(@RequestBody Map<String, Integer> request) {
        Integer userId = request.get("userId");
        return service.markAttendance(userId);
    }
    
    
    @GetMapping("/report")
    public List<AttendanceReport> getAttendanceByDate(
    		@RequestParam(required = false) String fromDate,
    		@RequestParam(required = false) String toDate) {
    	LocalDate start = null;
    	LocalDate end = null;
    	
    	if(fromDate !=null && !fromDate.isEmpty()) {
    		start = LocalDate.parse(fromDate);
    	}
    	if (toDate != null && !toDate.isEmpty() ) {
			end = LocalDate.parse(toDate);
		}
    	
        return service.getAttendanceByDate(start,end);
    }
    
}