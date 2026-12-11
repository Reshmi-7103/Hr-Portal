
package com.hrportal.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.hrportal.entity.Employee;
import com.hrportal.entity.HrUser;
import com.hrportal.repository.EmployeeRepository;
import com.hrportal.repository.HrUserRepository;
import com.hrportal.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final EmployeeRepository employeeRepository;
    private final HrUserRepository hrUserRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            EmployeeRepository employeeRepository,
            HrUserRepository hrUserRepository) {

        this.jwtService = jwtService;
        this.employeeRepository = employeeRepository;
        this.hrUserRepository = hrUserRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // Read the Authorization header.
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extract JWT token.
        String token = authHeader.substring(7);

        try {
            String email = jwtService.extractEmail(token);
            String role = jwtService.extractRole(token);

            if (email != null
                    && role != null
                    && SecurityContextHolder.getContext()
                            .getAuthentication() == null
                    && jwtService.isTokenValid(token, email)) {

                // Verify employee account status before authentication.
                if ("EMPLOYEE".equalsIgnoreCase(role)) {

                    Employee employee =
                            employeeRepository.findByEmail(email);

                    if (employee == null
                            || !"ACTIVE".equalsIgnoreCase(
                                    employee.getStatus())) {

                        SecurityContextHolder.clearContext();
                        filterChain.doFilter(request, response);
                        return;
                    }
                }

                // Verify HR account status before authentication.
                if ("HR".equalsIgnoreCase(role)) {

                    HrUser hr = hrUserRepository.findByEmail(email);

                    if (hr == null
                            || !"APPROVED".equalsIgnoreCase(hr.getStatus())
                            || !hr.isActive()) {

                        SecurityContextHolder.clearContext();
                        filterChain.doFilter(request, response);
                        return;
                    }
                }

                // Create authenticated user with the corresponding role.
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                List.of(
                                    new SimpleGrantedAuthority(
                                        "ROLE_" + role.toUpperCase()
                                    )
                                )
                        );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
            }

        } catch (Exception exception) {

            // Reject invalid or expired JWT tokens.
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
