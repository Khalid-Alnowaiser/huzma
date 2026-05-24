package com.huzma.sndr.autoconfigure;

import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.util.StringUtils;

/**
 * Matches only when {@code huzma.sndr.api-key} has non-blank text.
 *
 * <p>{@code @ConditionalOnProperty} treats an empty string as "present", but a blank key is
 * useless — and demo configs commonly resolve {@code ${SNDR_API_KEY:}} to {@code ""} when the
 * variable is unset. This keeps the app bootable in that case instead of failing fast.
 */
class OnSndrApiKeyCondition implements Condition {

    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        return StringUtils.hasText(context.getEnvironment().getProperty("huzma.sndr.api-key"));
    }
}
