package com.education.user.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 用户实体类
 *
 * 教学要点：
 * 1. JPA实体映射配置
 * 2. 验证注解使用
 * 3. Lombok简化代码
 * 4. 审计字段自动填充
 * 5. 数据库字段约束
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度必须在3-50个字符之间")
    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, message = "密码长度至少6位")
    @Column(nullable = false)
    private String password;

    @Size(max = 50, message = "名字长度不能超过50个字符")
    @Column(name = "first_name", length = 50)
    private String firstName;

    @Size(max = 50, message = "姓氏长度不能超过50个字符")
    @Column(name = "last_name", length = 50)
    private String lastName;

    @Size(max = 20, message = "手机号长度不能超过20个字符")
    @Column(length = 20)
    private String phone;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 获取用户全名
     */
    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        } else if (firstName != null) {
            return firstName;
        } else if (lastName != null) {
            return lastName;
        }
        return username;
    }

    /**
     * 检查用户是否活跃
     */
    public boolean isActive() {
        return email != null && !email.isEmpty();
    }

    /**
     * 创建用户示例：
     * User user = User.builder()
     *     .username("testuser")
     *     .email("test@example.com")
     *     .password("encodedPassword")
     *     .firstName("Test")
     *     .lastName("User")
     *     .phone("13800138000")
     *     .build();
     */
}