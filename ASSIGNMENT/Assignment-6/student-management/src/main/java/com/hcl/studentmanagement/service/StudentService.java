package com.hcl.studentmanagement.service;

import com.hcl.studentmanagement.dto.StudentPatchDTO;
import com.hcl.studentmanagement.dto.StudentRequestDTO;
import com.hcl.studentmanagement.dto.StudentResponseDTO;
import java.util.List;

/**
 * Service interface defining student management business operations.
 */
public interface StudentService {

    StudentResponseDTO createStudent(StudentRequestDTO requestDTO);

    List<StudentResponseDTO> getAllStudents();

    StudentResponseDTO getStudentById(Long id);

    StudentResponseDTO updateStudent(Long id, StudentRequestDTO requestDTO);

    StudentResponseDTO patchStudent(Long id, StudentPatchDTO patchDTO);

    void deleteStudent(Long id);
}
