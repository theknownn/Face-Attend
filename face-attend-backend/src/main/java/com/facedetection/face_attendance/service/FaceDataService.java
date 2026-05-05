package com.facedetection.face_attendance.service;

import java.util.List;

import com.facedetection.face_attendance.entity.FaceData;

public interface FaceDataService {
	
	FaceData saveFaceData(FaceData faceData, Integer userId);
	
	List<FaceData> displayFaceDataList();
	
	FaceData getFaceDataById(Integer id);
	
	void deleteFaceDataById(Integer id);
	
	FaceData updateFaceData(Integer id, FaceData faceData);
	
	

}
