package com.example.newsaggregator.core.validation;

import com.example.newsaggregator.core.exception.NewsValidationException;

import java.lang.reflect.Field;

/** Проверяет поля, помеченные пользовательской аннотацией, через Reflection API. */
public final class ReflectiveValidator {
    private ReflectiveValidator() {}

    public static void validate(Object target) {
        if (target == null) throw new NewsValidationException("Объект для проверки не задан");
        for (Field field : target.getClass().getDeclaredFields()) {
            NotBlankValue rule = field.getAnnotation(NotBlankValue.class);
            if (rule == null) continue;
            try {
                field.setAccessible(true);
                Object value = field.get(target);
                if (value == null || value.toString().isBlank()) {
                    throw new NewsValidationException(field.getName() + ": " + rule.message());
                }
            } catch (IllegalAccessException exception) {
                throw new NewsValidationException("Не удалось проверить поле " + field.getName());
            }
        }
    }
}
