package service;

import dao.EquipmentDAO;
import entity.Equipment;

import java.util.ArrayList;
import java.util.List;

/**
 * 设备业务逻辑层（Service）：封装设备管理的业务规则
 */
public class EquipmentService {
    // 依赖EquipmentDAO：通过DAO操作数据库
    private EquipmentDAO equipmentDAO = new EquipmentDAO();

    //新增设备
    public boolean addEquipment(Equipment equipment) {
        // 1. 业务校验：设备编号是否为空
        if (equipment.getEquipmentId() == null || equipment.getEquipmentId().trim().isEmpty()) {
            System.out.println("新增失败：设备编号不能为空！");
            return false;
        }
        // 2. 业务校验：设备编号是否已存在（避免主键重复）
        if (isEquipmentIdExists(equipment.getEquipmentId())) {
            System.out.println("新增失败：设备编号" + equipment.getEquipmentId() + "已存在！");
            return false;
        }
        // 3. 业务校验：设备状态是否合法（in_use/repair/scrapped）
        String status = equipment.getEquipmentStatus();
        if (!"in_use".equals(status) && !"repair".equals(status) && !"scrapped".equals(status)) {
            System.out.println("新增失败：设备状态只能是in_use（在用）、repair（维修中）、scrapped（报废）！");
            return false;
        }
        // 4. 调用DAO新增设备
        return equipmentDAO.addEquipment(equipment);
    }

    //删除设备（复用DAO的“仅删除未使用设备”逻辑）
    public boolean deleteEquipment(String equipmentId) {
        // 校验设备编号是否存在
        if (!isEquipmentIdExists(equipmentId)) {
            System.out.println("删除失败：设备编号" + equipmentId + "不存在！");
            return false;
        }
        return equipmentDAO.deleteEquipment(equipmentId);
    }

    //修改设备（带校验：设备编号必须存在）
    public boolean updateEquipment(Equipment equipment) {
        if (!isEquipmentIdExists(equipment.getEquipmentId())) {
            System.out.println("修改失败：设备编号" + equipment.getEquipmentId() + "不存在！");
            return false;
        }
        return equipmentDAO.updateEquipment(equipment);
    }

    //多条件查询设备
    public List<Equipment> queryEquipment(String condition) {
        return equipmentDAO.queryEquipment(condition);
    }

    //按状态筛选设备
    public List<Equipment> filterEquipmentByStatus(String status) {
        // 校验状态合法性
        if (!"in_use".equals(status) && !"repair".equals(status) && !"scrapped".equals(status)) {
            System.out.println("筛选失败：设备状态只能是in_use、repair、scrapped！");
            return null;
        }
        return equipmentDAO.filterEquipmentByStatus(status);
    }

    //辅助方法：判断设备编号是否已存在
    private boolean isEquipmentIdExists(String equipmentId) {
        // 调用DAO的查询方法：按设备编号精确查询，若返回非空则存在
        List<Equipment> list = equipmentDAO.queryEquipment(equipmentId);
        // 遍历列表，判断是否有完全匹配的设备编号（模糊查询可能返回相似结果，需精确匹配）
        for (Equipment eq : list) {
            if (eq.getEquipmentId().equals(equipmentId)) {
                return true;
            }
        }
        return false;
    }

    public Equipment queryEquipmentById(String equipmentId) {
        if (equipmentId == null || equipmentId.trim().isEmpty()) {
            System.out.println("查询失败：设备编号不能为空！");
            return null;
        }
        return equipmentDAO.queryEquipmentById(equipmentId);
    }

    //按车间编号查询该车间下的所有设备（对外提供接口）
    public List<Equipment> queryEquipmentByWorkshopId(String workshopId) {
        if (workshopId == null || workshopId.trim().isEmpty()) {
            System.out.println("查询失败：车间编号不能为空！");
            return new ArrayList<>();
        }
        return equipmentDAO.queryEquipmentByWorkshopId(workshopId);
    }
    public List<Equipment> fuzzyQueryEquipment(String keyword) {
        return this.queryEquipment(keyword);
    }
}