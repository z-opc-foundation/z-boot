package com.zifang.z.boot.db.starter.testmapper;

import com.zifang.util.db.define.Mapper;

import java.util.List;

@Mapper
public interface UserXmlMapper {

    long countAll();

    List<User> findAll();

    User findByName(String name);
}
