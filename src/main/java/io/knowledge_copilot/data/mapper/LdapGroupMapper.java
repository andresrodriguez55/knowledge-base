package io.knowledge_copilot.data.mapper;

import io.knowledge_copilot.data.dto.request.CreateLdapGroupRequestDto;
import io.knowledge_copilot.data.dto.response.GeatAllLdapGroupResponseDto;
import io.knowledge_copilot.data.entity.LdapGroup;
import org.springframework.stereotype.Component;

@Component
public class LdapGroupMapper {
    public LdapGroup toLdapGroup(CreateLdapGroupRequestDto dto) {
        LdapGroup ldapGroup = new LdapGroup();
        ldapGroup.setName(dto.name());
        return ldapGroup;
    }

    public GeatAllLdapGroupResponseDto toGeatAllLdapGroupResponseDto(LdapGroup ldapGroup) {
        return new GeatAllLdapGroupResponseDto(ldapGroup.getId(), ldapGroup.getName());
    }
}
