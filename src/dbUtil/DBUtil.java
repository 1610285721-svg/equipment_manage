package dbUtil;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DBUtil {
    // 数据库连接配置
    private static final String JDBC_DRIVER = "org.postgresql.Driver";
    private static final String DB_URL = "jdbc:postgresql://192.168.56.101:26000/equipment_4531?sslmode=disable";
    private static final String USER = "liangfaen";
    private static final String PASS = "Bigdata@1234";

    public static Connection getConnection() throws Exception {
        // 加载驱动
        Class.forName(JDBC_DRIVER);
        // 建立连接并返回
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }
    public static void close(ResultSet rs, Statement stmt, Connection conn) {
        // 关闭结果集
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        // 关闭语句执行对象
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        // 关闭连接
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}