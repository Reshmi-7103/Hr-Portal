
package com.hrportal.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.hrportal.dto.EmployeeDashboardResponse;
import com.hrportal.entity.Employee;
import com.hrportal.repository.EmployeeRepository;

@Service
public class EmployeeDashboardService {

    private final EmployeeRepository employeeRepository;
    private final HrProfilePhotoService hrProfilePhotoService;

    public EmployeeDashboardService(
            EmployeeRepository employeeRepository,
            HrProfilePhotoService hrProfilePhotoService) {

        this.employeeRepository = employeeRepository;
        this.hrProfilePhotoService = hrProfilePhotoService;
    }

    @Transactional(readOnly = true)
    public EmployeeDashboardResponse getMyProfile(String email) {

        Employee employee = employeeRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee account not found."));

        if (!"ACTIVE".equalsIgnoreCase(employee.getStatus())) {
            throw new IllegalStateException("Your employee account is inactive.");
        }

        return new EmployeeDashboardResponse(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getDepartment(),
                employee.getDesignation(),
                employee.getDateOfJoining(),
                employee.getSalary(),
                employee.getStatus(),
                employee.getProfilePhotoUrl()
        );
    }

    public String uploadMyProfilePhoto(String email, MultipartFile file) {

        Employee employee = employeeRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee account not found."));

        if (!"ACTIVE".equalsIgnoreCase(employee.getStatus())) {
            throw new IllegalStateException("Your employee account is inactive.");
        }

        String filename = hrProfilePhotoService.uploadProfilePhoto(file);

        String photoUrl =
                "/api/employee/dashboard/profile/photo/" + filename;

        employee.setProfilePhotoUrl(photoUrl);
        employeeRepository.save(employee);

        return photoUrl;
    }
}
