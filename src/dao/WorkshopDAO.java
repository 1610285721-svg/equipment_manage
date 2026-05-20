package dao;

import dbUtil.DBUtil;
import entity.Workshop;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 车间数据访问层（DAO）：直接操作数据库表 workshop_4531
 * 封装新增、修改、删除、查询等SQL逻辑，依赖DBUtil获取连接和释放资源
 * @Author 梁法恩
 * @Date 2025-12-29
 */
public class WorkshopDAO {

    /**
     * 新增车间（满足手动录入车间需求）
     * @param workshop 车间实体对象
     * @return boolean：true=新增成功，false=失败
     */
    public boolean addWorkshop(Workshop workshop) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            // 1. 获取数据库连接
            conn = DBUtil.getConnection();
            // 2. 编写SQL（字段与表结构严格对应，带学号后缀_4531）
            String sql = "INSERT INTO workshop_4531 (workshop_id, workshop_name, workshop_manager, total_equipment, in_use_equipment) " +
                    "VALUES (?, ?, ?, ?, ?)";
            // 3. 创建PreparedStatement（防SQL注入，预编译提升效率）
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, workshop.getWorkshopId());       // 车间编号（主键）
            pstmt.setString(2, workshop.getWorkshopName());     // 车间名称
            pstmt.setString(3, workshop.getWorkshopManager());  // 车间负责人
            pstmt.setInt(4, workshop.getTotalEquipment());      // 设备总数
            pstmt.setInt(5, workshop.getInUseEquipment());      // 在用设备数

            // 4. 执行SQL（新增/修改/删除用executeUpdate，返回受影响行数）
            int rows = pstmt.executeUpdate();
            return rows > 0; // 受影响行数>0表示操作成功

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("新增车间失败：" + e.getMessage());
            return false;
        } finally {
            // 5. 释放资源（DBUtil工具类统一封装，避免资源泄露）
            DBUtil.close(null, pstmt, conn);
        }
    }

    /**
     * 修改车间信息（更新负责人、设备数等）
     * @param workshop 含更新信息的车间实体（workshop_id不可改，作为查询条件）
     * @return boolean：true=修改成功，false=失败
     */
    public boolean updateWorkshop(Workshop workshop) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            // SQL：仅修改允许更新的字段，主键workshop_id作为条件
            String sql = "UPDATE workshop_4531 SET workshop_name = ?, workshop_manager = ?, " +
                    "total_equipment = ?, in_use_equipment = ? WHERE workshop_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, workshop.getWorkshopName());
            pstmt.setString(2, workshop.getWorkshopManager());
            pstmt.setInt(3, workshop.getTotalEquipment());
            pstmt.setInt(4, workshop.getInUseEquipment());
            pstmt.setString(5, workshop.getWorkshopId()); // 条件：车间编号

            int rows = pstmt.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("修改车间失败：" + e.getMessage());
            return false;
        } finally {
            DBUtil.close(null, pstmt, conn);
        }
    }

    /**
     * 删除车间（仅允许删除未关联设备的车间）
     * @param workshopId 车间编号（主键）
     * @return boolean：true=删除成功，false=失败
     */
    public boolean deleteWorkshop(String workshopId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            // 先校验：车间是否关联设备（关联则禁止删除，避免外键冲突）
            if (isWorkshopAssociatedWithEquipment(workshopId)) {
                System.out.println("删除失败：车间" + workshopId + "已关联设备，禁止删除！");
                return false;
            }

            conn = DBUtil.getConnection();
            String sql = "DELETE FROM workshop_4531 WHERE workshop_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, workshopId);

            int rows = pstmt.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("删除车间失败：" + e.getMessage());
            return false;
        } finally {
            DBUtil.close(null, pstmt, conn);
        }
    }

    /**
     * 按编号查询车间（精确查询，用于校验车间是否存在）
     * @param workshopId 车间编号
     * @return Workshop：查询到的车间实体，未查询到返回null
     */
    public Workshop queryWorkshopById(String workshopId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM workshop_4531 WHERE workshop_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, workshopId);

            // 执行查询（查询用executeQuery，返回ResultSet结果集）
            rs = pstmt.executeQuery();
            // 解析结果集：将SQL行数据封装为Workshop对象
            if (rs.next()) {
                Workshop workshop = new Workshop();
                workshop.setWorkshopId(rs.getString("workshop_id"));
                workshop.setWorkshopName(rs.getString("workshop_name"));
                workshop.setWorkshopManager(rs.getString("workshop_manager"));
                workshop.setTotalEquipment(rs.getInt("total_equipment"));
                workshop.setInUseEquipment(rs.getInt("in_use_equipment"));
                return workshop;
            }
            return null; // 未查询到返回null

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("按编号查询车间失败：" + e.getMessage());
            return null;
        } finally {
            DBUtil.close(rs, pstmt, conn); // 关闭结果集、Statement、连接
        }
    }

    /**
     * 查询所有车间（批量展示场景）
     * @return List<Workshop>：所有车间的实体列表，无数据返回空列表（非null）
     */
    public List<Workshop> queryAllWorkshops() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Workshop> workshopList = new ArrayList<>(); // 初始化空列表，避免空指针

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM workshop_4531 ORDER BY workshop_id ASC"; // 按编号升序排列
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            // 循环解析结果集，封装为Workshop对象并加入列表
            while (rs.next()) {
                Workshop workshop = new Workshop();
                workshop.setWorkshopId(rs.getString("workshop_id"));
                workshop.setWorkshopName(rs.getString("workshop_name"));
                workshop.setWorkshopManager(rs.getString("workshop_manager"));
                workshop.setTotalEquipment(rs.getInt("total_equipment"));
                workshop.setInUseEquipment(rs.getInt("in_use_equipment"));
                workshopList.add(workshop);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("查询所有车间失败：" + e.getMessage());
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }
        return workshopList;
    }

    /**
     * 辅助方法：判断车间是否关联设备（私有，仅DAO层内部调用）
     * @param workshopId 车间编号
     * @return boolean：true=已关联设备，false=未关联
     * @throws Exception 数据库操作异常
     */
    private boolean isWorkshopAssociatedWithEquipment(String workshopId) throws Exception {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            // 查询设备表：是否存在关联该车间的设备（外键workshop_id关联）
            String sql = "SELECT COUNT(*) AS count FROM equipment_4531 WHERE workshop_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, workshopId);
            rs = pstmt.executeQuery();

            // COUNT(*)返回关联设备数，>0表示已关联
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
            return false;
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }
    }
    private boolean isWorkshopHasEquipment(String workshopId) throws Exception {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM equipment_4531 WHERE workshop_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, workshopId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }
    }

}