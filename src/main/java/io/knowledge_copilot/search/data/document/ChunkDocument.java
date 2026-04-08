package io.knowledge_copilot.search.data.document;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.elasticsearch.annotations.Document;

import java.util.List;

@Document(indexName = "chunks")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChunkDocument {
    public static final String TEXT = "text";
    public static final String LDAP_GROUPS = "ldapGroups";
    public static final String KEYWORD = "keyword";

    @Id
    private Long id;
    private Long fileId;
    private String fileName;
    private String text;
    private List<String> ldapGroups;
}