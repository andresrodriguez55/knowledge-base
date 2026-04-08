package io.knowledge_copilot.data.repository.specification;

import io.knowledge_copilot.data.entity.Tag;
import io.knowledge_copilot.data.entity.Tag_;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public interface TagSpecification {
    static Specification<Tag> filterBy(String name) {
        return Specification
                .where(hasName(name));
    }

    private static Specification<Tag> hasName(String name) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(name)) {
                return cb.conjunction(); // no-op predicate
            }

            return cb.like(
                    cb.lower(root.get(Tag_.name)),
                    "%" + name.toLowerCase() + "%");
        };
    }
}
