package com.zifang.z.boot.db.starter;

import org.springframework.context.annotation.Import;

import java.lang.annotation.Annotation;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 扫描 Mapper 接口并注册为可直接注入的 Spring Bean（对标 mybatis-spring @MapperScan）。
 * 缺省扫描带自研 @Mapper 或 MyBatis @Mapper 注解的接口。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Import(ZMapperScannerRegistrar.class)
public @interface ZMapperScan {

    String[] value() default {};

    String[] basePackages() default {};

    Class<?>[] basePackageClasses() default {};

    /** 指定注解过滤；缺省识别自研与 MyBatis @Mapper */
    Class<? extends Annotation> annotationClass() default Annotation.class;
}
