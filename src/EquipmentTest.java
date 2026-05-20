import entity.Equipment;
import service.EquipmentService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 设备功能测试类：验证新增、删除、修改、查询功能
 */
public class EquipmentTest {
    public static void main(String[] args) {
        EquipmentService equipmentService = new EquipmentService();

        // -------------------------- 测试1：新增设备 --------------------------
        System.out.println("=== 测试新增设备 ===");
        Equipment newEq = new Equipment();
        newEq.setEquipmentId("EQ001_4531"); // 设备编号带学号后缀，符合命名规范
        newEq.setModel("CNC-2025");        // 型号
        newEq.setProductionDate(new Date()); // 出厂日期（当前日期）
        newEq.setPurchasePrice(new BigDecimal("150000.00")); // 采购价格（15万）
        newEq.setWorkshopId("WS001_4531");  // 所属车间（需提前在车间表创建WS001_4531）
        newEq.setManager("张工");           // 负责人
        newEq.setEquipmentStatus("in_use"); // 状态：在用

        boolean addSuccess = equipmentService.addEquipment(newEq);
        System.out.println("新增设备结果：" + (addSuccess ? "成功" : "失败"));

        // -------------------------- 测试2：查询设备 --------------------------
        System.out.println("\n=== 测试查询设备（条件：EQ001） ===");
        List<Equipment> queryList = equipmentService.queryEquipment("EQ001");
        if (queryList.isEmpty()) {
            System.out.println("未查询到设备");
        } else {
            for (Equipment eq : queryList) {
                System.out.println("设备编号：" + eq.getEquipmentId() +
                        " | 型号：" + eq.getModel() +
                        " | 状态：" + eq.getEquipmentStatus());
            }
        }

        // -------------------------- 测试3：按状态筛选设备 --------------------------
        System.out.println("\n=== 测试筛选“在用”设备 ===");
        List<Equipment> inUseList = equipmentService.filterEquipmentByStatus("in_use");
        if (inUseList != null && !inUseList.isEmpty()) {
            for (Equipment eq : inUseList) {
                System.out.println("在用设备：" + eq.getEquipmentId() + "（" + eq.getModel() + "）");
            }
        } else {
            System.out.println("未查询到在用设备");
        }

        // -------------------------- 测试4：修改设备（更新负责人） --------------------------
        System.out.println("\n=== 测试修改设备（更新负责人） ===");
        Equipment updateEq = new Equipment();
        updateEq.setEquipmentId("EQ001_4531"); // 要修改的设备编号
        updateEq.setModel("CNC-2025");        // 型号不变（需重新设置，否则会被置空）
        updateEq.setProductionDate(new Date()); // 出厂日期不变
        updateEq.setPurchasePrice(new BigDecimal("150000.00")); // 价格不变
        updateEq.setWorkshopId("WS001_4531");  // 车间不变
        updateEq.setManager("李工");           // 负责人改为“李工”
        updateEq.setEquipmentStatus("in_use"); // 状态不变

        boolean updateSuccess = equipmentService.updateEquipment(updateEq);
        System.out.println("修改设备结果：" + (updateSuccess ? "成功" : "失败"));

        // -------------------------- 测试5：删除设备（先确保无维修记录） --------------------------
        System.out.println("\n=== 测试删除设备 ===");
        boolean deleteSuccess = equipmentService.deleteEquipment("EQ001_4531");
        System.out.println("删除设备结果：" + (deleteSuccess ? "成功" : "失败"));
    }
}