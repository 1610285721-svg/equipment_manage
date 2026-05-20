import java.util.List;
import entity.Workshop;
import service.WorkshopService;

/**
 * 车间功能测试类：验证新增、删除、修改、查询功能
 */
public class WorkshopTest {
    public static void main(String[] args) {
        WorkshopService workshopService = new WorkshopService();

        // -------------------------- 测试1：新增车间 --------------------------
        System.out.println("=== 测试新增车间 ===");
        Workshop newWs = new Workshop();
        newWs.setWorkshopId("WS001_4531"); // 车间编号带学号后缀，符合命名规范
        newWs.setWorkshopName("机械加工车间"); // 车间名称
        newWs.setWorkshopManager("王主任"); // 车间负责人
        newWs.setTotalEquipment(0); // 初始设备总数
        newWs.setInUseEquipment(0); // 初始在用设备数

        boolean addSuccess = workshopService.addWorkshop(newWs);
        System.out.println("新增车间结果：" + (addSuccess ? "成功" : "失败"));

        // -------------------------- 测试2：查询所有车间 --------------------------
        System.out.println("\n=== 测试查询所有车间 ===");
        List<Workshop> allWsList = workshopService.getAllWorkshops();
        if (allWsList.isEmpty()) {
            System.out.println("未查询到车间");
        } else {
            for (Workshop ws : allWsList) {
                System.out.println("车间编号：" + ws.getWorkshopId() +
                        " | 名称：" + ws.getWorkshopName() +
                        " | 负责人：" + ws.getWorkshopManager());
            }
        }

        // -------------------------- 测试3：按编号查询车间 --------------------------
        System.out.println("\n=== 测试按编号查询车间（条件：WS001_4531） ===");
        Workshop queryWs = workshopService.queryWorkshopById("WS001_4531");
        if (queryWs != null) {
            System.out.println("查询到车间：" +
                    "编号=" + queryWs.getWorkshopId() +
                    " | 名称=" + queryWs.getWorkshopName() +
                    " | 设备总数=" + queryWs.getTotalEquipment() +
                    " | 在用设备数=" + queryWs.getInUseEquipment());
        } else {
            System.out.println("未查询到编号为WS001_4531的车间");
        }

        // -------------------------- 测试4：修改车间（更新负责人和设备数） --------------------------
        System.out.println("\n=== 测试修改车间（更新负责人和设备数） ===");
        Workshop updateWs = new Workshop();
        updateWs.setWorkshopId("WS001_4531"); // 要修改的车间编号
        updateWs.setWorkshopName("机械加工车间"); // 名称不变（需重新设置，否则会被置空）
        updateWs.setWorkshopManager("刘主任"); // 负责人改为“刘主任”
        updateWs.setTotalEquipment(10); // 设备总数更新为10
        updateWs.setInUseEquipment(8); // 在用设备数更新为8

        boolean updateSuccess = workshopService.updateWorkshop(updateWs);
        System.out.println("修改车间结果：" + (updateSuccess ? "成功" : "失败"));

        // -------------------------- 测试5：删除车间（先确保无关联设备） --------------------------
        System.out.println("\n=== 测试删除车间 ===");
        boolean deleteSuccess = workshopService.deleteWorkshop("WS001_4531");
        System.out.println("删除车间结果：" + (deleteSuccess ? "成功" : "失败"));

        // -------------------------- 测试6：重复新增同一车间 --------------------------
        System.out.println("\n=== 测试重复新增同一车间 ===");
        Workshop duplicateWs = new Workshop();
        duplicateWs.setWorkshopId("WS001_4531"); // 重复的车间编号
        duplicateWs.setWorkshopName("机械加工车间（重复）");
        duplicateWs.setWorkshopManager("王主任");
        duplicateWs.setTotalEquipment(0);
        duplicateWs.setInUseEquipment(0);

        boolean duplicateAddSuccess = workshopService.addWorkshop(duplicateWs);
        System.out.println("重复新增车间结果：" + (duplicateAddSuccess ? "成功（异常）" : "失败（正常）"));
    }
}