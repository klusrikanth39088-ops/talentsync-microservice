package com.talentsync.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;
import static org.springframework.web.reactive.function.server.ServerResponse.ok;

@Configuration
public class StaticIndexConfig {

    @Bean
    public RouterFunction<ServerResponse> staticPagesRouter(
            @Value("classpath:/static/index.html") Resource indexHtml,
            @Value("classpath:/static/login.html") Resource loginHtml,
            @Value("classpath:/static/candidate.html") Resource candidateHtml,
            @Value("classpath:/static/hr.html") Resource hrHtml,
            @Value("classpath:/static/hr.js") Resource hrJs,
            @Value("classpath:/static/style.css") Resource styleCss) {
        return route(GET("/"), req -> ok().contentType(MediaType.TEXT_HTML).bodyValue(indexHtml))
                .andRoute(GET("/login.html"), req -> ok().contentType(MediaType.TEXT_HTML).bodyValue(loginHtml))
                .andRoute(GET("/candidate.html"), req -> ok().contentType(MediaType.TEXT_HTML).bodyValue(candidateHtml))
                .andRoute(GET("/hr.html"), req -> ok().contentType(MediaType.TEXT_HTML).bodyValue(hrHtml))
                .andRoute(GET("/hr.js"), req -> ok().contentType(MediaType.valueOf("application/javascript")).bodyValue(hrJs))
                .andRoute(GET("/style.css"), req -> ok().contentType(MediaType.valueOf("text/css")).bodyValue(styleCss));
    }
}
