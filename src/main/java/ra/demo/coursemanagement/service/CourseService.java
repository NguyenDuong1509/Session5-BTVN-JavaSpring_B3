package ra.demo.coursemanagement.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ra.demo.coursemanagement.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import ra.demo.coursemanagement.model.entity.Course;
import ra.demo.coursemanagement.model.entity.CourseStatus;
import ra.demo.coursemanagement.model.entity.Instructor;
import ra.demo.coursemanagement.model.request.CourseCreateRequest;
import ra.demo.coursemanagement.model.request.CourseUpdateRequest;
import ra.demo.coursemanagement.model.response.CourseResponse;
import ra.demo.coursemanagement.model.response.PageResponse;
import ra.demo.coursemanagement.repository.CourseRepository;
import ra.demo.coursemanagement.repository.InstructorRepository;

import java.util.List;

@Service
public class CourseService {
    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;

    @Autowired
    public CourseService(CourseRepository courseRepository, InstructorRepository instructorRepository) {
        this.courseRepository = courseRepository;
        this.instructorRepository = instructorRepository;
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
    }

    public Course createCourse(CourseCreateRequest request) {
        Instructor instructor = getInstructor(request.getInstructorId());

        Course course = new Course();
        course.setTitle(request.getTitle());
        course.setStatus(parseStatus(request.getStatus()));
        course.setInstructor(instructor);
        return courseRepository.save(course);
    }

    public Course updateCourse(Long id, CourseUpdateRequest request) {
        Course existing = getCourseById(id);
        Instructor instructor = getInstructor(request.getInstructorId());

        existing.setTitle(request.getTitle());
        existing.setStatus(parseStatus(request.getStatus()));
        existing.setInstructor(instructor);
        return courseRepository.save(existing);
    }

    public PageResponse<CourseResponse> getPagedCourses(int page, int size, String sortBy, Sort.Direction direction, CourseStatus status) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.max(size, 1);
        String effectiveSortBy = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy;
        Sort sort = Sort.by(direction == null ? Sort.Direction.DESC : direction, effectiveSortBy);
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);

        return PageResponse.fromPage(courseRepository.findAllByStatus(status, pageable)
                .map(CourseResponse::fromEntity));
    }

    public Course deleteCourseById(Long id) {
        Course existing = getCourseById(id);
        courseRepository.deleteById(id);
        return existing;
    }

    private Instructor getInstructor(Long instructorId) {
        return instructorRepository.findById(instructorId)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found"));
    }

    private CourseStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Course status is required");
        }
        try {
            return CourseStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Course status is invalid");
        }
    }
}
