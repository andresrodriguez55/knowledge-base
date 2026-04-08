package io.knowledge_copilot.controller;

import io.knowledge_copilot.data.dto.response.ApiResponseDto;
import io.knowledge_copilot.data.dto.response.GeatAllLdapGroupResponseDto;
import io.knowledge_copilot.service.LdapGroupService;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ldap-groups")
@RequiredArgsConstructor
public class LdapGroupController {
    private final LdapGroupService ldapGroupService;

    @GetMapping("/not-belonging")
    public ResponseEntity<ApiResponseDto<Page<GeatAllLdapGroupResponseDto>>>
    findAllNotBelongingToUser(@ParameterObject @PageableDefault Pageable pageable) {
        return new ResponseEntity<>(
                ApiResponseDto.build(ldapGroupService.findAllNotBelongingToUser(pageable)),
                HttpStatus.OK);
    }
}
