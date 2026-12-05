package int221.integratedBackend.entities;

import int221.integratedBackend.annotations.ValidEmail;
import int221.integratedBackend.enums.UserStatus;
import int221.integratedBackend.enums.UserTypes;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "users")
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ValidEmail
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @NotBlank
    @Size(min = 8)
    @Column(name = "password", nullable = false)
    private String password;

    @NotBlank
    @Column(name = "nickName", nullable = false)
    private String nickName;

    @NotBlank
    @Size(min = 4, max = 40)
    @Column(name = "fullName", nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(name = "isActive", nullable = false)
    private UserStatus isActive = UserStatus.INACTIVE;

    @Column(name = "phoneNumber")
    private String phoneNumber;

    @Column(name = "bankAccount")
    private String bankAccount;

    @Column(name = "bankName")
    private String bankName;

    @Column(name = "idCardNumber")
    private String idCardNumber;

    @Lob
    @Column(name = "national_id_photo_front")
    private byte[] nationalIdPhotoFront;

    @Lob
    @Column(name = "national_id_photo_back")
    private byte[] nationalIdPhotoBack;

    @Enumerated(EnumType.STRING)
    @Column(name = "userType", nullable = false)
    private UserTypes userType;

    @Column(name = "latest_verification_token", columnDefinition = "TEXT")
    private String latestVerificationToken;

    @OneToMany(mappedBy = "seller", fetch = FetchType.LAZY)
    private List<SaleItem> saleItems = new ArrayList<>();


    @Column(name = "createdOn", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP", insertable = false, updatable = false)
    private LocalDateTime createdOn;

    @Column(name = "updatedOn", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP", insertable = false, updatable = false)
    private LocalDateTime updatedOn;
}
