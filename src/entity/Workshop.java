package entity;
/**
 * 车间实体类（对应数据库表 workshop_4531）
 * 字段与表结构完全一致
 */
public class Workshop {
    private String workshopId; // workshop_id（车间编号）
    private String workshopName;    // workshop_name（车间名称）
    private String workshopManager;    // workshop_manager（车间负责人）
    private Integer totalEquipment;    // total_equipment（设备总数）
    private Integer inUseEquipment;    // in_use_equipment（设备在用数）

    // 无参构造方法
    public Workshop() {}

    // 全参构造方法
    public Workshop(String workshopId, String workshopName, String workshopManager,
                    Integer totalEquipment, Integer inUseEquipment) {
        this.workshopId = workshopId;
        this.workshopName = workshopName;
        this.workshopManager = workshopManager;
        this.totalEquipment = totalEquipment;
        this.inUseEquipment = inUseEquipment;
    }

    // 所有字段的 getter 和 setter 方法
    public String getWorkshopId() {
        return workshopId;
    }

    public void setWorkshopId(String workshopId) {
        this.workshopId = workshopId;
    }

    public String getWorkshopName() {
        return workshopName;
    }

    public void setWorkshopName(String workshopName) {
        this.workshopName = workshopName;
    }

    public String getWorkshopManager() {
        return workshopManager;
    }

    public void setWorkshopManager(String workshopManager) {
        this.workshopManager = workshopManager;
    }

    public Integer getTotalEquipment() {
        return totalEquipment;
    }

    public void setTotalEquipment(Integer totalEquipment) {
        this.totalEquipment = totalEquipment;
    }

    public Integer getInUseEquipment() {
        return inUseEquipment;
    }

    public void setInUseEquipment(Integer inUseEquipment) {
        this.inUseEquipment = inUseEquipment;
    }
}