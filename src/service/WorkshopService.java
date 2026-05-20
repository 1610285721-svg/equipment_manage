package service;

import java.util.List;

import dao.WorkshopDAO;
import entity.Workshop;
/**
 * 车间业务逻辑层（Service）：封装业务规则、数据校验，解耦DAO层与上层
 * 所有业务操作通过Service层调用，避免DAO层直接暴露
 * @Author 梁法恩
 * @Date 2025-12-29
 */
public class WorkshopService {
    // 依赖DAO层对象（组合关系，Service层不直接操作数据库）
    private final WorkshopDAO workshopDAO = new WorkshopDAO();

    /**
     * 新增车间（带完整业务校验）
     * 校验规则：1.车间编号非空 2.车间编号唯一 3.设备数非负 4.必填字段非空
     */
    public boolean addWorkshop(Workshop workshop) {
        // 1. 校验必填字段非空
        if (workshop.getWorkshopId() == null || workshop.getWorkshopId().trim().isEmpty()) {
            System.out.println("新增失败：车间编号不能为空！");
            return false;
        }
        if (workshop.getWorkshopName() == null || workshop.getWorkshopName().trim().isEmpty()) {
            System.out.println("新增失败：车间名称不能为空！");
            return false;
        }
        if (workshop.getWorkshopManager() == null || workshop.getWorkshopManager().trim().isEmpty()) {
            System.out.println("新增失败：车间负责人不能为空！");
            return false;
        }

        // 2. 校验设备数非负
        if (workshop.getTotalEquipment() == null || workshop.getTotalEquipment() < 0) {
            System.out.println("新增失败：设备总数不能为负数！");
            return false;
        }
        if (workshop.getInUseEquipment() == null || workshop.getInUseEquipment() < 0) {
            System.out.println("新增失败：在用设备数不能为负数！");
            return false;
        }

        // 3. 校验在用设备数不能超过总设备数
        if (workshop.getInUseEquipment() > workshop.getTotalEquipment()) {
            System.out.println("新增失败：在用设备数不能超过设备总数！");
            return false;
        }

        // 4. 校验车间编号唯一（避免主键重复）
        if (workshopDAO.queryWorkshopById(workshop.getWorkshopId()) != null) {
            System.out.println("新增失败：车间编号" + workshop.getWorkshopId() + "已存在！");
            return false;
        }

        // 5. 调用DAO层执行新增
        return workshopDAO.addWorkshop(workshop);
    }

    /**
     * 修改车间信息（带业务校验）
     */
    public boolean updateWorkshop(Workshop workshop) {
        // 1. 校验车间是否存在
        if (workshopDAO.queryWorkshopById(workshop.getWorkshopId()) == null) {
            System.out.println("修改失败：车间编号" + workshop.getWorkshopId() + "不存在！");
            return false;
        }

        // 2. 校验设备数规则（同新增）
        if (workshop.getTotalEquipment() < 0) {
            System.out.println("修改失败：设备总数不能为负数！");
            return false;
        }
        if (workshop.getInUseEquipment() < 0) {
            System.out.println("修改失败：在用设备数不能为负数！");
            return false;
        }
        if (workshop.getInUseEquipment() > workshop.getTotalEquipment()) {
            System.out.println("修改失败：在用设备数不能超过设备总数！");
            return false;
        }

        // 3. 调用DAO层执行修改
        return workshopDAO.updateWorkshop(workshop);
    }

    /**
     * 删除车间（带业务校验）
     */
    public boolean deleteWorkshop(String workshopId) {
        // 1. 校验车间编号非空
        if (workshopId == null || workshopId.trim().isEmpty()) {
            System.out.println("删除失败：车间编号不能为空！");
            return false;
        }

        // 2. 校验车间是否存在
        if (workshopDAO.queryWorkshopById(workshopId) == null) {
            System.out.println("删除失败：车间编号" + workshopId + "不存在！");
            return false;
        }

        // 3. 调用DAO层执行删除（DAO层已校验是否关联设备）
        return workshopDAO.deleteWorkshop(workshopId);
    }

    /**
     * 按编号查询车间（对外提供查询接口）
     */
    public Workshop queryWorkshopById(String workshopId) {
        if (workshopId == null || workshopId.trim().isEmpty()) {
            System.out.println("查询失败：车间编号不能为空！");
            return null;
        }
        return workshopDAO.queryWorkshopById(workshopId);
    }

    /**
     * 查询所有车间（对外提供批量查询接口）
     */
    public List<Workshop> getAllWorkshops() {
        return workshopDAO.queryAllWorkshops();
    }

    /**
     * 校验车间是否存在（供EquipmentService调用，避免设备新增时外键冲突）
     */
    public boolean isWorkshopExists(String workshopId) {
        if (workshopId == null || workshopId.trim().isEmpty()) {
            return false;
        }
        return workshopDAO.queryWorkshopById(workshopId) != null;
    }

}