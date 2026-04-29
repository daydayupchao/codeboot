package jnpf.permission.mapper;


import jnpf.base.mapper.SuperMapper;
import jnpf.permission.entity.UserExtraEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserExtraMapper extends SuperMapper<UserExtraEntity> {
}
