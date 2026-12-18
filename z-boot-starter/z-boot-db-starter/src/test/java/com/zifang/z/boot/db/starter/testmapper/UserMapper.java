package com.zifang.z.boot.db.starter.testmapper;

import com.zifang.util.db.define.Insert;
import com.zifang.util.db.define.Mapper;
import com.zifang.util.db.define.Param;
import com.zifang.util.db.define.Select;

import java.util.List;

@Mapper
public interface UserMapper {

    @Insert("INSERT INTO t_user(name, age) VALUES(#{name}, #{age})")
    int insert(User user);

    @Select("SELECT id, name, age FROM t_user WHERE age >= #{minAge} ORDER BY id")
    List<User> findByMinAge(@Param("minAge") int minAge);

    @Select("SELECT id, name, age FROM t_user ORDER BY id")
    List<User> findAll();

    @Select("SELECT COUNT(*) FROM t_user")
    long count();
}
