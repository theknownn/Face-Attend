package com.facedetection.face_attendance.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name="face_data")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FaceData {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="face_id")
	private Integer faceId;
	
	@ManyToOne
	@JoinColumn(name="user_id",nullable = false)
	private User user;
	
	
	@Column(name="image_path" , nullable = false)
	private String imagePath;
	
	@Column(name="created_at")
	private LocalDate createdAt;
	
	
	@PrePersist
	public void prePersist() {
		this.createdAt=LocalDate.now();
	}
	
	
}
