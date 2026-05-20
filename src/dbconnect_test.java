import java.sql.*;

/**
 * @Author 梁法恩
 * @Date 2025-12-29 10:00
 * @Describe 工业设备台账管理系统 - 数据库连接测试（openGauss）
 */
public class dbconnect_test {
    // 按要求修改的数据库连接配置
    private static final String JDBC_DRIVER = "org.postgresql.Driver";
    // 确保数据库名、IP、端口正确
    private static final String DB_URL = "jdbc:postgresql://192.168.56.101:26000/equipment_4531?sslmode=disable";
    private static final String USER = "liangfaen";  // 与虚拟机内用户名一致
    private static final String PASS = "Bigdata@1234";       // 与虚拟机内密码一致

    public static void main(String[] args) {
        Connection conn = null;
        Statement stmt = null;

        try {
            // 加载驱动
            Class.forName(JDBC_DRIVER);

            // 打开链接
            System.out.println("连接数据库...");
            conn = DriverManager.getConnection(DB_URL, USER, PASS);
            System.out.println("实例化Statement对象...");
            stmt = conn.createStatement();
            String sql;
            // 查询设备表测试（表名符合命名规范：equipment_4531）
            sql = "select equipment_id, model, equipment_status from equipment_4531 limit 10";
            ResultSet rs = stmt.executeQuery(sql);

            // 展开结果集（显示设备核心信息）
            while (rs.next()) {
                // 通过字段查询（对应设备表字段）
                String equipmentId = rs.getString("equipment_id");
                String model = rs.getString("model");
                String status = rs.getString("equipment_status");

                // 格式化输出数据
                System.out.println("设备编号：" + equipmentId + " | 型号：" + model + " | 状态：" + status);
            }

            // 关闭资源（按顺序关闭rs、stmt、conn）
            rs.close();
            stmt.close();
            conn.close();

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        } finally {
            // 确保资源关闭（避免泄露）
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
            }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        System.out.println("数据库连接测试结束！");
    }
}