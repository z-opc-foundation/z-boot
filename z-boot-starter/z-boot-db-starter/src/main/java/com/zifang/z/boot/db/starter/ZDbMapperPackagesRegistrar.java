package com.zifang.z.boot.db.starter;

import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.env.Environment;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.util.StringUtils;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 将 z.db.mapper-packages 中的 Mapper 接口注册为 Spring Bean。
 */
public class ZDbMapperPackagesRegistrar implements ImportBeanDefinitionRegistrar, EnvironmentAware {

    private Environment environment;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {
        if (environment == null) return;
        String[] packages = org.springframework.boot.context.properties.bind.Binder.get(environment)
                .bind("z.db.mapper-packages", String[].class).orElse(new String[0]);
        Set<String> nonBlank = new LinkedHashSet<>();
        for (String pkg : packages) {
            if (StringUtils.hasText(pkg)) nonBlank.add(pkg.trim());
        }
        ZMapperScannerRegistrar.registerMappers(registry, nonBlank);
    }
}
