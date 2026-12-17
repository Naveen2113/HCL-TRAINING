package com.hcl.studentmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO used for partially updating (PATCH) an existing student.
 * All fields are optional; any supplied field is validated against the same rules.
 */
@Schema(description = "Request payload for partially updating a student (all fields optional)")
public class StudentPatchDTO {

    @Schema(description = "Updated full name of the student", example = "Arun Kumar S")
    @Size(min = 2, max = 100, message = "Student name must be between 2 and 100 characters")
    @Pattern(regexp = ".*\\S.*", message = "Student name cannot be blank when provided")
    private String name;

    @Schema(description = "Updated unique email address of the student", example = "arun.updated@example.com")
    @Email(message = "Email must have a valid format")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    @Pattern(regexp = ".*\\S.*", message = "Email cannot be blank when provided")
    private String email;

    @Schema(description = "Updated age of the student (16 to 100)", example = "23")
    @Min(value = 16, message = "Age must be at least 16")
    @Max(value = 100, message = "Age must not exceed 100")
    private Integer age;

    @Schema(description = "Updated academic department", example = "Information Technology")
    @Size(min = 2, max = 100, message = "Department must be between 2 and 100 characters")
    @Pattern(regexp = ".*\\S.*", message = "Department cannot be blank when provided")
    private String department;

    @Schema(description = "Updated contact phone number (10 to 15 digits, optional leading +)", example = "9123456789")
    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Phone number must contain 10 to 15 digits")
    private String phoneNumber;

    public StudentPatchDTO() {
    }

    public StudentPatchDTO(String name, String email, Integer age, String department, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.age = age;
        this.department = department;
        this.phoneNumber = phoneNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
