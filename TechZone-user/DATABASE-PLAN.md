# Kế hoạch kết nối MySQL — TechZone

Đây là đề xuất để nhóm thống nhất trước khi làm backend, chưa phải database đã triển khai. Project hiện tại chỉ xử lý GUI với dữ liệu trong localStorage. Form 02A chọn MySQL; project NetBeans của nhóm đang có sẵn module WAR và EJB (Jakarta EE 10 / GlassFish).

## Kiến trúc

* `TechZone-user-war`: JSP/HTML/CSS/JavaScript, Servlet hoặc Jakarta REST endpoint.
* `TechZone-user-ejb`: JPA Entities, business services, transaction boundaries.
* MySQL dùng chung: duy nhất một database `techzone` cho cả nhóm.
* GlassFish: cấu hình JDBC connection pool và JDBC resource (ví dụ `jdbc/TechZoneDS`), khai báo persistence unit dùng JTA. Không đưa mật khẩu MySQL vào JavaScript hay commit mật khẩu vào repository.

## Bảng dữ liệu dự kiến

| Bảng | Nội dung chính | Quan hệ |
| --- | --- | --- |
| users | id, name, email, phone, password_hash, role, status | Tài khoản và quyền |
| addresses | id, user_id, recipient, phone, city, ward, street, is_default | users 1:N addresses |
| categories, brands | id, name | Dữ liệu danh mục dùng chung |
| products | id, category_id, brand_id, name, description, status | categories/brands 1:N products |
| product_variants | id, product_id, sku, color, storage, price, stock_quantity | products 1:N variants |
| product_images | id, product_id, image_url, sort_order | products 1:N images |
| carts, cart_items | user_id, variant_id, quantity | users → carts → cart_items |
| orders, order_items | customer_id, shipping_address_snapshot, status, totals; variant_id, quantity, unit_price | users → orders → order_items |
| vouchers | code, discount_type, amount, min_order, limits, dates | voucher dùng chung |
| order_vouchers | order_id, voucher_id, applied_amount | lưu giá trị giảm đã dùng |
| reviews | order_item_id, user_id, rating, comment, visibility | chỉ đơn hoàn thành đủ điều kiện |
| review_replies | review_id, staff_id, content | trả lời, kiểm duyệt |
| warranty_requests | user_id, order_item_id, imei_or_serial, reason, status | yêu cầu sau bán |
| feedbacks | user_id, subject, message, status, handled_by, reply | hỗ trợ khách |
| wallets, wallet_transactions | user_id, balance; transaction amount/type/reference | Ví nội bộ, không tiền thật |
| payment_transactions | order_id, method, amount, status, transaction_reference | đơn hàng 1:N giao dịch |
| notifications | user_id, order_id, transaction_id, message, read_at | thông báo |
| audit_logs | actor_id, action, target_id, created_at | lịch sử thao tác |

Tên/cột cuối cùng cần chốt theo thiết kế database của nhóm. Các bảng kho, IMEI, supplier, nhập/xuất không thuộc phần Nguyên và không được tạo riêng ở đây. Số liệu giá và tồn kho sản phẩm cần lấy từ backend dùng chung, không phải giá hardcode hiện tại. Lưu snapshot địa chỉ và giá tại lúc đặt hàng để lịch sử không thay đổi khi chỉnh profile/sản phẩm.

## Ánh xạ API cho GUI

| Chức năng Nguyên | API đề xuất |
| --- | --- |
| Danh mục, lọc, xem chi tiết | GET /api/products, GET /api/products/{id} |
| Hồ sơ và địa chỉ | GET/PATCH /api/me, GET/POST/PATCH/DELETE /api/me/addresses |
| Giỏ hàng | GET/POST/PATCH/DELETE /api/me/cart/items |
| Voucher | GET /api/vouchers, POST /api/checkout/validate-voucher |
| Đặt hàng | POST /api/orders |
| Đơn của khách | GET /api/me/orders, GET /api/me/orders/{id} |
| Hủy, xác nhận nhận hàng | POST /api/me/orders/{id}/cancel, POST /api/me/orders/{id}/confirm-receipt |
| Đánh giá, bảo hành | POST /api/reviews, POST /api/warranty-requests |
| Phản hồi | GET/POST /api/me/feedbacks |
| Duyệt đơn | GET /api/staff/orders, POST /api/staff/orders/{id}/approve |
| Kiểm duyệt review và xử lý feedback | /api/staff/reviews, /api/staff/feedbacks |
| Thống kê | GET /api/me/statistics, GET /api/staff/statistics |
| Ví nội bộ, thông báo | /api/me/wallet, /api/me/notifications |

## Lưu ảnh sản phẩm

Không cần đưa ảnh JPEG/PNG vào cột BLOB. Có thể lưu file ở `TechZone-user-war/web/assets/images` trong đồ án và lưu đường dẫn trong database, ví dụ `assets/images/Apple_iPhone_16_Pro_Max.jpg`. Bộ ảnh phụ kiện đang dùng một duy nhất contact sheet với 16 ô; để sử dụng trong DB có thể lưu thêm trường tùy chọn `image_tile` (0–15) hoặc thay bằng từng file ảnh riêng. Khi có backend upload thật, lưu ảnh trong thư mục upload hoặc object storage và chỉ lưu key/URL trong database.

## Thứ tự triển khai

1. Chốt schema với các thành viên (cùng mã sản phẩm, variant, đơn hàng, user, trạng thái).
2. Tạo database và user MySQL có quyền tối thiểu, cấu hình JDBC connection pool của GlassFish; không lưu mật khẩu trong source.
3. Viết JPA Entity + service EJB + API Servlet/Jakarta REST cho phần được giao.
4. Thay localStorage và dữ liệu mẫu trong `assets/app.js` bằng các hàm fetch API.
5. Kiểm tra đăng nhập, phân quyền/ownership phía server; hash mật khẩu, không lưu plaintext; dùng transaction khi duyệt đơn/cập nhật tồn kho/thanh toán nội bộ. Kiểm tra khả năng chống trùng checkout, không tin tổng giá nhận từ client.
6. Kiểm thử tích hợp với phần nhập kho, xuất kho, giao hàng, thu COD và bảo hành của các thành viên khác.

Chưa tạo database hoặc kết nối API trong phiên bản này để tránh tự ý thay đổi database và phạm vi của nhóm.
