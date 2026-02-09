package com.peluware.licensingfy.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.util.StdConverter;
import com.fasterxml.jackson.datatype.jsonorg.JsonOrgModule;
import com.peluware.domain.Page;
import com.peluware.licensingfy.dto.response.PageResponse;
import io.quarkus.jackson.ObjectMapperCustomizer;

import jakarta.inject.Singleton;

@Singleton
public class GlobalObjectMapperCustomizer implements ObjectMapperCustomizer {
    @Override
    public void customize(ObjectMapper mapper) {
        mapper.registerModule(new JsonOrgModule());
        mapper.registerModule(new PageModule());
    }

    public static class PageModule extends SimpleModule {
        public PageModule() {
            setMixInAnnotation(Page.class, WrappingMixing.class);
        }
    }

    @JsonSerialize(converter = PageResponseConverter.class)
    abstract static class WrappingMixing {
    }

    static class PageResponseConverter extends StdConverter<Page<?>, PageResponse<?>> {

        @Override
        public PageResponse<?> convert(Page<?> value) {
            return value == null ? null : new PageResponse<>(value);
        }
    }
}
