package com.hcl.studentmanagement.mapper;

import com.hcl.studentmanagement.dto.StudentPatchDTO;
import com.hcl.studentmanagement.dto.StudentRequestDTO;
import com.hcl.studentmanagement.dto.StudentResponseDTO;
import com.hcl.studentmanagement.entity.Student;
import org.springframework.stereotype.Component;

/**
 * Mapper component responsible for converting between Student entities and DTOs.
 */
@Component
public class StudentMapper {

    /**
     * Converts a creation/update request DTO into a new Student entity.
     */
    public Student toEntity(StudentRequestDTO requestDTO) {
        Student student = new Student();
        updateEntityFromRequest(requestDTO, student);
        return student;
    }

    /**
     * Converts a Student entity into a response DTO safe to return from the API.
     */
    public StudentResponseDTO toResponseDTO(Student student) {
        return new StudentResponseDTO(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getAge(),
                student.getDepartment(),
                student.getPhoneNumber()
        );
    }

    /**
     * Copies all fields from a full update request DTO onto an existing Student entity.
     */
    public void updateEntityFromRequest(StudentRequestDTO requestDTO, Student student) {
        student.setName(requestDTO.getName().trim());
        student.setEmail(requestDTO.getEmail().trim());
        student.setAge(requestDTO.getAge());
        student.setDepartment(requestDTO.getDepartment().trim());
        student.setPhoneNumber(requestDTO.getPhoneNumber().trim());
    }

    /**
     * Applies only non-null fields from a patch DTO onto an existing Student entity,
     * preserving existing values for omitted fields.
     */
    public void patchEntityFromDTO(StudentPatchDTO patchDTO, Student student) {
        if (patchDTO.getName() != null) {
            student.setName(patchDTO.getName().trim());
        }
        if (patchDTO.getEmail() != null) {
            student.setEmail(patchDTO.getEmail().trim());
        }
        if (patchDTO.getAge() != null) {
            student.setAge(patchDTO.getAge());
        }
        if (patchDTO.getDepartment() != null) {
            student.setDepartment(patchDTO.getDepartment().trim());
        }
        if (patchDTO.getPhoneNumber() != null) {
            student.setPhoneNumber(patchDTO.getPhoneNumber().trim());
        }
    }
}
