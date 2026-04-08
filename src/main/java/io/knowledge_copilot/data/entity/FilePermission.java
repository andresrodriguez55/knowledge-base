package io.knowledge_copilot.data.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.*;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FilePermission extends BaseEntity {
    Boolean isCrossDepartment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id")
    private File file;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ldap_group_id")
    private LdapGroup ldapGroup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_permission_type_id")
    private FilePermissionType filePermissionType;
}
