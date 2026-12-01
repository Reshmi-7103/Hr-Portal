
package com.hrportal.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;

/**
 * Service responsible for identifying technical skills
 * from extracted candidate resume text.
 */
@Service
public class ResumeSkillExtractionService {

    // Predefined technical skills supported by the ATS.
    private static final List<String> TECHNICAL_SKILLS =
            Arrays.asList(
                    "Java",
                    "Core Java",
                    "Advanced Java",
                    "Spring Boot",
                    "Spring Framework",
                    "Spring MVC",
                    "Spring Security",
                    "Spring JDBC",
                    "Hibernate",
                    "JPA",
                    "JDBC",
                    "Servlets",
                    "JSP",
                    "REST API",
                    "Microservices",
                    "SQL",
                    "MySQL",
                    "PostgreSQL",
                    "Oracle",
                    "PL/SQL",
                    "MongoDB",
                    "HTML",
                    "CSS",
                    "JavaScript",
                    "React",
                    "React.js",
                    "Angular",
                    "Node.js",
                    "Express.js",
                    "Python",
                    "C",
                    "C++",
                    "Git",
                    "GitHub",
                    "Maven",
                    "Postman",
                    "Docker",
                    "AWS",
                    "Azure",
                    "Linux",
                    "Data Structures",
                    "Algorithms",
                    "OOP",
                    "Object Oriented Programming"
            );

    /**
     * Identifies known technical skills from resume text.
     */
    public List<String> extractSkills(String resumeText) {

        // Validate extracted resume text.
        if (resumeText == null || resumeText.isBlank()) {
            throw new IllegalArgumentException(
                    "Resume text cannot be empty.");
        }

        String normalizedText = normalizeText(resumeText);

        Set<String> extractedSkills = new LinkedHashSet<>();

        // Check every supported skill against resume text.
        for (String skill : TECHNICAL_SKILLS) {

            String normalizedSkill = normalizeText(skill);

            if (containsWholePhrase(normalizedText, normalizedSkill)) {
                extractedSkills.add(skill);
            }
        }

        return new ArrayList<>(extractedSkills);
    }

    /**
     * Normalizes text for case-insensitive skill matching.
     */
    private String normalizeText(String text) {

        return text.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9+#.]+", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    /**
     * Checks whether a skill exists as a complete phrase,
     * avoiding partial matches inside unrelated words.
     */
    private boolean containsWholePhrase(String text, String phrase) {

        return (" " + text + " ")
                .contains(" " + phrase + " ");
    }
}
