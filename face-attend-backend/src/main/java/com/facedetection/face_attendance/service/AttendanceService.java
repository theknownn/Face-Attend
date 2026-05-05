package com.facedetection.face_attendance.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.facedetection.face_attendance.entity.AttendanceReport;
import com.facedetection.face_attendance.repository.AttendanceRepository;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository repository;

    public String markAttendance(Integer userId) {

        LocalDate today = LocalDate.now();

        AttendanceReport record =
                repository.findByUserIdAndAttendanceDate(userId, today);

        // 🔷 CASE 1: No record → MARK IN
        if (record == null) {

            AttendanceReport newRecord = AttendanceReport.builder()
                    .userId(userId)
                    .attendanceDate(today)
                    .inTime(LocalDateTime.now())
                    .build();

            repository.save(newRecord);

            return"IN_TIME_MARKED";
        }

        // 🔷 CASE 2: IN exists → MARK OUT
        if (record.getOutTime() == null) {

            // ⏱ Optional: Prevent early OUT (example 5 sec)
            if (record.getInTime().plusSeconds(5).isAfter(LocalDateTime.now())) {
                return "TOO_EARLY";
            }

            record.setOutTime(LocalDateTime.now());
            repository.save(record);

            return "OUT_TIME_MARKED";
        }

        // 🔷 CASE 3: Already done
        return "ALREADY_MARKED";
    }

	public List<AttendanceReport> getAttendanceByDate(LocalDate fromDate , LocalDate toDate) {
		// TODO Auto-generated method stub
		//If user enter only one date
		if(fromDate != null && toDate == null) {
			return repository.findByAttendanceDate(fromDate);
		}else if(fromDate != null && toDate != null) {
			return repository.findByAttendanceDateBetween(fromDate, toDate);
		}
		throw new RuntimeException("Please select at least one date ");
		
	}
}