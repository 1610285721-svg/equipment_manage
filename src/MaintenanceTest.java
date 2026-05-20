import entity.Maintenance;
import service.MaintenanceService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 维修记录功能测试类：验证新增、删除、修改、查询功能
 */
public class MaintenanceTest {
    public static void main(String[] args) {
        MaintenanceService maintenanceService = new MaintenanceService();

        // -------------------------- 测试1：新增维修记录 --------------------------
        System.out.println("=== 测试新增维修记录 ===");
        // 注意：需先新增设备EQ001_4531，否则外键校验失败
        Maintenance newMt = new Maintenance();
        newMt.setMaintenanceId("MT001_4531"); // 维修单号带学号后缀
        newMt.setEquipmentId("EQ001_4531");   // 关联已存在的设备
        newMt.setMaintenanceTime(new Date()); // 维修时间（当前日期）
        newMt.setFaultDescribe("主轴异响，更换轴承"); // 故障描述
        newMt.setMaintenanceCost(new BigDecimal("2800.00")); // 维修费用

        boolean addSuccess = maintenanceService.addMaintenance(newMt);
        System.out.println("新增维修记录结果：" + (addSuccess ? "成功" : "失败"));

        // -------------------------- 测试2：查询所有维修记录 --------------------------
        System.out.println("\n=== 测试查询所有维修记录 ===");
        List<Maintenance> allMtList = maintenanceService.getAllMaintenances();
        if (allMtList.isEmpty()) {
            System.out.println("未查询到维修记录");
        } else {
            for (Maintenance mt : allMtList) {
                System.out.println("维修单号：" + mt.getMaintenanceId() +
                        " | 设备编号：" + mt.getEquipmentId() +
                        " | 费用：" + mt.getMaintenanceCost() + "元");
            }
        }

        // -------------------------- 测试3：按设备编号查询维修记录 --------------------------
        System.out.println("\n=== 测试按设备编号查询维修记录（条件：EQ001_4531） ===");
        List<Maintenance> eqMtList = maintenanceService.queryMaintenanceByEquipmentId("EQ001_4531");
        if (eqMtList.isEmpty()) {
            System.out.println("未查询到设备EQ001_4531的维修记录");
        } else {
            for (Maintenance mt : eqMtList) {
                System.out.println("维修单号：" + mt.getMaintenanceId() +
                        " | 故障描述：" + mt.getFaultDescribe() +
                        " | 维修时间：" + mt.getMaintenanceTime());
            }
        }

        // -------------------------- 测试4：按单号查询维修记录 --------------------------
        System.out.println("\n=== 测试按单号查询维修记录（条件：MT001_4531） ===");
        Maintenance queryMt = maintenanceService.queryMaintenanceById("MT001_4531");
        if (queryMt != null) {
            System.out.println("查询到维修记录：" +
                    "单号=" + queryMt.getMaintenanceId() +
                    " | 设备=" + queryMt.getEquipmentId() +
                    " | 费用=" + queryMt.getMaintenanceCost() +
                    " | 故障=" + queryMt.getFaultDescribe());
        } else {
            System.out.println("未查询到单号为MT001_4531的维修记录");
        }

        // -------------------------- 测试5：修改维修记录（更新故障描述和费用） --------------------------
        System.out.println("\n=== 测试修改维修记录（更新故障描述和费用） ===");
        Maintenance updateMt = new Maintenance();
        updateMt.setMaintenanceId("MT001_4531"); // 要修改的维修单号
        updateMt.setEquipmentId("EQ001_4531");   // 设备号不可改（仅占位）
        updateMt.setMaintenanceTime(new Date()); // 维修时间更新为当前
        updateMt.setFaultDescribe("主轴异响，更换轴承+主轴校准"); // 故障描述补充
        updateMt.setMaintenanceCost(new BigDecimal("3500.00")); // 费用更新为3500

        boolean updateSuccess = maintenanceService.updateMaintenance(updateMt);
        System.out.println("修改维修记录结果：" + (updateSuccess ? "成功" : "失败"));

        // -------------------------- 测试6：删除维修记录 --------------------------
        System.out.println("\n=== 测试删除维修记录 ===");
        boolean deleteSuccess = maintenanceService.deleteMaintenance("MT001_4531");
        System.out.println("删除维修记录结果：" + (deleteSuccess ? "成功" : "失败"));
    }
}