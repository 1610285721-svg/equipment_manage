import entity.Equipment;
import entity.Maintenance;
import entity.Workshop;
import service.*;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class MainSystem {
    // 初始化各模块Service对象
    private static final WorkshopService workshopService = new WorkshopService();
    private static final EquipmentService equipmentService = new EquipmentService();
    private static final MaintenanceService maintenanceService = new MaintenanceService();
    private static final Scanner scanner = new Scanner(System.in);
    public static void main(String[] args) {
        System.out.println("==================================== 工业设备台账管理系统 ================================");
        while (true) {
            // 主菜单
            System.out.println("\n【主菜单】请选择操作：");
            System.out.println("1. 车间管理");
            System.out.println("2. 设备管理");
            System.out.println("3. 维修记录管理"); // 新增
            System.out.println("0. 退出系统");
            System.out.print("输入操作编号：");
            int choice = scanner.nextInt();
            scanner.nextLine(); // 吸收换行符

            switch (choice) {
                case 1:
                    workshopMenu(); // 车间管理子菜单
                    break;
                case 2:
                    equipmentMenu(); // 设备管理子菜单
                    break;
                case 3:
                    maintenanceMenu(); // 维修记录管理子菜单
                    break;
                case 0:
                    System.out.println("感谢使用，系统退出！");
                    scanner.close();
                    System.exit(0);
                default:
                    System.out.println("输入错误，请选择0-3的编号！");
            }
        }
    }


    // -------------------------- 设备管理子菜单 --------------------------
    private static void equipmentMenu() {
        while (true) {
            System.out.println("\n【设备管理】请选择操作：");
            System.out.println("1. 新增设备");
            System.out.println("2. 查询所有设备");
            System.out.println("3. 按状态筛选设备");
            System.out.println("4. 修改设备信息");
            System.out.println("5. 删除设备");
            System.out.println("6. 模糊查询设备（编号/型号/车间）"); // 新增选项
            System.out.println("7. 返回主菜单"); // 原有6→7
            System.out.print("输入操作编号：");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1: addEquipment(); break;
                case 2: queryAllEquipments(); break;
                case 3: queryEquipmentByStatus(); break;
                case 4: updateEquipment(); break;
                case 5: deleteEquipment(); break;
                case 6: fuzzyQueryEquipment(); break; // 新增方法调用
                case 7: return;
                default: System.out.println("输入错误，请选择1-7的编号！");
            }
        }
    }

    private static void workshopMenu() {
        // 初始化统计服务（仅在车间菜单内初始化）
        StatisticsService statsService = new StatisticsService();

        while (true) {
            System.out.println("\n【车间管理】请选择操作：");
            System.out.println("1. 新增车间");
            System.out.println("2. 查询所有车间");
            System.out.println("3. 按编号查询车间");
            System.out.println("4. 修改车间信息");
            System.out.println("5. 删除车间");
            System.out.println("6. 车间设备统计"); // 新增：车间统计选项
            System.out.println("7. 返回主菜单"); // 原有6→7
            System.out.print("输入操作编号：");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1: addWorkshop(); break;
                case 2: queryAllWorkshops(); break;
                case 3: queryWorkshopById(); break;
                case 4: updateWorkshop(); break;
                case 5: deleteWorkshop(); break;
                case 6: queryWorkshopEquipmentStats(statsService); // 新增：统计方法
                case 7: return; // 返回主菜单
                default: System.out.println("输入错误，请选择1-7的编号！");
            }
        }
    }
    // 统计子菜单
    private static void statisticsMenu() {
        StatisticsService statsService = new StatisticsService();
        System.out.println("\n【数据统计】请选择操作：");
        System.out.println("1. 车间设备统计");
        System.out.println("2. 返回主菜单");
        int choice = scanner.nextInt();
        scanner.nextLine();
        if (choice == 1) {
            System.out.print("输入车间编号（如WS001）：");
            String wsId = scanner.nextLine();
            String result = statsService.countWorkshopEquipment(wsId);
            System.out.println("车间统计结果：\n" + result);
        }
    }
    // -------------------------- 维修记录管理子菜单（新增趋势统计） --------------------------
    private static void maintenanceMenu() {
        StatisticsService statsService = new StatisticsService();
        MaintenanceService maintenanceService = new MaintenanceService();
        while (true) {
            System.out.println("\n【维修记录管理】请选择操作：");
            System.out.println("1. 新增维修记录");
            System.out.println("2. 查询所有维修记录");
            System.out.println("3. 按设备编号查维修记录");
            System.out.println("4. 修改维修记录");
            System.out.println("5. 删除维修记录");
            System.out.println("6. 维修趋势统计");
            System.out.println("7. 多条件筛选维修记录"); // 新增
            System.out.println("8. 返回主菜单");
            System.out.print("输入操作编号：");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1: addMaintenance(); break;
                case 2: queryAllMaintenances(); break;
                case 3: queryMaintenanceByEquipmentId(); break;
                case 4: updateMaintenance(); break;
                case 5: deleteMaintenance(); break;
                case 6: queryRepairTrend(statsService); break;
                case 7: queryMaintenanceByMultiCondition(maintenanceService); break; // 新增
                case 8: return;
                default: System.out.println("输入错误，请选择1-8！");
            }
        }
    }
    // -------------------------- 车间管理具体功能（补全所有占位符） --------------------------
    private static void addWorkshop() {
        System.out.println("\n【新增车间】请输入车间信息：");
        System.out.print("车间编号（如WS004）：");
        String wsId = scanner.nextLine();
        System.out.print("车间名称：");
        String wsName = scanner.nextLine();
        System.out.print("车间负责人：");
        String wsManager = scanner.nextLine();
        System.out.print("设备总数：");
        int totalEq = scanner.nextInt();
        System.out.print("在用设备数：");
        int inUseEq = scanner.nextInt();
        scanner.nextLine();

        // 构造车间对象
        Workshop workshop = new Workshop();
        workshop.setWorkshopId(wsId);
        workshop.setWorkshopName(wsName);
        workshop.setWorkshopManager(wsManager);
        workshop.setTotalEquipment(totalEq);
        workshop.setInUseEquipment(inUseEq);

        // 调用Service新增
        boolean success = workshopService.addWorkshop(workshop);
        System.out.println(success ? "新增车间成功！" : "新增车间失败！");
    }

    private static void queryAllWorkshops() {
        System.out.println("\n【所有车间列表】：");
        List<Workshop> wsList = workshopService.getAllWorkshops();
        if (wsList.isEmpty()) {
            System.out.println("暂无车间记录");
        } else {
            for (Workshop ws : wsList) {
                System.out.println("编号：" + ws.getWorkshopId() + "  名称：" + ws.getWorkshopName() + "  负责人：" + ws.getWorkshopManager() + "  设备总数：" + ws.getTotalEquipment());
            }
        }
    }

    // 按编号查询车间
    private static void queryWorkshopById() {
        System.out.println("\n【按编号查询车间】：");
        System.out.print("请输入要查询的车间编号（如WS001）：");
        String wsId = scanner.nextLine();

        Workshop workshop = workshopService.queryWorkshopById(wsId);
        if (workshop != null) {
            System.out.println("查询到车间信息：");
            System.out.println("编号：" + workshop.getWorkshopId());
            System.out.println("名称：" + workshop.getWorkshopName());
            System.out.println("负责人：" + workshop.getWorkshopManager());
            System.out.println("设备总数：" + workshop.getTotalEquipment());
            System.out.println("在用设备数：" + workshop.getInUseEquipment());
        } else {
            System.out.println("未查询到编号为" + wsId + "的车间");
        }
    }

    // 修改车间信息
    private static void updateWorkshop() {
        System.out.println("\n【修改车间信息】：");
        System.out.print("请输入要修改的车间编号（如WS001）：");
        String wsId = scanner.nextLine();

        // 先查询车间是否存在
        Workshop oldWs = workshopService.queryWorkshopById(wsId);
        if (oldWs == null) {
            System.out.println("车间编号" + wsId + "不存在，无法修改！");
            return;
        }

        // 输入新的车间信息（保留原有值，只修改需要改的）
        System.out.print("新的车间名称（原：" + oldWs.getWorkshopName() + "）：");
        String newName = scanner.nextLine();
        System.out.print("新的车间负责人（原：" + oldWs.getWorkshopManager() + "）：");
        String newManager = scanner.nextLine();
        System.out.print("新的设备总数（原：" + oldWs.getTotalEquipment() + "）：");
        int newTotal = scanner.nextInt();
        System.out.print("新的在用设备数（原：" + oldWs.getInUseEquipment() + "）：");
        int newInUse = scanner.nextInt();
        scanner.nextLine();

        // 构造修改后的车间对象
        Workshop newWs = new Workshop();
        newWs.setWorkshopId(wsId); // 编号不变
        newWs.setWorkshopName(newName.isEmpty() ? oldWs.getWorkshopName() : newName); // 为空则保留原值
        newWs.setWorkshopManager(newManager.isEmpty() ? oldWs.getWorkshopManager() : newManager);
        newWs.setTotalEquipment(newTotal);
        newWs.setInUseEquipment(newInUse);

        // 调用Service修改
        boolean success = workshopService.updateWorkshop(newWs);
        System.out.println(success ? "修改车间信息成功！" : "修改车间信息失败！");
    }

    // 设备管理具体功能
    private static void addEquipment() {
        System.out.println("\n【新增设备】请输入设备信息：");
        System.out.print("设备编号（如EQ005）：");
        String eqId = scanner.nextLine();
        System.out.print("设备型号（如CNC-2025）：");
        String model = scanner.nextLine();
        System.out.print("采购价格（元，如150000.00）：");
        BigDecimal price = new BigDecimal(scanner.nextLine());
        System.out.print("所属车间编号（如WS001）：");
        String wsId = scanner.nextLine();
        System.out.print("设备负责人（如张工）：");
        String manager = scanner.nextLine();
        System.out.print("设备状态（in_use/repair/scrapped）：");
        String status = scanner.nextLine();

        // 构造设备对象
        Equipment equipment = new Equipment();
        equipment.setEquipmentId(eqId);
        equipment.setModel(model);
        equipment.setProductionDate(new Date()); // 默认为当前日期
        equipment.setPurchasePrice(price);
        equipment.setWorkshopId(wsId);
        equipment.setManager(manager);
        equipment.setEquipmentStatus(status);

        // 调用Service新增
        boolean success = equipmentService.addEquipment(equipment);
        System.out.println(success ? "新增设备成功！" : "新增设备失败！");
    }

    private static void queryAllEquipments() {
        System.out.println("\n【所有设备列表】：");
        List<Equipment> eqList = equipmentService.queryEquipment(""); // 传空字符串查所有
        if (eqList.isEmpty()) {
            System.out.println("暂无设备记录");
        } else {
            for (Equipment eq : eqList) {
                System.out.println("编号：" + eq.getEquipmentId() + "  型号：" + eq.getModel() + "  车间：" + eq.getWorkshopId() +"  负责人：" + eq.getManager() +"  状态：" + eq.getEquipmentStatus());
            }
        }
    }

    // 按状态筛选设备
    private static void queryEquipmentByStatus() {
        System.out.println("\n【按状态筛选设备】：");
        System.out.print("请输入设备状态（in_use/repair/scrapped）：");
        String status = scanner.nextLine();

        List<Equipment> eqList = equipmentService.filterEquipmentByStatus(status);
        if (eqList.isEmpty()) {
            System.out.println("未查询到" + status + "状态的设备");
        } else {
            System.out.println("查询到" + status + "状态的设备共" + eqList.size() + "台：");
            for (Equipment eq : eqList) {
                System.out.println("编号：" + eq.getEquipmentId() + "  型号：" + eq.getModel() + "  负责人：" + eq.getManager());
            }
        }
    }

    // 修改设备信息
    private static void updateEquipment() {
        System.out.println("\n【修改设备信息】：");
        System.out.print("请输入要修改的设备编号（如EQ001）：");
        String eqId = scanner.nextLine();

        Equipment oldEq = equipmentService.queryEquipmentById(eqId); // 需在EquipmentService补充queryEquipmentById方法
        if (oldEq == null) {
            System.out.println("设备编号" + eqId + "不存在，无法修改！");
            return;
        }

        // 输入新信息
        System.out.print("新的设备型号（原：" + oldEq.getModel() + "）：");
        String newModel = scanner.nextLine();
        System.out.print("新的设备负责人（原：" + oldEq.getManager() + "）：");
        String newManager = scanner.nextLine();
        System.out.print("新的设备状态（in_use/repair/scrapped，原：" + oldEq.getEquipmentStatus() + "）：");
        String newStatus = scanner.nextLine();

        // 构造新设备对象
        Equipment newEq = new Equipment();
        newEq.setEquipmentId(eqId);
        newEq.setModel(newModel.isEmpty() ? oldEq.getModel() : newModel);
        newEq.setProductionDate(oldEq.getProductionDate()); // 出厂日期不变
        newEq.setPurchasePrice(oldEq.getPurchasePrice()); // 采购价格不变
        newEq.setWorkshopId(oldEq.getWorkshopId()); // 所属车间不变
        newEq.setManager(newManager.isEmpty() ? oldEq.getManager() : newManager);
        newEq.setEquipmentStatus(newStatus.isEmpty() ? oldEq.getEquipmentStatus() : newStatus);

        // 调用Service修改
        boolean success = equipmentService.updateEquipment(newEq);
        System.out.println(success ? "修改设备信息成功！" : "修改设备信息失败！");
    }

    // 维修记录管理具体功能
    private static void addMaintenance() {
        System.out.println("\n【新增维修记录】请输入记录信息：");
        System.out.print("维修单号（如MT004）：");
        String mtId = scanner.nextLine();
        System.out.print("关联设备编号（如EQ002）：");
        String eqId = scanner.nextLine();
        System.out.print("故障描述：");
        String fault = scanner.nextLine();
        System.out.print("维修费用（元，如2800.00）：");
        BigDecimal cost = new BigDecimal(scanner.nextLine());

        // 构造维修记录对象
        Maintenance maintenance = new Maintenance();
        maintenance.setMaintenanceId(mtId);
        maintenance.setEquipmentId(eqId);
        maintenance.setMaintenanceTime(new Date()); // 默认为当前时间
        maintenance.setFaultDescribe(fault);
        maintenance.setMaintenanceCost(cost);

        // 调用Service
        boolean success = maintenanceService.addMaintenance(maintenance);
        System.out.println(success ? "新增维修记录成功！" : "新增维修记录失败！");
    }

    private static void queryAllMaintenances() {
        System.out.println("\n【所有维修记录列表】：");
        List<Maintenance> mtList = maintenanceService.getAllMaintenances();
        if (mtList.isEmpty()) {
            System.out.println("暂无维修记录");
        } else {
            // SimpleDateFormat格式化时间
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            for (Maintenance mt : mtList) {
                // 添加 mt.getMaintenanceTime() 的输出，用格式化让显示更友好
                System.out.println(
                        "单号：" + mt.getMaintenanceId() + "  设备：" + mt.getEquipmentId() + "  时间：" + (mt.getMaintenanceTime() == null ? "无" : sdf.format(mt.getMaintenanceTime())) + "  费用：" + mt.getMaintenanceCost() + "元  故障：" + mt.getFaultDescribe()
                );
            }
        }
    }

    // 按设备编号查维修记录
    private static void queryMaintenanceByEquipmentId() {
        System.out.println("\n【按设备编号查询维修记录】：");
        System.out.print("请输入设备编号（如EQ002）：");
        String eqId = scanner.nextLine();

        List<Maintenance> mtList = maintenanceService.queryMaintenanceByEquipmentId(eqId);
        if (mtList.isEmpty()) {
            System.out.println("未查询到设备" + eqId + "的维修记录");
        } else {
            System.out.println("查询到设备" + eqId + "的维修记录共" + mtList.size() + "条：");
            for (Maintenance mt : mtList) {
                System.out.println("维修单号：" + mt.getMaintenanceId());
                System.out.println("维修时间：" + mt.getMaintenanceTime());
                System.out.println("故障描述：" + mt.getFaultDescribe());
                System.out.println("维修费用：" + mt.getMaintenanceCost() + "元");
                System.out.println("----------------------------------");
            }
        }
    }

    // 修改维修记录
    private static void updateMaintenance() {
        System.out.println("\n【修改维修记录】：");
        System.out.print("请输入要修改的维修单号（如MT001）：");
        String mtId = scanner.nextLine();

        Maintenance oldMt = maintenanceService.queryMaintenanceById(mtId);
        if (oldMt == null) {
            System.out.println("维修单号" + mtId + "不存在，无法修改！");
            return;
        }

        // 输入新信息
        System.out.print("新的故障描述（原：" + oldMt.getFaultDescribe() + "）：");
        String newFault = scanner.nextLine();
        System.out.print("新的维修费用（元，原：" + oldMt.getMaintenanceCost() + "）：");
        BigDecimal newCost = new BigDecimal(scanner.nextLine());

        // 构造新维修记录对象
        Maintenance newMt = new Maintenance();
        newMt.setMaintenanceId(mtId);
        newMt.setEquipmentId(oldMt.getEquipmentId()); // 设备号不可改
        newMt.setMaintenanceTime(new Date()); // 维修时间更新为当前
        newMt.setFaultDescribe(newFault.isEmpty() ? oldMt.getFaultDescribe() : newFault);
        newMt.setMaintenanceCost(newCost);

        // 调用Service修改
        boolean success = maintenanceService.updateMaintenance(newMt);
        System.out.println(success ? "修改维修记录成功！" : "修改维修记录失败！");
    }

    // -------------------------- 车间删除方法 --------------------------
    private static void deleteWorkshop() {
        System.out.println("\n【删除车间】：");
        System.out.print("请输入要删除的车间编号（如WS004）：");
        String wsId = scanner.nextLine();

        // 1. 校验车间是否存在
        Workshop workshop = workshopService.queryWorkshopById(wsId);
        if (workshop == null) {
            System.out.println("车间编号" + wsId + "不存在，无法删除！");
            return;
        }

        // 2. 二次确认（防止误删）
        System.out.print("确认删除车间【" + wsId + " - " + workshop.getWorkshopName() + "】吗？(Y/N)：");
        String confirm = scanner.nextLine();
        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("取消删除操作！");
            return;
        }

        // 3. 调用Service删除
        boolean success = workshopService.deleteWorkshop(wsId);
        System.out.println(success ? "删除车间成功！" : "删除车间失败（可能该车间下有关联设备）！");
    }

    // 设备删除方法
    private static void deleteEquipment() {
        System.out.println("\n【删除设备】：");
        System.out.print("请输入要删除的设备编号（如EQ005）：");
        String eqId = scanner.nextLine();

        // 1. 校验设备是否存在
        Equipment equipment = equipmentService.queryEquipmentById(eqId);
        if (equipment == null) {
            System.out.println("设备编号" + eqId + "不存在，无法删除！");
            return;
        }

        // 新增：提前提示设备状态
        System.out.println("当前设备状态：" + equipment.getEquipmentStatus());
        if ("in_use".equals(equipment.getEquipmentStatus())) {
            System.out.println("在用状态设备禁止删除，请先修改设备状态为维修/报废！");
            return;
        }

        // 2. 二次确认
        System.out.print("确认删除设备【" + eqId + " - " + equipment.getModel() + "】吗？(Y/N)：");
        String confirm = scanner.nextLine();
        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("取消删除操作！");
            return;
        }

        // 3. 调用Service删除
        boolean success = equipmentService.deleteEquipment(eqId);
        System.out.println(success ? "删除设备成功！" : "删除设备失败（原因：1.设备有维修记录 2.操作异常）！");
    }

    // 维修记录删除方法
    private static void deleteMaintenance() {
        System.out.println("\n【删除维修记录】：");
        System.out.print("请输入要删除的维修单号（如MT004）：");
        String mtId = scanner.nextLine();

        // 1. 校验记录是否存在
        Maintenance maintenance = maintenanceService.queryMaintenanceById(mtId);
        if (maintenance == null) {
            System.out.println("维修单号" + mtId + "不存在，无法删除！");
            return;
        }

        // 2. 二次确认
        System.out.print("确认删除维修记录【" + mtId + " - 设备：" + maintenance.getEquipmentId() + "】吗？(Y/N)：");
        String confirm = scanner.nextLine();
        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("取消删除操作！");
            return;
        }

        // 3. 调用Service删除
        boolean success = maintenanceService.deleteMaintenance(mtId);
        System.out.println(success ? "删除维修记录成功！" : "删除维修记录失败！");
    }
    private static void queryWorkshopEquipmentStats(StatisticsService statsService) {
        System.out.println("\n【车间设备统计】：");
        System.out.print("请输入要统计的车间编号（如WS001）：");
        String wsId = scanner.nextLine();

        // 1. 先校验车间是否存在
        Workshop workshop = workshopService.queryWorkshopById(wsId);
        if (workshop == null) {
            System.out.println("车间编号" + wsId + "不存在，无法统计！");
            return;
        }

        // 2. 调用统计服务获取结果
        String statsResult = statsService.countWorkshopEquipment(wsId);

        // 3. 格式化输出统计结果
        System.out.println("\n【" + workshop.getWorkshopName() + "（" + wsId + "）】统计结果：");
        System.out.println(statsResult);
    }

    // 维修趋势统计具体实现
    private static void queryRepairTrend(StatisticsService statsService) {
        System.out.println("\n【维修趋势统计】：");
        // 1. 选择统计类型
        System.out.print("请选择统计类型（1-设备 / 2-车间）：");
        int typeChoice = scanner.nextInt();
        scanner.nextLine();
        String type = typeChoice == 1 ? "eq" : (typeChoice == 2 ? "ws" : "");
        if (type.isEmpty()) {
            System.out.println("统计类型错误！仅支持1（设备）/2（车间）");
            return;
        }

        // 2. 输入统计对象编号
        String idPrompt = typeChoice == 1 ? "设备编号（如EQ002）" : "车间编号（如WS001）";
        System.out.print("请输入" + idPrompt + "：");
        String id = scanner.nextLine();
        // 校验编号是否存在
        if ("eq".equals(type) && equipmentService.queryEquipmentById(id) == null) {
            System.out.println("备编号" + id + "不存在！");
            return;
        }
        if ("ws".equals(type) && workshopService.queryWorkshopById(id) == null) {
            System.out.println("车间编号" + id + "不存在！");
            return;
        }

        // 3. 输入时间范围
        System.out.print("请输入开始月份（yyyy-MM，如2024-01）：");
        String startMonth = scanner.nextLine();
        System.out.print("请输入结束月份（yyyy-MM，如2024-12）：");
        String endMonth = scanner.nextLine();

        // 4. 调用统计服务并输出结果
        String result = statsService.countRepairTrend(type, id, startMonth, endMonth);
        System.out.println(result);
    }

    private static void queryMaintenanceByMultiCondition(MaintenanceService maintenanceService) {
        System.out.println("\n【多条件筛选维修记录】（无需筛选的条件直接回车）：");
        System.out.print("开始日期（yyyy-MM-dd）：");
        String startDate = scanner.nextLine();
        System.out.print("结束日期（yyyy-MM-dd）：");
        String endDate = scanner.nextLine();
        System.out.print("故障类型（如主轴异响）：");
        String faultType = scanner.nextLine();
        System.out.print("设备编号（如EQ002_4531）：");
        String equipmentId = scanner.nextLine();

        // 执行筛选
        List<Maintenance> mtList = maintenanceService.queryMaintenanceByMultiCondition(startDate, endDate, faultType, equipmentId);

        // 输出结果
        if (mtList.isEmpty()) {
            System.out.println("无符合条件的维修记录！");
            return;
        }

        System.out.println("\n共查询到" + mtList.size() + " 条记录：");
        System.out.println(" 维修单号      设备编号      维修时间        故障类型        维修费用(元) ");
        for (Maintenance mt : mtList) {
            System.out.printf(" %-10s  %-10s  %-12s  %-12s  %-10.2f \n",
                    mt.getMaintenanceId(),
                    mt.getEquipmentId(),
                    mt.getMaintenanceTime(),
                    mt.getFaultDescribe(),
                    mt.getMaintenanceCost());
        }
    }
    private static void fuzzyQueryEquipment() {
        System.out.println("\n【模糊查询设备】支持按设备编号/型号/所属车间模糊匹配：");
        System.out.print("请输入查询关键词（无需精确匹配，如输入'EQ00'查所有EQ00开头设备）：");
        String keyword = scanner.nextLine();

        // 调用Service层模糊查询方法
        List<Equipment> eqList = equipmentService.fuzzyQueryEquipment(keyword);

        // 输出查询结果
        if (eqList.isEmpty()) {
            System.out.println("未查询到包含关键词「" + keyword + "」的设备记录！");
        } else {
            System.out.println("查询到 " + eqList.size() + " 条匹配记录：");
            // 格式化输出表头
            System.out.println(" 设备编号    设备型号    所属车间    负责人      设备状态   ");
            // 输出每条设备信息
            for (Equipment eq : eqList) {
                System.out.printf(" %-10s  %-10s  %-10s  %-10s  %-10s \n",
                        eq.getEquipmentId(),
                        eq.getModel(),
                        eq.getWorkshopId(),
                        eq.getManager(),
                        eq.getEquipmentStatus());
            }
        }
    }
}