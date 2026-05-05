package com.facedetection.face_attendance.repository;

import com.facedetection.face_attendance.entity.AttendanceReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRepository extends JpaRepository<AttendanceReport, Integer> {

    AttendanceReport findByUserIdAndAttendanceDate(Integer userId, LocalDate attendanceDate);

	List<AttendanceReport> findByAttendanceDate(LocalDate localDate);
	
	List<AttendanceReport> findByAttendanceDateBetween(LocalDate fromDate, LocalDate toDate);
}