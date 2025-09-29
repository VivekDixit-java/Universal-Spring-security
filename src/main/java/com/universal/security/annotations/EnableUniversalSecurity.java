package com.universal.security.annotations;

import com.universal.security.UniversalSecurityAutoConfiguration;
import org.springframework.context.annotation.Import;
import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(UniversalSecurityAutoConfiguration.class)
public @interface EnableUniversalSecurity {
}