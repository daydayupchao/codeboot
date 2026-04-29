package jnpf.base.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jnpf.base.entity.BillNumEntity;
import jnpf.base.mapper.BillNumMapper;
import jnpf.base.service.BillNumService;
import jnpf.base.service.SuperServiceImpl;
import jnpf.util.RandomUtil;
import jnpf.util.StringUtil;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 单据递增序号
 *
 * @author JNPF开发平台组
 * @version v5.1.0
 * @copyright 引迈信息技术有限公司
 * @date 2024/9/4 9:28:31
 */
@Service
public class BillNumServiceImpl extends SuperServiceImpl<BillNumMapper, BillNumEntity> implements BillNumService {

    public void saveBillNum(BillNumEntity entity) {
        if (entity.getId() == null) {
            entity.setId(RandomUtil.uuId());
        }
        this.saveOrUpdate(entity);
    }

    public BillNumEntity getBillNum(String ruleId, String visualId, String flowId) {
        QueryWrapper<BillNumEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(BillNumEntity::getRuleId, ruleId);
        queryWrapper.lambda().eq(BillNumEntity::getVisualId, visualId);
        if (StringUtil.isNotEmpty(flowId)) {
            queryWrapper.lambda().eq(BillNumEntity::getFlowId, flowId);
        } else {
            queryWrapper.lambda().isNull(BillNumEntity::getFlowId);
        }
        List<BillNumEntity> list = this.list(queryWrapper);
        if (list.size() > 0) {
            BillNumEntity billNumEntity = list.stream().findFirst().orElse(null);
            return billNumEntity;
        }
        return null;
    }

    @Override
    public void removeByRuleId(String ruleId, String visualId, String flowId) {
        QueryWrapper<BillNumEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(BillNumEntity::getRuleId, ruleId);
        queryWrapper.lambda().eq(BillNumEntity::getVisualId, visualId);
        if (StringUtil.isNotEmpty(flowId)) {
            queryWrapper.lambda().eq(BillNumEntity::getFlowId, flowId);
        } else {
            queryWrapper.lambda().isNull(BillNumEntity::getFlowId);
        }
        this.remove(queryWrapper);
    }
}
