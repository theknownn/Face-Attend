package com.facedetection.face_attendance.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.facedetection.face_attendance.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Integer>{
	
	User findByUserName(String userName);

	void deleteById(Integer id);
	
}
