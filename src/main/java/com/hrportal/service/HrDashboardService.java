package com.hrportal.service;

import org.springframework.stereotype.Service;



import com.hrportal.dto.HrProfileResponse;
import com.hrportal.entity.HrUser;
import com.hrportal.repository.HrUserRepository;

@Service
public class HrDashboardService {

	private final HrUserRepository hrUserRepository;
	private final HrProfilePhotoService hrProfilePhotoService;

	public HrDashboardService(HrUserRepository hrUserRepository, HrProfilePhotoService hrProfilePhotoService) {
		this.hrUserRepository = hrUserRepository;
		this.hrProfilePhotoService = hrProfilePhotoService;
	}

	public HrProfileResponse getMyProfile(String email) {

		HrUser hr = hrUserRepository.findByEmail(email);

		if (hr == null) {
			throw new IllegalArgumentException("HR account not found.");
		}

		if (!"APPROVED".equals(hr.getStatus())) {
			throw new IllegalArgumentException("HR account is not active.");
		}

		return new HrProfileResponse(hr.getId(), hr.getName(), hr.getEmail(), hr.getPhone(), hr.getDateOfBirth(),
				hr.getDateOfJoining(), hr.getProfilePhotoUrl(), hr.getStatus());
	}

	public String uploadMyProfilePhoto(String email, org.springframework.web.multipart.MultipartFile file) {

		HrUser hr = hrUserRepository.findByEmail(email);

		if (hr == null) {
			throw new IllegalArgumentException("HR account not found.");
		}

		if (!"APPROVED".equals(hr.getStatus()) || !hr.isActive()) {
			throw new IllegalArgumentException("Your HR account is not active.");
		}

		String filename = hrProfilePhotoService.uploadProfilePhoto(file);

		String photoUrl = "/api/hr/dashboard/profile/photo/" + filename;

		hr.setProfilePhotoUrl(photoUrl);

		hrUserRepository.save(hr);

		return photoUrl;
	}

}