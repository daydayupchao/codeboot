package jnpf.base.mapper;

import jnpf.base.mapper.SuperMapper;
import jnpf.base.entity.PrintLogEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface PrintLogMapper extends SuperMapper<PrintLogEntity> {
}