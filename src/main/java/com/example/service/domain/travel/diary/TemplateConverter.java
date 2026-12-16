package com.example.service.domain.travel.diary;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * 폼/쿼리 파라미터의 template 값을 대소문자 구분 없이 {@link Template}으로 변환한다.
 * (multipart/form-data 요청의 @ModelAttribute 바인딩에 사용, Spring Boot가 Converter 빈을 MVC에 자동 등록)
 */
@Component
public class TemplateConverter implements Converter<String, Template> {

    @Override
    public Template convert(String source) {
        return Template.from(source);
    }
}
