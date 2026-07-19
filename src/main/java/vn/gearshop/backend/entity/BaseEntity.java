package vn.gearshop.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@MappedSuperclass // Annotation này báo cho JPA biết đây là class cha, không tạo bảng cho nó
@Getter
@Setter
public abstract class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Tự tăng ID
    private Long id;

    @Column(name = "created_at", updatable = false)
    @CreationTimestamp // Tự động chèn thời gian khi tạo mới
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp // Tự động cập nhật thời gian khi update
    private LocalDateTime updatedAt;
}