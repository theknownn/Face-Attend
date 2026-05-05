package com.facedetection.face_attendance.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.facedetection.face_attendance.entity.FaceData;

@Repository
public interface FaceDataRepository extends JpaRepository<FaceData, Integer>{

}
