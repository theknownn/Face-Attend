package com.facedetection.face_attendance.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.stereotype.Service;

import com.facedetection.face_attendance.entity.User;
import com.facedetection.face_attendance.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {
	
	@Autowired
	private UserRepository userRepository;

	@Override
	public User saveUser(User user) {
		// TODO Auto-generated method stub
		return userRepository.save(user);
	}

	@Override
	public List<User> getAllUsers() {
		// TODO Auto-generated method stub
		return userRepository.findAll();
	}

	@Override
	public Optional<User> getUserById(Integer id) {
		// TODO Auto-generated method stub
		return userRepository.findById(id);
	}

	@Override
	public void deleteUser(Integer id) {
		// TODO Auto-generated method stub
		userRepository.deleteById(id);
	}

	public Optional<User> updateUser(Integer id, User user) {
		// TODO Auto-generated method stub
		Optional<User> result = getUserById(id);
	
		if (result != null) {
			
		}
		return result;
		
	}

	@Override
	public String updateUsernamePassword(Integer id, String username, String password) {
		// TODO Auto-generated method stub
		
		Optional<User> result = getUserById(id);
		
		if (result == null) {
			
			return "User not Found";
		}
		
		User user= result.get();
		
		if(!user.getUserRole().equalsIgnoreCase("ADMIN")) {
			return "Only ADMIN can update username and password";
		}
		user.setUserName(username);
		user.setPassword(password);
		userRepository.save(user);
		
		return "username and Password are updated successfully";	
		
	}

	@Override
	public User findByUsername(String username) {
		// TODO Auto-generated method stub
		return userRepository.findByUserName(username);
	}
	
	

}
