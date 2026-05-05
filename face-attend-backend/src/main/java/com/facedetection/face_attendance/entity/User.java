package com.facedetection.face_attendance.entity;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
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
@NoArgsConstructor
@AllArgsConstructor
@Table(name="user_data")
@Builder
public class User {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="user_id")
	private Integer userId;
	
	@Column(name="full_name")
	private String fullName;
	
	@Column(name="user_mobile")
	private String userMobile;
	
	@Column(name="user_role")
	private String userRole;
	
	@Column(name="username")
	private String userName;
	
	@JsonIgnore
	@Column(name="password")
	private String password;
	
	@Column(name="created_at")
	private LocalDate createdAt;
	
	@OneToMany(mappedBy = "user" , cascade = CascadeType.ALL)
	@JsonIgnore
	private List<FaceData> faceDataList;
	
	
	@PrePersist
	public void prePersist() {
		this.createdAt=LocalDate.now();
	}
	
	
	
	

}
