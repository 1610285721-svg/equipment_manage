package dao;

import dbUtil.DBUtil;
import entity.Equipment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 设备数据访问层（DAO）：封装设备表equipment_4531的CRUD操作
 */
public class EquipmentDAO {


     // 新增设备
    public boolean addEquipment(Equipment equipment) {
        Connection conn = null;
        PreparedStatement pstmt = null; // 用PreparedStatement防SQL注入，比Statement更安全
        try {
            // 1. 获取数据库连接
            conn = DBUtil.getConnection();
            // 2. 编写SQL（字段名与数据库表严格对应，带学号后缀_4531）
            String sql = "INSERT INTO equipment_4531 (equipment_id, model, production_date, " +
                    "purchase_price, workshop_id, manager, equipment_status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
            // 3. 创建PreparedStatement对象，设置参数（?占位符）
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, equipment.getEquipmentId()); // 第1个?：设备编号
            pstmt.setString(2, equipment.getModel());       // 第2个?：型号
            pstmt.setDate(3, new java.sql.Date(equipment.getProductionDate().getTime())); // 日期转换（Java Date→SQL Date）
            pstmt.setBigDecimal(4, equipment.getPurchasePrice()); // 采购价格（NUMERIC对应Java BigDecimal）
            pstmt.setString(5, equipment.getWorkshopId());  // 第5个?：所属车间（外键关联车间表）
            pstmt.setString(6, equipment.getManager());     // 第6个?：负责人
            pstmt.setString(7, equipment.getEquipmentStatus()); // 第7个?：设备状态（in_use/repair/scrapped）

            // 4. 执行SQL（新增用executeUpdate，返回受影响行数）
            int rows = pstmt.executeUpdate();
            return rows > 0; // 受影响行数>0表示新增成功

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("新增设备失败：" + e.getMessage());
            return false;
        } finally {
            // 5. 释放资源
            DBUtil.close(null, pstmt, conn);
        }
    }

     //辅助方法：校验设备是否关联维修记录（删除设备时用）
    private boolean isEquipmentHasMaintenance(String equipmentId) throws Exception {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM maintenance_4531 WHERE equipment_id = ?";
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
    //删除设备（核心规则：无维修记录 + 非在用状态）
    public boolean deleteEquipment(String equipmentId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            // 校验1：设备是否存在
            Equipment equipment = queryEquipmentById(equipmentId);
            if (equipment == null) {
                System.out.println("删除失败：设备" + equipmentId + "不存在！");
                return false;
            }

            // 校验2：设备是否为在用状态（in_use 禁止删除）
            if ("in_use".equals(equipment.getEquipmentStatus())) {
                System.out.println("删除失败：设备" + equipmentId + "当前为在用状态，禁止删除！");
                return false;
            }

            // 校验3：是否关联维修记录
            if (isEquipmentHasMaintenance(equipmentId)) {
                System.out.println("删除失败：设备" + equipmentId + "存在维修记录，禁止删除！");
                return false;
            }

            // 执行删除
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM equipment_4531 WHERE equipment_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, equipmentId);

            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("删除设备失败：" + e.getMessage());
            return false;
        } finally {
            DBUtil.close(null, pstmt, conn);
        }
    }

    //辅助方法：判断设备是否已使用（是否关联维修记录）
    private boolean isEquipmentUsed(String equipmentId) throws Exception {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            // 查询维修记录表：是否存在该设备的维修记录
            String sql = "SELECT COUNT(*) AS count FROM maintenance_4531 WHERE equipment_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, equipmentId);
            rs = pstmt.executeQuery();

            // 读取查询结果（COUNT(*)返回设备关联的维修记录数）
            if (rs.next()) {
                int recordCount = rs.getInt("count");
                return recordCount > 0; // 记录数>0表示设备已使用
            }
            return false;
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }
    }

    //修改设备信息（满足“更新负责人、状态”需求）
    public boolean updateEquipment(Equipment equipment) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            // 编写修改SQL（仅允许修改负责人、设备状态、型号等，设备编号主键不可改）
            String sql = "UPDATE equipment_4531 SET model = ?, production_date = ?, " +
                    "purchase_price = ?, workshop_id = ?, manager = ?, equipment_status = ? " +
                    "WHERE equipment_id = ?"; // 设备编号作为条件，定位要修改的记录

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, equipment.getModel());       // 修改型号
            pstmt.setDate(2, new java.sql.Date(equipment.getProductionDate().getTime())); // 修改出厂日期
            pstmt.setBigDecimal(3, equipment.getPurchasePrice()); // 修改采购价格
            pstmt.setString(4, equipment.getWorkshopId());  // 修改所属车间
            pstmt.setString(5, equipment.getManager());     // 修改负责人（核心可改字段）
            pstmt.setString(6, equipment.getEquipmentStatus()); // 修改设备状态（核心可改字段）
            pstmt.setString(7, equipment.getEquipmentId()); // 条件：设备编号（不可改）

            int rows = pstmt.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("修改设备失败：" + e.getMessage());
            return false;
        } finally {
            DBUtil.close(null, pstmt, conn);
        }
    }

    //多条件查询设备（满足“按设备编号/型号/车间模糊查询”需求）
    public List<Equipment> queryEquipment(String condition) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Equipment> equipmentList = new ArrayList<>(); // 存储查询结果的列表

        try {
            conn = DBUtil.getConnection();
            // 模糊查询SQL：支持设备编号、型号、所属车间的模糊匹配（用%匹配任意字符）
            String sql = "SELECT equipment_id, model, production_date, purchase_price, " +
                    "workshop_id, manager, equipment_status " +
                    "FROM equipment_4531 " +
                    "WHERE equipment_id LIKE ? OR model LIKE ? OR workshop_id LIKE ?";

            pstmt = conn.prepareStatement(sql);
            String likeCondition = "%" + condition + "%"; // 拼接模糊查询条件（如“EQ”→“%EQ%”）
            pstmt.setString(1, likeCondition); // 匹配设备编号
            pstmt.setString(2, likeCondition); // 匹配型号
            pstmt.setString(3, likeCondition); // 匹配所属车间

            // 执行查询（查询用executeQuery，返回ResultSet结果集）
            rs = pstmt.executeQuery();

            // 解析结果集：将SQL行数据→Equipment实体对象
            while (rs.next()) {
                Equipment equipment = new Equipment();
                equipment.setEquipmentId(rs.getString("equipment_id"));
                equipment.setModel(rs.getString("model"));
                // 日期转换（SQL Date→Java Date）
                equipment.setProductionDate(new java.util.Date(rs.getDate("production_date").getTime()));
                equipment.setPurchasePrice(rs.getBigDecimal("purchase_price"));
                equipment.setWorkshopId(rs.getString("workshop_id"));
                equipment.setManager(rs.getString("manager"));
                equipment.setEquipmentStatus(rs.getString("equipment_status"));

                equipmentList.add(equipment); // 加入结果列表
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("查询设备失败：" + e.getMessage());
        } finally {
            DBUtil.close(rs, pstmt, conn); // 释放资源（含ResultSet）
        }
        return equipmentList; // 返回查询到的设备列表
    }

    //按状态筛选设备（满足“设备状态过滤”需求：在用/维修中/报废）
    public List<Equipment> filterEquipmentByStatus(String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Equipment> equipmentList = new ArrayList<>();

        try {
            conn = DBUtil.getConnection();
            // 按状态精确查询（利用数据库CHECK约束，确保状态合法）
            String sql = "SELECT * FROM equipment_4531 WHERE equipment_status = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);

            rs = pstmt.executeQuery();
            // 解析结果集（同queryEquipment方法）
            while (rs.next()) {
                Equipment equipment = new Equipment();
                equipment.setEquipmentId(rs.getString("equipment_id"));
                equipment.setModel(rs.getString("model"));
                equipment.setProductionDate(new java.util.Date(rs.getDate("production_date").getTime()));
                equipment.setPurchasePrice(rs.getBigDecimal("purchase_price"));
                equipment.setWorkshopId(rs.getString("workshop_id"));
                equipment.setManager(rs.getString("manager"));
                equipment.setEquipmentStatus(rs.getString("equipment_status"));

                equipmentList.add(equipment);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("按状态筛选设备失败：" + e.getMessage());
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }
        return equipmentList;
    }

    //按设备编号精确查询（核心方法：供修改/删除/详情查询使用）
    public Equipment queryEquipmentById(String equipmentId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            // 1. 获取数据库连接
            conn = DBUtil.getConnection();

            // 2. 编写SQL（精确查询单条记录）
            String sql = "SELECT * FROM equipment_4531 WHERE equipment_id = ?";

            // 3. 预编译SQL（防注入）
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, equipmentId); // 绑定设备编号参数

            // 4. 执行查询
            rs = pstmt.executeQuery();

            // 5. 解析结果集
            if (rs.next()) {
                Equipment equipment = new Equipment();
                equipment.setEquipmentId(rs.getString("equipment_id"));
                equipment.setModel(rs.getString("model"));
                // 日期转换：sql.Date → util.Date
                equipment.setProductionDate(new Date(rs.getDate("production_date").getTime()));
                equipment.setPurchasePrice(rs.getBigDecimal("purchase_price"));
                equipment.setWorkshopId(rs.getString("workshop_id"));
                equipment.setManager(rs.getString("manager"));
                equipment.setEquipmentStatus(rs.getString("equipment_status"));
                return equipment;
            }
            return null; // 未查询到返回null

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("按编号查询设备失败：" + e.getMessage());
            return null;
        } finally {
            // 6. 释放资源
            DBUtil.close(rs, pstmt, conn);
        }
    }

    //按车间编号查询该车间下的所有设备
    public List<Equipment> queryEquipmentByWorkshopId(String workshopId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Equipment> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM equipment_4531 WHERE workshop_id = ? ORDER BY equipment_id ASC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, workshopId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Equipment equipment = new Equipment();
                equipment.setEquipmentId(rs.getString("equipment_id"));
                equipment.setModel(rs.getString("model"));
                equipment.setProductionDate(new Date(rs.getDate("production_date").getTime()));
                equipment.setPurchasePrice(rs.getBigDecimal("purchase_price"));
                equipment.setWorkshopId(rs.getString("workshop_id"));
                equipment.setManager(rs.getString("manager"));
                equipment.setEquipmentStatus(rs.getString("equipment_status"));
                list.add(equipment);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("按车间查询设备失败：" + e.getMessage());
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }
        return list;
    }
}