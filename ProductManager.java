package bvn;

import java.math.BigDecimal;
import java.sql.*;

public class ProductManager {
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/student_db?createDatabaseIfNotExist=true";
    private static final String USER = "root";
    private static final String PASS = "123456";
    private static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Không tìm thấy MySQL JDBC Driver.", e);
        }
        return DriverManager.getConnection(JDBC_URL, USER, PASS);
    }
    public static void placeOrder(int customerId, BigDecimal totalAmount, int productId, int quantity) {
        String insertOrderSQL = "INSERT INTO orders (customer_id, total_amount) VALUES (?, ?)";
        String insertOrderItemSQL = "INSERT INTO order_items (order_id, product_id, quantity) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement orderStmt = conn.prepareStatement(insertOrderSQL, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement orderItemStmt = conn.prepareStatement(insertOrderItemSQL)) {
            conn.setAutoCommit(false);
            orderStmt.setInt(1, customerId);
            orderStmt.setBigDecimal(2, totalAmount);
            int affectedRows = orderStmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Tạo đơn hàng thất bại, không có hàng nào bị ảnh hưởng.");
            }
            try (ResultSet generatedKeys = orderStmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long orderId = generatedKeys.getLong(1);
                    orderItemStmt.setLong(1, orderId);
                    orderItemStmt.setInt(2, productId);
                    orderItemStmt.setInt(3, quantity);
                    orderItemStmt.executeUpdate();
                } else {
                    throw new SQLException("Tạo đơn hàng thất bại, không có ID đơn hàng được tạo.");
                }
            }
            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    private void callPlaceOrderSP(Connection conn, int customerId, BigDecimal totalAmount, int productId, int quantity) throws SQLException {
        String callSP = "{CALL PlaceOrder(?, ?, ?, ?)}";
        try (CallableStatement callableStmt = conn.prepareCall(callSP)) {
            callableStmt.setInt(1, customerId);
            callableStmt.setBigDecimal(2, totalAmount);
            callableStmt.setInt(3, productId);
            callableStmt.setInt(4, quantity);
            callableStmt.execute();
        }
    }
    private void callSaveStockProductSP(Connection conn, int productId, int newStock) throws SQLException {
        String callSP = "{CALL SaveStockProduct(?, ?)}";
        try (CallableStatement callableStmt = conn.prepareCall(callSP)) {
            callableStmt.setInt(1, productId);
            callableStmt.setInt(2, newStock);
            callableStmt.execute();
        }
    }
    private int checkStock(Connection conn, int productId) throws SQLException {
        String query = "SELECT stock FROM products WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, productId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stock");
                } else {
                    throw new SQLException("Sản phẩm với ID " + productId + " không tồn tại.");
                }
            }
        }
    }
}









