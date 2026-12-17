package com.hcl.studentmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response DTO returned to API clients representing a student record.
 */
@Schema(description = "Response payload containing student details")
public class StudentResponseDTO {

    @Schema(description = "Unique student identifier", example = "1")
    private Long id;

    @Schema(description = "Full name of the student", example = "Arun Kumar")
    private String name;

    @Schema(description = "Unique email address of the student", example = "arun@example.com")
    private String email;

    @Schema(description = "Age of the student", example = "22")
    private Integer age;

    @Schema(description = "Academic department of the student", example = "Computer Science")
    private String department;

    @Schema(description = "Contact phone number", example = "9876543210")
    private String phoneNumber;

    public StudentResponseDTO() {
    }

    public StudentResponseDTO(Long id, String name, String email, Integer age, String department, String phoneNumber) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.age = age;
        this.department = department;
        this.phoneNumber = phoneNumber;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
