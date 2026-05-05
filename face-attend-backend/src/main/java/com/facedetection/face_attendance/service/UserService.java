package com.facedetection.face_attendance.service;

import java.util.List;
import java.util.Optional;

import com.facedetection.face_attendance.entity.User;

public interface UserService {

	User saveUser(User user);
	
	List<User> getAllUsers();
	
	Optional<User> getUserById(Integer id);
	
	void deleteUser(Integer id);

	Optional<User> updateUser(Integer id, User user);

	String updateUsernamePassword(Integer id, String username, String password);

	User findByUsername(String username);
	
	
}
