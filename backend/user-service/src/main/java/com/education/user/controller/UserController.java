package com.education.user.controller;

import com.education.user.dto.UserCreateRequest;
import com.education.user.dto.UserResponse;
import com.education.user.dto.UserUpdateRequest;
import com.education.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 *
 * 教学要点：
 * 1. RESTful API设计规范
 * 2. 参数验证和错误处理
 * 3. 分页查询实现
 * 4. 响应实体封装
 * 5. 跨域请求处理
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*", maxAge = 3600)
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 获取所有用户（分页）
     * GET /api/users?page=0&size=10&sort=id,desc
     */
    @GetMapping
    public ResponseEntity<Page<UserResponse>> getAllUsers(Pageable pageable) {
        Page<UserResponse> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    /**
     * 根据ID获取用户详情
     * GET /api/users/1
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 创建新用户
     * POST /api/users
     */
    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreateRequest request) {
        UserResponse user = userService.createUser(request);
        return new ResponseEntity<>(user, HttpStatus.CREATED);
    }

    /**
     * 更新用户信息
     * PUT /api/users/1
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {
        return userService.updateUser(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 删除用户
     * DELETE /api/users/1
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 根据用户名搜索用户
     * GET /api/users/search?username=test
     */
    @GetMapping("/search")
    public ResponseEntity<List<UserResponse>> searchUsersByUsername(@RequestParam String username) {
        List<UserResponse> users = userService.searchUsersByUsername(username);
        return ResponseEntity.ok(users);
    }

    /**
     * 获取用户总数
     * GET /api/users/count
     */
    @GetMapping("/count")
    public ResponseEntity<Long> getUserCount() {
        long count = userService.getUserCount();
        return ResponseEntity.ok(count);
    }

    /**
     * API测试示例：
     *
     * 1. 获取所有用户
     * curl -X GET http://localhost:8080/api/users
     *
     * 2. 获取用户详情
     * curl -X GET http://localhost:8080/api/users/1
     *
     * 3. 创建用户
     * curl -X POST http://localhost:8080/api/users \
     *   -H "Content-Type: application/json" \
     *   -d '{
     *     "username": "testuser",
     *     "email": "test@example.com",
     *     "password": "password123",
     *     "firstName": "Test",
     *     "lastName": "User",
     *     "phone": "13800138000"
     *   }'
     *
     * 4. 更新用户
     * curl -X PUT http://localhost:8080/api/users/1 \
     *   -H "Content-Type: application/json" \
     *   -d '{
     *     "firstName": "Updated",
     *     "lastName": "Name",
     *     "phone": "13900139000"
     *   }'
     *
     * 5. 删除用户
     * curl -X DELETE http://localhost:8080/api/users/1
     */
}