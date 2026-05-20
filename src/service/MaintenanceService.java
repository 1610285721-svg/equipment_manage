package service;

import dao.MaintenanceDAO;
import entity.Maintenance;

import java.util.List;
import java.math.BigDecimal;
import java.util.ArrayList;

/**
 * 维修记录业务逻辑层（Service）：封装业务规则
 */
public class MaintenanceService {
    private MaintenanceDAO maintenanceDAO = new MaintenanceDAO();

    /**
     * 新增维修记录（带完整业务校验）
     */
    public boolean addMaintenance(Maintenance maintenance) {
        // 1. 校验必填字段非空
        if (maintenance.getMaintenanceId() == null || maintenance.getMaintenanceId().trim().isEmpty()) {
            System.out.println("新增失败：维修单号不能为空！");
            return false;
        }
        if (maintenance.getEquipmentId() == null || maintenance.getEquipmentId().trim().isEmpty()) {
            System.out.println("新增失败：设备编号不能为空！");
            return false;
        }
        if (maintenance.getFaultDescribe() == null || maintenance.getFaultDescribe().trim().isEmpty()) {
            System.out.println("新增失败：故障描述不能为空！");
            return false;
        }

        // 2. 校验维修费用非负
        if (maintenance.getMaintenanceCost() == null || maintenance.getMaintenanceCost().compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("新增失败：维修费用不能为负数！");
            return false;
        }

        // 3. 校验维修单号唯一
        if (maintenanceDAO.queryMaintenanceById(maintenance.getMaintenanceId()) != null) {
            System.out.println("新增失败：维修单号" + maintenance.getMaintenanceId() + "已存在！");
            return false;
        }

        // 4. 调用DAO新增
        return maintenanceDAO.addMaintenance(maintenance);
    }

    /**
     * 修改维修记录（带校验）
     */
    public boolean updateMaintenance(Maintenance maintenance) {
        // 1. 校验记录是否存在
        if (maintenanceDAO.queryMaintenanceById(maintenance.getMaintenanceId()) == null) {
            System.out.println("修改失败：维修单号" + maintenance.getMaintenanceId() + "不存在！");
            return false;
        }

        // 2. 校验费用非负
        if (maintenance.getMaintenanceCost().compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("修改失败：维修费用不能为负数！");
            return false;
        }

        // 3. 调用DAO修改
        return maintenanceDAO.updateMaintenance(maintenance);
    }

    /**
     * 删除维修记录（带校验）
     */
    public boolean deleteMaintenance(String maintenanceId) {
        // 1. 校验单号非空
        if (maintenanceId == null || maintenanceId.trim().isEmpty()) {
            System.out.println("删除失败：维修单号不能为空！");
            return false;
        }

        // 2. 校验记录是否存在
        if (maintenanceDAO.queryMaintenanceById(maintenanceId) == null) {
            System.out.println("删除失败：维修单号" + maintenanceId + "不存在！");
            return false;
        }

        // 3. 调用DAO删除
        return maintenanceDAO.deleteMaintenance(maintenanceId);
    }

    /**
     * 按单号查询维修记录
     */
    public Maintenance queryMaintenanceById(String maintenanceId) {
        if (maintenanceId == null || maintenanceId.trim().isEmpty()) {
            System.out.println("查询失败：维修单号不能为空！");
            return null;
        }
        return maintenanceDAO.queryMaintenanceById(maintenanceId);
    }

    /**
     * 按设备编号查询维修记录
     */
    public List<Maintenance> queryMaintenanceByEquipmentId(String equipmentId) {
        if (equipmentId == null || equipmentId.trim().isEmpty()) {
            System.out.println("查询失败：设备编号不能为空！");
            return new ArrayList<>();
        }
        return maintenanceDAO.queryMaintenanceByEquipmentId(equipmentId);
    }

    /**
     * 查询所有维修记录
     */
    public List<Maintenance> getAllMaintenances() {
        return maintenanceDAO.queryAllMaintenances();
    }
    public List<Maintenance> queryMaintenanceByMultiCondition(String startDate, String endDate, String faultType, String equipmentId) {
        // 空值处理
        startDate = (startDate == null || startDate.trim().isEmpty()) ? null : startDate.trim();
        endDate = (endDate == null || endDate.trim().isEmpty()) ? null : endDate.trim();
        faultType = (faultType == null || faultType.trim().isEmpty()) ? null : faultType.trim();
        equipmentId = (equipmentId == null || equipmentId.trim().isEmpty()) ? null : equipmentId.trim();

        return maintenanceDAO.queryMaintenanceByMultiCondition(startDate, endDate, faultType, equipmentId);
    }

}