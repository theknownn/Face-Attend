package com.facedetection.face_attendance.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.facedetection.face_attendance.config.CorsConfig;
import com.facedetection.face_attendance.entity.User;
import com.facedetection.face_attendance.service.UserService;



@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    private final CorsConfig corsConfig;
	
	
	@Autowired
	private UserService userService;

    UserController(CorsConfig corsConfig) {
        this.corsConfig = corsConfig;
    }
	
    @PostMapping("/save")
    public ResponseEntity<?> saveUser(@RequestBody User user) {
        User savedUser = userService.saveUser(user);
        return ResponseEntity.ok(savedUser);
    }
	
	@GetMapping("/all")
	public List<User> getAllUsers() {
		return userService.getAllUsers();
	}
	
	@GetMapping("/search/{id}")
	public Optional<User> getUserById(@PathVariable Integer id) {
		return userService.getUserById(id);
	}
	
	@DeleteMapping("/delete/{id}")
	public String deleteUser(@PathVariable Integer id) {
		userService.deleteUser(id);
		return "User Deleted Successfully";	
	}
	
	@PutMapping("update/{id}")
	public String updateUser(@PathVariable Integer id, @RequestBody User user) {
		//TODO: process PUT request
		userService.updateUser(id,user);
		
		return "User Is Updated";
	}
	
	//Update Api for Credentatials
	@PutMapping("update_cred/{id}")
	public String updateUsernamePassword(@PathVariable Integer id, @RequestParam String username, @RequestParam String password) {
		userService.updateUsernamePassword(id,username,password);
		
		return "username and password set successfully";
	}
	
	
	//login api
	@PostMapping("/admin-login")
	public ResponseEntity<?> adminLogin(@RequestBody Map<String, String> request) {
		//TODO: process POST request
		
		String username = request.get("username");
		String password = request.get("password");
		
		User user = userService.findByUsername(username);
		
		if (user != null && user.getPassword().equals(password) && user.getUserRole().equalsIgnoreCase("ADMIN")) {
			
			return ResponseEntity.ok(user);
		}
	
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("INVALID CREDENTIALS");
	}
	
	
	
	

}
