package com.hcl.studentmanagement.service;

import com.hcl.studentmanagement.dto.StudentPatchDTO;
import com.hcl.studentmanagement.dto.StudentRequestDTO;
import com.hcl.studentmanagement.dto.StudentResponseDTO;
import com.hcl.studentmanagement.entity.Student;
import com.hcl.studentmanagement.exception.DuplicateEmailException;
import com.hcl.studentmanagement.exception.StudentNotFoundException;
import com.hcl.studentmanagement.mapper.StudentMapper;
import com.hcl.studentmanagement.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation containing business rules for student CRUD operations.
 */
@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;

    public StudentServiceImpl(StudentRepository studentRepository, StudentMapper studentMapper) {
        this.studentRepository = studentRepository;
        this.studentMapper = studentMapper;
    }

    @Override
    public StudentResponseDTO createStudent(StudentRequestDTO requestDTO) {
        String normalizedEmail = requestDTO.getEmail().trim();
        if (studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException(normalizedEmail);
        }

        Student student = studentMapper.toEntity(requestDTO);
        Student savedStudent = studentRepository.save(student);
        return studentMapper.toResponseDTO(savedStudent);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponseDTO> getAllStudents() {
        return studentRepository.findAll()
                .stream()
                .map(studentMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponseDTO getStudentById(Long id) {
        Student student = findStudentOrThrow(id);
        return studentMapper.toResponseDTO(student);
    }

    @Override
    public StudentResponseDTO updateStudent(Long id, StudentRequestDTO requestDTO) {
        Student existing = findStudentOrThrow(id);
        String normalizedEmail = requestDTO.getEmail().trim();

        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
            throw new DuplicateEmailException(normalizedEmail);
        }

        studentMapper.updateEntityFromRequest(requestDTO, existing);
        Student updatedStudent = studentRepository.save(existing);
        return studentMapper.toResponseDTO(updatedStudent);
    }

    @Override
    public StudentResponseDTO patchStudent(Long id, StudentPatchDTO patchDTO) {
        Student existing = findStudentOrThrow(id);

        if (patchDTO.getEmail() != null) {
            String normalizedEmail = patchDTO.getEmail().trim();
            if (studentRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
                throw new DuplicateEmailException(normalizedEmail);
            }
        }

        studentMapper.patchEntityFromDTO(patchDTO, existing);
        Student patchedStudent = studentRepository.save(existing);
        return studentMapper.toResponseDTO(patchedStudent);
    }

    @Override
    public void deleteStudent(Long id) {
        Student existing = findStudentOrThrow(id);
        studentRepository.delete(existing);
    }

    private Student findStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }
}
