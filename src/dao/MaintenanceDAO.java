package dao;

import dbUtil.DBUtil;
import entity.Maintenance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

/**
 * 维修记录数据访问层（DAO）：直接操作maintenance_4531表
 */
public class MaintenanceDAO {
    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    /**
     * 新增维修记录（关联设备必须存在）
     */
    public boolean addMaintenance(Maintenance maintenance) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            // 校验：关联的设备是否存在（避免外键冲突）
            if (!isEquipmentExists(maintenance.getEquipmentId())) {
                System.out.println("新增失败：设备编号" + maintenance.getEquipmentId() + "不存在！");
                return false;
            }

            String sql = "INSERT INTO maintenance_4531 (maintenance_id, equipment_id, maintenance_time, fault_describe, maintenance_cost) " +
                    "VALUES (?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, maintenance.getMaintenanceId()); // 维修单号（主键）
            pstmt.setString(2, maintenance.getEquipmentId());   // 关联设备编号
            pstmt.setDate(3, new java.sql.Date(maintenance.getMaintenanceTime().getTime())); // 日期转换
            pstmt.setString(4, maintenance.getFaultDescribe()); // 故障描述
            pstmt.setBigDecimal(5, maintenance.getMaintenanceCost()); // 维修费用

            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("新增维修记录失败：" + e.getMessage());
            return false;
        } finally {
            DBUtil.close(null, pstmt, conn);
        }
    }

    /**
     * 修改维修记录（仅允许修改故障描述、费用，单号/设备号不可改）
     */
    public boolean updateMaintenance(Maintenance maintenance) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE maintenance_4531 SET maintenance_time = ?, fault_describe = ?, maintenance_cost = ? " +
                    "WHERE maintenance_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setDate(1, new java.sql.Date(maintenance.getMaintenanceTime().getTime()));
            pstmt.setString(2, maintenance.getFaultDescribe());
            pstmt.setBigDecimal(3, maintenance.getMaintenanceCost());
            pstmt.setString(4, maintenance.getMaintenanceId()); // 维修单号作为条件

            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("修改维修记录失败：" + e.getMessage());
            return false;
        } finally {
            DBUtil.close(null, pstmt, conn);
        }
    }

    /**
     * 删除维修记录
     */
    public boolean deleteMaintenance(String maintenanceId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM maintenance_4531 WHERE maintenance_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, maintenanceId);

            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("删除维修记录失败：" + e.getMessage());
            return false;
        } finally {
            DBUtil.close(null, pstmt, conn);
        }
    }

    /**
     * 按维修单号查询
     */
    public Maintenance queryMaintenanceById(String maintenanceId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM maintenance_4531 WHERE maintenance_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, maintenanceId);

            rs = pstmt.executeQuery();
            if (rs.next()) {
                Maintenance maintenance = new Maintenance();
                maintenance.setMaintenanceId(rs.getString("maintenance_id"));
                maintenance.setEquipmentId(rs.getString("equipment_id"));
                maintenance.setMaintenanceTime(new Date(rs.getDate("maintenance_time").getTime()));
                maintenance.setFaultDescribe(rs.getString("fault_describe"));
                maintenance.setMaintenanceCost(rs.getBigDecimal("maintenance_cost"));
                return maintenance;
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("按单号查询维修记录失败：" + e.getMessage());
            return null;
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }
    }

    /**
     * 按设备编号查询维修记录（核心需求：查看某设备所有维修记录）
     */
    public List<Maintenance> queryMaintenanceByEquipmentId(String equipmentId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Maintenance> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM maintenance_4531 WHERE equipment_id = ? ORDER BY maintenance_time DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, equipmentId);

            rs = pstmt.executeQuery();
            while (rs.next()) {
                Maintenance maintenance = new Maintenance();
                maintenance.setMaintenanceId(rs.getString("maintenance_id"));
                maintenance.setEquipmentId(rs.getString("equipment_id"));
                maintenance.setMaintenanceTime(new Date(rs.getDate("maintenance_time").getTime()));
                maintenance.setFaultDescribe(rs.getString("fault_describe"));
                maintenance.setMaintenanceCost(rs.getBigDecimal("maintenance_cost"));
                list.add(maintenance);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("按设备查询维修记录失败：" + e.getMessage());
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }
        return list;
    }

    /**
     * 查询所有维修记录
     */
    public List<Maintenance> queryAllMaintenances() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Maintenance> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM maintenance_4531 ORDER BY maintenance_time DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Maintenance maintenance = new Maintenance();
                maintenance.setMaintenanceId(rs.getString("maintenance_id"));
                maintenance.setEquipmentId(rs.getString("equipment_id"));
                maintenance.setMaintenanceTime(new Date(rs.getDate("maintenance_time").getTime()));
                maintenance.setFaultDescribe(rs.getString("fault_describe"));
                maintenance.setMaintenanceCost(rs.getBigDecimal("maintenance_cost"));
                list.add(maintenance);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("查询所有维修记录失败：" + e.getMessage());
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }
        return list;
    }

    /**
     * 辅助方法：校验设备是否存在（供新增维修记录时使用）
     */
    private boolean isEquipmentExists(String equipmentId) throws Exception {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM equipment_4531 WHERE equipment_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, equipmentId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }
    }

    public List<Maintenance> queryMaintenanceByMultiCondition(String startDate, String endDate, String faultType, String equipmentId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Maintenance> mtList = new ArrayList<>();

        try {
            conn = DBUtil.getConnection();
            // 仅读取所需列（列存储优化）
            StringBuilder sql = new StringBuilder("SELECT maintenance_id, equipment_id, maintenance_time, fault_describe, maintenance_cost FROM maintenance_4531 WHERE 1=1");
            List<Object> params = new ArrayList<>();

            // 时间范围条件
            if (startDate != null && !startDate.trim().isEmpty()) {
                sql.append(" AND maintenance_time >= ?");
                params.add(new java.sql.Date(sdf.parse(startDate).getTime()));
            }
            if (endDate != null && !endDate.trim().isEmpty()) {
                sql.append(" AND maintenance_time <= ?");
                params.add(new java.sql.Date(sdf.parse(endDate).getTime()));
            }

            // 故障类型（模糊匹配）
            if (faultType != null && !faultType.trim().isEmpty()) {
                sql.append(" AND fault_describe LIKE ?");
                params.add("%" + faultType + "%");
            }

            // 设备编号（精确匹配）
            if (equipmentId != null && !equipmentId.trim().isEmpty()) {
                sql.append(" AND equipment_id = ?");
                params.add(equipmentId);
            }

            // 执行查询
            pstmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            rs = pstmt.executeQuery();

            // 解析结果
            while (rs.next()) {
                Maintenance mt = new Maintenance();
                mt.setMaintenanceId(rs.getString("maintenance_id"));
                mt.setEquipmentId(rs.getString("equipment_id"));
                mt.setMaintenanceTime(rs.getDate("maintenance_time"));
                mt.setFaultDescribe(rs.getString("fault_describe"));
                mt.setMaintenanceCost(rs.getBigDecimal("maintenance_cost"));
                mtList.add(mt);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("多条件筛选失败：" + e.getMessage());
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }
        return mtList;
    }
}