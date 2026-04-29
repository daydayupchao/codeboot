

package jnpf.message.model.sendconfigrecord;


import lombok.Data;

import java.sql.Time;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.alibaba.fastjson.annotation.JSONField;

import java.math.BigDecimal;
import java.util.List;

/**
 * @版本： V3.2.0
 * @版权： 引迈信息技术有限公司（https://www.jnpfsoft.com）
 * @作者： JNPF开发平台组
 * @日期： 2022-09-21
 */
@Data
public class SendConfigRecordListVO {
    private String id;


    /**
     * 发送配置id
     **/
    @JSONField(name = "sendConfigId")
    private String sendConfigId;

    /**
     * 消息来源
     **/
    @JSONField(name = "messageSource")
    private String messageSource;

    /**
     * 被引用id
     **/
    @JSONField(name = "usedId")
    private String usedId;

    /**
     * 创建时间
     **/
    @JSONField(name = "creatorTime")
    private Long creatorTime;

    /**
     * 创建人员
     **/
    @JSONField(name = "creatorUserId")
    private String creatorUserId;

    /**
     * 修改时间
     **/
    @JSONField(name = "lastModifyTime")
    private Long lastModifyTime;

    /**
     * 修改人员
     **/
    @JSONField(name = "lastModifyUserId")
    private String lastModifyUserId;


}