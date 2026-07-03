package ra.demo.coursemanagement.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.demo.coursemanagement.model.entity.Course;
import ra.demo.coursemanagement.model.entity.CourseStatus;
import ra.demo.coursemanagement.model.request.CourseCreateRequest;
import ra.demo.coursemanagement.model.request.CourseUpdateRequest;
import ra.demo.coursemanagement.model.response.ApiResponse;
import ra.demo.coursemanagement.model.response.CourseResponse;
import ra.demo.coursemanagement.model.response.PageResponse;
import ra.demo.coursemanagement.service.CourseService;

@RestController
@RequestMapping("/courses")
public class CourseController {
    private final CourseService courseService;

    @Autowired
    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CourseResponse>>> getAllCourses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction,
            @RequestParam(defaultValue = "ACTIVE") CourseStatus status) {
        PageResponse<CourseResponse> data = courseService.getPagedCourses(page, size, sortBy, direction, status);
        return ResponseEntity.ok(new ApiResponse<>(true, "Lấy danh sách khóa học theo trang thành công", data));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Course>> getCourseById(@PathVariable Long id) {
        Course course = courseService.getCourseById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Lấy thông tin thành công", course));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createCourse(@RequestBody CourseCreateRequest request) {
        validateCourseRequest(request.getTitle(), request.getStatus(), request.getInstructorId());
        courseService.createCourse(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Thêm mới thành công", null));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> updateCourse(@PathVariable Long id, @RequestBody CourseUpdateRequest request) {
        validateCourseRequest(request.getTitle(), request.getStatus(), request.getInstructorId());
        courseService.updateCourse(id, request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Cập nhật thành công", null));
    }

    private void validateCourseRequest(String title, String status, Long instructorId) {
        if (title == null || title.isBlank()
                || status == null || status.isBlank()
                || instructorId == null) {
            throw new IllegalArgumentException("Dữ liệu đầu vào không hợp lệ");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Course>> deleteCourseById(@PathVariable Long id) {
        Course deleted = courseService.deleteCourseById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Xóa thành công", deleted));
    }
}