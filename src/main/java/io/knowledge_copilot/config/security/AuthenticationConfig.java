package io.knowledge_copilot.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ldap.core.support.BaseLdapPathContextSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.ldap.LdapBindAuthenticationManagerFactory;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.ldap.DefaultSpringSecurityContextSource;
import org.springframework.security.ldap.search.FilterBasedLdapUserSearch;
import org.springframework.security.ldap.userdetails.DefaultLdapAuthoritiesPopulator;
import org.springframework.security.ldap.userdetails.LdapAuthoritiesPopulator;
import org.springframework.security.ldap.userdetails.LdapUserDetailsService;

@Configuration
public class AuthenticationConfig {
    @Bean
    public BaseLdapPathContextSource contextSource(LdapProperties ldapProperties) {
        DefaultSpringSecurityContextSource defaultSpringSecurityContextSource =
                new DefaultSpringSecurityContextSource(ldapProperties.getUrl());
        defaultSpringSecurityContextSource.setPooled(true);
        return defaultSpringSecurityContextSource;
    }

    @Bean
    public LdapAuthoritiesPopulator ldapAuthoritiesPopulator(BaseLdapPathContextSource contextSource,
                                                             LdapProperties ldapProperties) {
        DefaultLdapAuthoritiesPopulator defaultLdapAuthoritiesPopulator =
                new DefaultLdapAuthoritiesPopulator(contextSource, ldapProperties.getGroupMembershipBase());
        defaultLdapAuthoritiesPopulator.setGroupSearchFilter(ldapProperties.getGroupMembershipFilter());
        defaultLdapAuthoritiesPopulator.setRolePrefix("");
        defaultLdapAuthoritiesPopulator.setSearchSubtree(true);
        return defaultLdapAuthoritiesPopulator;
    }

    @Bean
    public UserDetailsService userDetailsService(BaseLdapPathContextSource contextSource,
                                                 LdapAuthoritiesPopulator ldapAuthoritiesPopulator,
                                                 LdapProperties ldapProperties) {
        return new LdapUserDetailsService(
                new FilterBasedLdapUserSearch(
                        "",
                        ldapProperties.getUserSearchFilter(),
                        contextSource),
                ldapAuthoritiesPopulator
        );
    }

    @Bean
    public AuthenticationManager authenticationManager(BaseLdapPathContextSource contextSource,
                                                       LdapAuthoritiesPopulator ldapAuthoritiesPopulator,
                                                       LdapProperties ldapProperties) {
        LdapBindAuthenticationManagerFactory ldapBindAuthenticationManagerFactory =
                new LdapBindAuthenticationManagerFactory(contextSource);
        ldapBindAuthenticationManagerFactory.setUserDnPatterns(ldapProperties.getUserDnPattern());
        ldapBindAuthenticationManagerFactory.setLdapAuthoritiesPopulator(ldapAuthoritiesPopulator);
        return ldapBindAuthenticationManagerFactory.createAuthenticationManager();
    }
}