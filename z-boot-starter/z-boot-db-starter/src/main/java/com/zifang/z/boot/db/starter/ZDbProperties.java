package com.zifang.z.boot.db.starter;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * z-util-jdbc 自研数据库 starter 配置（前缀 z.db）。
 * 数据源连接信息沿用 z.base.db.{module}.* → z.base.db.default.* 回退约定。
 */
@ConfigurationProperties(prefix = "z.db")
public class ZDbProperties {

    private boolean enabled = true;

    /** 数据源模块名，读取 z.base.db.{module}.*，缺省回退 z.base.db.default.* */
    private String module = "default";

    /** Mapper XML 位置，支持 Ant 模式与 classpath*: */
    private String mapperLocations = "classpath*:/mapper/**/*.xml";

    /** Mapper 接口扫描包（仅扫描带 @Mapper 注解的接口） */
    private String[] mapperPackages = new String[0];

    /** 是否装配物理分页拦截器 */
    private boolean paginationEnabled = true;

    /** 列名下划线转驼峰 */
    private boolean mapUnderscoreToCamelCase = true;

    /** null 值是否调用 setter */
    private boolean callSettersOnNulls = false;

    /** 非事务场景下 SqlSessionTemplate 使用自动提交连接 */
    private boolean autoCommit = true;

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }

    public String getMapperLocations() { return mapperLocations; }
    public void setMapperLocations(String mapperLocations) { this.mapperLocations = mapperLocations; }

    public String[] getMapperPackages() { return mapperPackages; }
    public void setMapperPackages(String[] mapperPackages) { this.mapperPackages = mapperPackages; }

    public boolean isPaginationEnabled() { return paginationEnabled; }
    public void setPaginationEnabled(boolean paginationEnabled) { this.paginationEnabled = paginationEnabled; }

    public boolean isMapUnderscoreToCamelCase() { return mapUnderscoreToCamelCase; }
    public void setMapUnderscoreToCamelCase(boolean mapUnderscoreToCamelCase) { this.mapUnderscoreToCamelCase = mapUnderscoreToCamelCase; }

    public boolean isCallSettersOnNulls() { return callSettersOnNulls; }
    public void setCallSettersOnNulls(boolean callSettersOnNulls) { this.callSettersOnNulls = callSettersOnNulls; }

    public boolean isAutoCommit() { return autoCommit; }
    public void setAutoCommit(boolean autoCommit) { this.autoCommit = autoCommit; }
}
