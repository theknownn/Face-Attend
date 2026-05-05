package com.facedetection.face_attendance.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.facedetection.face_attendance.entity.FaceData;
import com.facedetection.face_attendance.service.FaceDataService;




@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("api/facedata")
public class FaceDataController {

	
	
	@Autowired
	private FaceDataService service;
	
	//Save FaceData
	@PostMapping(value="/save/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> saveFaceData(
	        @PathVariable Integer userId,
	        @RequestParam("image") MultipartFile file) throws IOException {

	    // 1️⃣ Absolute upload folder path
	    String uploadDir = System.getProperty("user.dir") + "/../face-attend-uploads/";

	    // 2️⃣ Create unique file name
	    String fileName ="user_"+userId +".jpg";

	    // 3️⃣ Create full path
	    Path filePath = Paths.get(uploadDir + fileName);

	    // 4️⃣ Create directory if not exists
	    Files.createDirectories(filePath.getParent());

	    // 5️⃣ Save image file
	    Files.write(filePath, file.getBytes());

	    // 6️⃣ Save image path in DB
	    FaceData faceData = FaceData.builder()
	            .imagePath(fileName)   // store only file name (better practice)
	            .build();

	    FaceData saved = service.saveFaceData(faceData, userId);

	    return ResponseEntity.ok(saved);
	}

	
	//Get all face data
	@GetMapping("/all")
	public ResponseEntity<List<FaceData>> getAll() {
		return ResponseEntity.ok(service.displayFaceDataList());
	}
	
	//Get all face data by id
	@GetMapping("/{userId}")
	public ResponseEntity<FaceData> getById(@PathVariable Integer userId) {
		return ResponseEntity.ok(service.getFaceDataById(userId));
	}
	
	
	//Delete by id 
	@DeleteMapping("/delete/{id}")
	public ResponseEntity<String> delete(@PathVariable Integer userId){
		service.deleteFaceDataById(userId);
		return ResponseEntity.ok("Face Data Deleted Successfully");
	}
	
	
//	//update faceData
//	@PutMapping(value = "/update/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//	public ResponseEntity<?> updateFaceData(@PathVariable Integer userId,
//			@RequestParam("image")	org.springframework.web.multipart.MultipartFile file)
//					throws IOException {
//		//TODO: process PUT request
//		FaceData faceData = FaceData.builder()
//				.imagePath(file.getBytes())
//				.build();
//		
//		FaceData updated = service.updateFaceData(userId, faceData);
//		return ResponseEntity.ok(updated);
//	}
	
	
	
}
