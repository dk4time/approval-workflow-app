package com.example.approval.model;
import com.example.approval.model.enums.Role; import lombok.*; import org.springframework.data.annotation.Id; import org.springframework.data.mongodb.core.mapping.Document; import org.springframework.data.mongodb.core.index.Indexed; import java.time.Instant;
@Data @NoArgsConstructor @Document(collection="users")
public class User { @Id private String id; private String name; @Indexed(unique=true) private String email; private String passwordHash; private Role role; private Boolean active=true; private Integer activeRequestCount=0; private Instant lastLoginAt; private Instant createdAt; private Instant updatedAt; private Long version=0L; }
