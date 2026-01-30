package com.innolaser.security;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Auditar {
    String accion();
    String detalle() default "";
}
