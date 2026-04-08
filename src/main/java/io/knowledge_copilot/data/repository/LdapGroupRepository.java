package io.knowledge_copilot.data.repository;

import io.knowledge_copilot.data.entity.LdapGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@Repository
public interface LdapGroupRepository extends JpaRepository<LdapGroup, Long> {
    @Query("""
            SELECT lg.name
            FROM LdapGroup lg
            WHERE lg.id IN :idCollection
            """)
    List<String> findNamesByIdCollection(@Param("idCollection") Collection<Long> idCollection);

    @Query("""
            SELECT lg.name
            FROM FileChunk fc
            JOIN fc.file f
            JOIN f.filePermissionList fp
            JOIN fp.ldapGroup lg
            WHERE fc.id = :fileChunkId
            """)
    List<String> findNamesByFileChunkId(@Param("fileChunkId") Long fileChunkId);

    @Query("""
            SELECT g.id
            FROM LdapGroup g
            WHERE g.name IN :names
            """)
    Set<Long> findIdsByNameIn(@Param("names") Collection<String> names);

    @Query("""
            SELECT g.name
            FROM LdapGroup g
            WHERE g.name IN :ldapGroupNames
            """)
    List<String> findExistingGroupNames(@Param("ldapGroupNames") Collection<String> ldapGroupNames);

    Page<LdapGroup> findAllByNameNotIn(@Param("nameCollection") Collection<String> nameCollection, Pageable pageable);
}
