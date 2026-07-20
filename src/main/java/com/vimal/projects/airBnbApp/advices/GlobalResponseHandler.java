package com.vimal.projects.airBnbApp.advices;

import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.util.List;

@RestControllerAdvice(basePackages = "com.vimal.projects.airBnbApp.controller")
public class GlobalResponseHandler implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType, Class<? extends HttpMessageConverter<?>> selectedConverterType, ServerHttpRequest request, ServerHttpResponse response) {
        List<String> allowedRoutes=List.of("/v3/api-docs","/actuator");

        boolean isAllowed=allowedRoutes
                .stream()
                .anyMatch(route->request.getURI().getPath().contains(route));

        if(body instanceof ApiResponse<?> || isAllowed) {
            return body;
        }

        return new ApiResponse<>(body);
    }
}

//https://chatgpt.com/c/69b21266-38ac-832f-9203-a15d31d8f137
//
//ResponseBodyAdvice is an interface provided by Spring.
//
//Purpose:
//
//It allows you to intercept every controller response and modify it before sending it to the client.
//
//ResponseBodyAdvice is a Spring mechanism used to intercept and modify controller responses before they are written to the HTTP response body.
//
//supports() decides whether the advice should apply to a particular response.
//
//beforeBodyWrite() is executed just before sending the response to the client, allowing modification of the response body.