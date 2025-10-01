package bvn;

import java.math.BigDecimal;

import static java.lang.Class.forName;

public class main {
    public static void main(String[] args) {
        ProductManager productManager = new ProductManager();
        // --- 1. KIỂM TRA GIAO DỊCH THÀNH CÔNG ---
        // Đặt 2 chiếc Laptop XYZ (ID=1). Tồn kho ban đầu là 10.
        ProductManager.placeOrder(101, new BigDecimal("2400.00"), 1, 2);
        // Kết quả mong muốn: COMMIT, Tồn kho Laptop mới: 8

        // --- 2. KIỂM TRA GIAO DỊCH THẤT BẠI (ROLLBACK) - Không đủ tồn kho ---
        // Đặt 15 chiếc Laptop XYZ (ID=1). Hiện tại còn 8.
        ProductManager.placeOrder(102, new BigDecimal("18000.00"), 1, 15);
        // Kết quả mong muốn: ROLLBACK, Tồn kho Laptop vẫn là 8, không có đơn hàng mới.

        // --- 3. KIỂM TRA GIAO DỊCH THẤT BẠI - Sản phẩm không tồn tại ---
        ProductManager.placeOrder(103, new BigDecimal("100.00"), 99, 1);
        // Kết quả mong muốn: ROLLBACK, báo lỗi không tìm thấy sản phẩm.
    }
}