package com.facedetection.face_attendance.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.facedetection.face_attendance.entity.FaceData;
import com.facedetection.face_attendance.entity.User;
import com.facedetection.face_attendance.repository.FaceDataRepository;
import com.facedetection.face_attendance.repository.UserRepository;


@Service
public class FaceDataServiceImpl implements FaceDataService {

	
	@Autowired
	private FaceDataRepository repo;
	@Autowired
	private UserRepository userRepo;
	
	//Save method
	@Override
	public FaceData saveFaceData(FaceData faceData, Integer userId) {
		// TODO Auto-generated method stub
		User user = userRepo.findById(userId).orElseThrow(()->
		new RuntimeException("User Not Found with id "+userId));
		
		faceData.setUser(user);
		
		return repo.save(faceData);
	}

	//List details
	@Override
	public List<FaceData> displayFaceDataList() {
		// TODO Auto-generated method stub
		return repo.findAll();
	}

	@Override
	public FaceData getFaceDataById(Integer id) {
		// TODO Auto-generated method stub
		return repo.findById(id)
				.orElseThrow(() -> new RuntimeException("FaceData not found with id :"+id));
	}

	@Override
	public void deleteFaceDataById(Integer id) {
		// TODO Auto-generated method stub
		repo.deleteById(id);
	}

	@Override
	public FaceData updateFaceData(Integer id, FaceData faceData) {
		// TODO Auto-generated method stub
		
		FaceData exist = getFaceDataById(id);
		
			exist.setImagePath(faceData.getImagePath());
			exist.setUser(faceData.getUser());
			
		return repo.save(exist);
	}

}
