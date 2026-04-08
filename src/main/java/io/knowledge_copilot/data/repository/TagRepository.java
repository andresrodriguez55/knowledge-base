package io.knowledge_copilot.data.repository;

import io.knowledge_copilot.data.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Set;

@Repository
public interface TagRepository extends
        JpaRepository<Tag, Long>,
        JpaSpecificationExecutor<Tag> {
    @Query("""
            SELECT t.name
            FROM Tag t
            WHERE t.id IN :tagIdCollection
            """)
    Set<String> findNamesInIdCollection(@Param("tagIdCollection") Collection<Long> tagIdCollection);
}
