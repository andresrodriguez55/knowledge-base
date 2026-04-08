package io.knowledge_copilot.data.repository.specification;

import io.knowledge_copilot.data.entity.*;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collection;

public interface FileSpecification {
    static Specification<File> filterBy(String filename,
                                        String extension,
                                        Collection<String> ldapGroupNameCollection) {
        return Specification
                .where(hasFilename(filename))
                .and(hasExtension(extension))
                .and(containsLdapGroup(ldapGroupNameCollection))
                .and(orderByUpdatedDateDesc());
    }

    private static Specification<File> containsLdapGroup(Collection<String> ldapGroupNameCollection) {
        return (root, query, cb) -> {
            if (CollectionUtils.isEmpty(ldapGroupNameCollection)) {
                return cb.disjunction();
            }

            Join<File, FilePermission> filePermissionJoin =
                    root.join(File_.filePermissionList, JoinType.INNER);
            Join<FilePermission, LdapGroup> ldapGroupJoin =
                    filePermissionJoin.join(FilePermission_.ldapGroup, JoinType.INNER);
            return ldapGroupJoin.get(LdapGroup_.name).in(ldapGroupNameCollection);
        };
    }

    private static Specification<File> hasFilename(String filename) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(filename)) {
                return cb.conjunction();
            }

            return cb.like(
                    cb.lower(root.get(File_.name)),
                    "%" + filename.toLowerCase() + "%");
        };
    }

    private static Specification<File> hasExtension(String extension) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(extension)) {
                return cb.conjunction();
            }

            Join<File, FileExtension> extensionJoin =
                    root.join(File_.extension, JoinType.INNER);

            return cb.equal(
                    cb.lower(extensionJoin.get(FileExtension_.CODE)),
                    extension.toLowerCase());
        };
    }

    private static Specification<File> orderByUpdatedDateDesc() {
        return (root, query, cb) -> {
            if (query.getResultType() != Long.class) {
                query.orderBy(cb.desc(root.get(File_.updatedDate)));
            }
            return cb.conjunction();
        };
    }
}
