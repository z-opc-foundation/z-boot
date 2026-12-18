package com.zifang.z.boot.db.starter;

import com.zifang.util.db.mapping.Configuration;

/**
 * 自定义 Configuration 的扩展点，在 starter 完成数据源、Mapper 注册后回调。
 */
@FunctionalInterface
public interface ZDbCustomizer {

    void customize(Configuration configuration);
}
