package entity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 设备实体类（对应数据库表 equipment_4531）
 * 字段与表结构完全一致
 */
public class Equipment {
    private String equipmentId;     // equipment_id（设备编号）
    private String model;           // model（型号）
    private Date productionDate;    // production_date（出厂日期）
    private BigDecimal purchasePrice;    // purchase_price（采购价格）
    private String workshopId;    // workshop_id（所属车间）
    private String manager;    // manager（负责人）
    private String equipmentStatus;    // equipment_status（设备状态：in_use/repair/scrapped）

    // 无参构造方法（必须有，后续查询结果封装需要）
    public Equipment() {}

    // 全参构造方法（新增设备时直接创建对象）
    public Equipment(String equipmentId, String model, Date productionDate,
                     BigDecimal purchasePrice, String workshopId, String manager, String equipmentStatus) {
        this.equipmentId = equipmentId;
        this.model = model;
        this.productionDate = productionDate;
        this.purchasePrice = purchasePrice;
        this.workshopId = workshopId;
        this.manager = manager;
        this.equipmentStatus = equipmentStatus;
    }

    // 所有字段的 getter 和 setter 方法（用于获取/修改对象属性）
    public String getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(String equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Date getProductionDate() {
        return productionDate;
    }

    public void setProductionDate(Date productionDate) {
        this.productionDate = productionDate;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public String getWorkshopId() {
        return workshopId;
    }

    public void setWorkshopId(String workshopId) {
        this.workshopId = workshopId;
    }

    public String getManager() {
        return manager;
    }

    public void setManager(String manager) {
        this.manager = manager;
    }

    public String getEquipmentStatus() {
        return equipmentStatus;
    }

    public void setEquipmentStatus(String equipmentStatus) {
        this.equipmentStatus = equipmentStatus;
    }
}