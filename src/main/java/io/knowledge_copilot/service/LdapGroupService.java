package io.knowledge_copilot.service;

import io.knowledge_copilot.config.security.LdapProperties;
import io.knowledge_copilot.data.dto.request.CreateLdapGroupRequestDto;
import io.knowledge_copilot.data.dto.response.GeatAllLdapGroupResponseDto;
import io.knowledge_copilot.data.entity.LdapGroup;
import io.knowledge_copilot.data.mapper.LdapGroupMapper;
import io.knowledge_copilot.data.repository.LdapGroupRepository;
import io.knowledge_copilot.security.context.ContextHolder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import javax.naming.directory.Attributes;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Validated
@Component
@RequiredArgsConstructor
public class LdapGroupService {
    private static final String LDAP_SYNCHRONIZATION = "LDAP_SYNCHRONIZATION";

    private final LdapProperties ldapProperties;
    private final LdapGroupRepository ldapGroupRepository;
    private final LdapGroupMapper ldapGroupMapper;
    private final LdapTemplate ldapTemplate;
    private final GlobalLockService globalLockService;

    public void save(@Valid @NotNull CreateLdapGroupRequestDto dto) {
        ldapGroupRepository.save(ldapGroupMapper.toLdapGroup(dto));
    }

    public Page<GeatAllLdapGroupResponseDto> findAllNotBelongingToUser(Pageable pageable) {
        Set<String> userLdapGroupNameSet = ContextHolder.getContext().getLdapGroupNameSet();
        if (userLdapGroupNameSet.isEmpty()) {
            return ldapGroupRepository.findAll(pageable)
                    .map(ldapGroupMapper::toGeatAllLdapGroupResponseDto);
        }
        return ldapGroupRepository.findAllByNameNotIn(userLdapGroupNameSet, pageable)
                .map(ldapGroupMapper::toGeatAllLdapGroupResponseDto);
    }

    public void synchronize() {
        globalLockService.executeTransactionalWithLock(LDAP_SYNCHRONIZATION, getSynchronizeLdapTask());
    }

    private Runnable getSynchronizeLdapTask() {
        return () -> {
            List<String> groupNameList = ldapTemplate.search(
                            ldapProperties.getGroupMembershipBase(),
                            ldapProperties.getGroupSearchFilter(),
                            (Attributes attributes) ->
                                    (String) attributes.get(ldapProperties.getGroupNameAttribute()).get())
                    .stream()
                    .map(String::toUpperCase)
                    .collect(Collectors.toList());
            List<String> existingGroupNameList =
                    ldapGroupRepository.findExistingGroupNames(groupNameList);

            Set<String> nonExistingGroupNameSet = new HashSet<>(groupNameList);
            nonExistingGroupNameSet.removeAll(existingGroupNameList);

            List<LdapGroup> ldapGroupListToSave = nonExistingGroupNameSet.stream()
                    .map(CreateLdapGroupRequestDto::new)
                    .map(ldapGroupMapper::toLdapGroup)
                    .toList();
            ldapGroupRepository.saveAll(ldapGroupListToSave);
        };
    }
}
