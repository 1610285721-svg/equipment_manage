package service;

import entity.Equipment;
import entity.Maintenance;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 工业特色统计服务类
 */
public class StatisticsService {
    private final EquipmentService equipmentService = new EquipmentService();
    private final MaintenanceService maintenanceService = new MaintenanceService();
    private final SimpleDateFormat monthFormat = new SimpleDateFormat("yyyy-MM");
    /**
     * 车间设备统计：返回格式 → 车间编号|设备总数|在用数|维修次数
     */
    public String countWorkshopEquipment(String workshopId) {
        // 1. 统计该车间设备总数
        List<Equipment> allEq = equipmentService.queryEquipmentByWorkshopId(workshopId); // 需补充该方法
        int total = allEq.size();

        // 2. 统计在用设备数
        long inUseCount = allEq.stream().filter(eq -> "in_use".equals(eq.getEquipmentStatus())).count();

        // 3. 统计该车间所有设备的维修次数
        int repairCount = 0;
        for (Equipment eq : allEq) {
            List<Maintenance> mtList = maintenanceService.queryMaintenanceByEquipmentId(eq.getEquipmentId());
            repairCount += mtList.size();
        }

        return "车间编号：" + workshopId + "\n设备总数：" + total + "\n在用设备数：" + inUseCount + "\n维修次数：" + repairCount;
    }

    /**
     * 维修趋势统计
     * @param type 统计类型：eq（设备）/ws（车间）
     * @param id 设备编号/车间编号
     * @param startMonth 开始月份（yyyy-MM，如2024-01）
     * @param endMonth 结束月份（yyyy-MM，如2024-12）
     * @return 格式化的月度维修次数统计结果
     */
    public String countRepairTrend(String type, String id, String startMonth, String endMonth) {
        // 1. 获取目标维修记录列表
        List<Maintenance> mtList = new ArrayList<>();
        if ("eq".equals(type)) {
            // 按设备统计：直接查该设备的所有维修记录
            mtList = maintenanceService.queryMaintenanceByEquipmentId(id);
        } else if ("ws".equals(type)) {
            // 按车间统计：先查车间下所有设备，再汇总维修记录
            List<Equipment> eqList = equipmentService.queryEquipmentByWorkshopId(id);
            for (Equipment eq : eqList) {
                mtList.addAll(maintenanceService.queryMaintenanceByEquipmentId(eq.getEquipmentId()));
            }
        } else {
            return "统计类型错误！仅支持 eq（设备）/ ws（车间）";
        }

        // 2. 过滤时间范围内的记录 + 按月份分组统计
        Map<String, Integer> monthRepairCount = new TreeMap<>(); // TreeMap保证月份有序
        try {
            Date start = monthFormat.parse(startMonth + "-01");
            Date end = monthFormat.parse(endMonth + "-01");
            Calendar endCal = Calendar.getInstance();
            endCal.setTime(end);
            endCal.add(Calendar.MONTH, 1); // 结束月份包含整月（如2024-10 → 2024-11-01前）

            for (Maintenance mt : mtList) {
                Date mtTime = mt.getMaintenanceTime();
                // 过滤时间范围
                if (mtTime.after(start) && mtTime.before(endCal.getTime())) {
                    String mtMonth = monthFormat.format(mtTime);
                    // 统计月度次数
                    monthRepairCount.put(mtMonth, monthRepairCount.getOrDefault(mtMonth, 0) + 1);
                }
            }
        } catch (Exception e) {
            return "时间格式错误！请输入 yyyy-MM 格式（如2024-01）";
        }

        // 3. 格式化输出结果
        if (monthRepairCount.isEmpty()) {
            return ("eq".equals(type) ? "设备" : "车间") + "【" + id + "】在 " + startMonth + " 至 " + endMonth + " 期间无维修记录";
        }

        StringBuilder result = new StringBuilder();
        result.append("").append("eq".equals(type) ? "设备" : "车间").append("【").append(id).append("】维修趋势（").append(startMonth).append(" - ").append(endMonth).append("）：\n");
        result.append("  月份     维修次数 \n");
        for (Map.Entry<String, Integer> entry : monthRepairCount.entrySet()) {
            result.append(String.format(" %-8s %-8d\n", entry.getKey(), entry.getValue()));
        }
        result.append("总计维修次数：").append(monthRepairCount.values().stream().mapToInt(Integer::intValue).sum());

        return result.toString();
    }
}