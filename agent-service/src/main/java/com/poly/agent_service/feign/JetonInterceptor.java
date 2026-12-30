package com.poly.agent_service.feign;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

// Execute avant chaque appel Feign : recopie le jeton de l'utilisateur
// Sans lui, reservation-service repondrait 403
@Component
public class JetonInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate appelFeign) {
        // La requete HTTP que l'utilisateur a envoyee a l'agent
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributs) {
            String jeton = attributs.getRequest().getHeader("Authorization");
            if (jeton != null) {
                appelFeign.header("Authorization", jeton);
            }
        }
    }
}
