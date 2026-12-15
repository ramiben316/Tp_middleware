package com.app.listings.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import java.lang.reflect.Method;

@Configuration
public class OpenApiConfig {
    private boolean hasVersion(Method method, String version) {
        RequestMapping mapping = AnnotatedElementUtils.findMergedAnnotation(method, RequestMapping.class);
        return mapping != null && version.equals(mapping.version());
    }
    @Bean public GroupedOpenApi listingsV1() {
        return GroupedOpenApi.builder().group("listings-v1")
                .addOpenApiMethodFilter(method -> hasVersion(method, "1"))
                .addOpenApiCustomizer(openApi -> openApi.getInfo().setTitle("Listings API V1"))
                .build();
    }
    @Bean public GroupedOpenApi listingsV2() {
        return GroupedOpenApi.builder().group("listings-v2")
                .addOpenApiMethodFilter(method -> hasVersion(method, "2"))
                .addOpenApiCustomizer(openApi -> openApi.getInfo().setTitle("Listings API V2"))
                .build();
    }
}
