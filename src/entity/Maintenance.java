package entity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 维修记录实体类（对应数据库表 maintenance_4531）
 * 字段与表结构完全一致
 */
public class Maintenance {

    private String maintenanceId;    // maintenance_id（维修单号）
    private String equipmentId;      // equipment_id（设备编号）
    private Date maintenanceTime;    // maintenance_time（维修时间）
    private String faultDescribe;    // fault_describe（故障描述）
    private BigDecimal maintenanceCost;    // maintenance_cost（维修费用）

    // 无参构造方法
    public Maintenance() {}

    // 全参构造方法
    public Maintenance(String maintenanceId, String equipmentId, Date maintenanceTime,
                       String faultDescribe, BigDecimal maintenanceCost) {
        this.maintenanceId = maintenanceId;
        this.equipmentId = equipmentId;
        this.maintenanceTime = maintenanceTime;
        this.faultDescribe = faultDescribe;
        this.maintenanceCost = maintenanceCost;
    }

    // 所有字段的 getter 和 setter 方法
    public String getMaintenanceId() {
        return maintenanceId;
    }

    public void setMaintenanceId(String maintenanceId) {
        this.maintenanceId = maintenanceId;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(String equipmentId) {
        this.equipmentId = equipmentId;
    }

    public Date getMaintenanceTime() {
        return maintenanceTime;
    }

    public void setMaintenanceTime(Date maintenanceTime) {
        this.maintenanceTime = maintenanceTime;
    }

    public String getFaultDescribe() {
        return faultDescribe;
    }

    public void setFaultDescribe(String faultDescribe) {
        this.faultDescribe = faultDescribe;
    }

    public BigDecimal getMaintenanceCost() {
        return maintenanceCost;
    }

    public void setMaintenanceCost(BigDecimal maintenanceCost) {
        this.maintenanceCost = maintenanceCost;
    }
}