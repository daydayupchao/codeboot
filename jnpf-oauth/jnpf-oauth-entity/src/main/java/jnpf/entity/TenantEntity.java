package jnpf;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import jnpf.base.entity.SuperExtendEntity;
import lombok.Data;

import java.util.Date;

/**
 *
 * baseTenant
 * @版本： V3.1.0
 * @版权： 引迈信息技术有限公司（https://www.jnpfsoft.com）
 * @作者： JNPF开发平台组
 * @日期： 2020-12-17 16:09:07
 */
@Data
@TableName("base_tenant")
public class TenantEntity extends SuperExtendEntity.SuperExtendDEEntity<String> {

    @TableField("f_en_code")
    private String enCode;

    @TableField("f_full_name")
    private String fullName;

    @TableField("f_company_name")
    private String comPanyName;

    @TableField("f_expires_time")
    private Date expiresTime;

    @TableField("f_db_name")
    private String dbName;

    @TableField("f_ip_address")
    private String ipAddress;

    @TableField("f_ip_address_name")
    private String ipAddressName;

    @TableField("f_source_website")
    private String sourceWebsite;

    /**
     * 数据模式
     */
    @TableField("f_data_schema")
    private Integer dataSchema;
}
