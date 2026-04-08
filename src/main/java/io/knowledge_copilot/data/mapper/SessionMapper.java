package io.knowledge_copilot.data.mapper;

import io.knowledge_copilot.data.dto.request.AuthenticateUserRequestDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class SessionMapper {
    public UsernamePasswordAuthenticationToken
    toUsernamePasswordAuthenticationToken(AuthenticateUserRequestDto request) {
        UsernamePasswordAuthenticationToken response =
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password());

        if (RequestContextHolder.getRequestAttributes() != null) {
            ServletRequestAttributes servletRequestAttributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest httpServletRequest = servletRequestAttributes.getRequest();
            WebAuthenticationDetails webAuthenticationDetails = new WebAuthenticationDetails(httpServletRequest);
            response.setDetails(webAuthenticationDetails);
        }

        return response;
    }
}
