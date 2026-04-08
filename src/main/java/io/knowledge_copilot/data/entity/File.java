package io.knowledge_copilot.data.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class File extends BaseEntity {
    private String name;
    private Long size;
    private Integer totalChunks;
    private Integer processedChunks;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "storage_object_id")
    private StorageObject storageObject;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "file_tag",
            joinColumns = @JoinColumn(name = "file_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private List<Tag> tagList;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_extension_id")
    private FileExtension extension;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_status_id")
    private FileStatus status;

    @OneToMany(mappedBy = "file", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<FileChunk> chunkList;

    @OneToMany(mappedBy = "file", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<FilePermission> filePermissionList;
}
