package com.example.smcom.pojo;

import lombok.Data;
import java.util.Date;

/**
 * 工单流转记录实体类
 */
@Data
public class RepairOrderLog {
    private Long id;
    private Long orderId;
    private Long operatorId;
    private String operatorName;
    private Integer operatorType;
    private String action;
    private Integer fromStatus;
    private Integer toStatus;
    private String remark;
    private Date createTime;
}
