package com.zifang.z.boot.db.starter;

import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanNameGenerator;
import org.springframework.context.annotation.AnnotationBeanNameGenerator;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.core.type.filter.TypeFilter;
import org.springframework.util.ClassUtils;
import org.springframework.util.StringUtils;

import java.lang.annotation.Annotation;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 解析 @ZMapperScan 并注册 Mapper 接口 Bean 定义。
 */
public class ZMapperScannerRegistrar implements ImportBeanDefinitionRegistrar {

    private static final String Z_MAPPER_ANNOTATION = "com.zifang.util.db.define.Mapper";
    private static final String MYBATIS_MAPPER_ANNOTATION = "org.apache.ibatis.annotations.Mapper";

    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {
        AnnotationAttributes attrs = AnnotationAttributes.fromMap(
                importingClassMetadata.getAnnotationAttributes(ZMapperScan.class.getName()));
        Set<String> packages = new LinkedHashSet<>();
        Class<? extends Annotation> annotationClass = Annotation.class;
        if (attrs != null) {
            for (String p : attrs.getStringArray("value")) {
                if (StringUtils.hasText(p)) packages.add(p);
            }
            for (String p : attrs.getStringArray("basePackages")) {
                if (StringUtils.hasText(p)) packages.add(p);
            }
            for (Class<?> c : attrs.getClassArray("basePackageClasses")) {
                packages.add(ClassUtils.getPackageName(c));
            }
            Class<?> configured = attrs.getClass("annotationClass");
            if (configured != null && configured.isAnnotation()) {
                @SuppressWarnings("unchecked")
                Class<? extends Annotation> cast = (Class<? extends Annotation>) configured;
                annotationClass = cast;
            }
        } else {
            packages.add(ClassUtils.getPackageName(importingClassMetadata.getClassName()));
        }
        Set<Class<?>> mappers = findMapperInterfaces(packages, annotationClass);
        registerMapperBeans(registry, mappers);
    }

    static void registerMappers(BeanDefinitionRegistry registry, Set<String> packages) {
        registerMapperBeans(registry, findMapperInterfaces(packages, Annotation.class));
    }

    static void registerMapperBeans(BeanDefinitionRegistry registry, Set<Class<?>> mapperInterfaces) {
        BeanNameGenerator beanNameGenerator = AnnotationBeanNameGenerator.INSTANCE;
        for (Class<?> mapperInterface : mapperInterfaces) {
            org.springframework.beans.factory.support.GenericBeanDefinition holder =
                    new org.springframework.beans.factory.support.GenericBeanDefinition();
            holder.setBeanClassName(mapperInterface.getName());
            String beanName = beanNameGenerator.generateBeanName(holder, registry);
            if (registry.containsBeanDefinition(beanName)) {
                beanName = mapperInterface.getName();
            }
            if (registry.containsBeanDefinition(beanName)) continue;
            AbstractBeanDefinition definition = BeanDefinitionBuilder
                    .genericBeanDefinition(ZMapperFactoryBean.class)
                    .addPropertyValue("mapperInterface", mapperInterface)
                    .getBeanDefinition();
            definition.setAutowireMode(AbstractBeanDefinition.AUTOWIRE_BY_TYPE);
            registry.registerBeanDefinition(beanName, definition);
        }
    }

    static Set<Class<?>> findMapperInterfaces(Set<String> packages, Class<? extends Annotation> annotationClass) {
        Set<Class<?>> result = new LinkedHashSet<>();
        if (packages == null || packages.isEmpty()) return result;
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false) {
            @Override
            protected boolean isCandidateComponent(AnnotatedBeanDefinition beanDefinition) {
                return beanDefinition.getMetadata().isInterface() && beanDefinition.getMetadata().isIndependent();
            }
        };
        scanner.addIncludeFilter(filterFor(annotationClass));
        ClassLoader cl = ZMapperScannerRegistrar.class.getClassLoader();
        for (String pkg : packages) {
            if (!StringUtils.hasText(pkg)) continue;
            for (BeanDefinition candidate : scanner.findCandidateComponents(pkg)) {
                String className = candidate.getBeanClassName();
                if (className == null) continue;
                try {
                    result.add(ClassUtils.forName(className, cl));
                } catch (ClassNotFoundException e) {
                    throw new IllegalStateException("加载 Mapper 接口失败: " + className, e);
                }
            }
        }
        return result;
    }

    private static TypeFilter defaultFilters() {
        return (metadataReader, metadataReaderFactory) -> metadataReader.getAnnotationMetadata().getAnnotationAttributes(Z_MAPPER_ANNOTATION) != null
                || metadataReader.getAnnotationMetadata().getAnnotationAttributes(MYBATIS_MAPPER_ANNOTATION) != null;
    }

    private static TypeFilter filterFor(Class<? extends Annotation> annotationClass) {
        if (annotationClass == null || annotationClass == Annotation.class) return defaultFilters();
        return new AnnotationTypeFilter(annotationClass);
    }
}
