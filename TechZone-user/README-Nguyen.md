# TechZone — Giao diện Bùi Mỹ Nguyên

Đã tích hợp GUI trực tiếp vào Enterprise Application `TechZone-user` do nhóm cung cấp. Giữ nguyên tên project, EAR/WAR/EJB, toàn bộ file build Ant và cấu hình NetBeans gốc. Không thêm project Freeform.

## Chạy bằng Apache NetBeans (đúng project Enterprise)

1. Giải nén ZIP vào một thư mục mới.
2. Chọn **File > Open Project**, mở thư mục `TechZone-user` có file `build.xml` và thư mục `nbproject`. Mở luôn các module liên quan nếu được hỏi, và chọn **Trust Project Build Script** nếu NetBeans hiển thị tùy chọn đó.
3. Kiểm tra **Services > Servers**: dùng GlassFish 7 (Jakarta EE 10) theo cấu hình project gốc. Nếu NetBeans hiện Resolve Missing Server, chọn GlassFish 7 đã cài tại máy. Project gốc đặt Java source/target là 11; dùng JDK tương thích với phiên bản NetBeans và GlassFish cài tại máy.
4. Nhấp phải project Enterprise `TechZone-user` > **Clean and Build**, sau đó **Run** (F6 nếu project là main project). NetBeans tự triển khai EAR và mở browser. Hoặc chạy module WAR nếu server đã cấu hình.
5. Nếu browser chưa tự mở, vào trang triển khai theo context path hiển thị trong Output của NetBeans (thường là `http://localhost:8080/TechZone-user-war/` trên cấu hình mặc định).
6. Để xem trước GUI khi chưa cài server, chạy `run-demo.bat` trên Windows (JDK 11+ trong PATH), mở http://127.0.0.1:8088/. Cách này chỉ xem UI demo, không thay thế việc chạy Enterprise trên GlassFish.

## Những file đã thêm/sửa

```
TechZone-user/
├── nbproject/                         # Cấu hình nguyên bản
├── TechZone-user-ejb/                 # Giữ nguyên module EJB
├── TechZone-user-war/
│   ├── nbproject/                     # Cấu hình nguyên bản
│   └── web/
│       ├── index.html                 # Thay trang TODO bằng GUI
│       ├── index.jsp                  # Trang JSP include giao diện HTML
│       ├── assets/
│       │   ├── style.css
│       │   └── app.js
│       └── WEB-INF/
│           ├── glassfish-web.xml      # Giữ nguyên
│           └── web.xml                # Jakarta Servlet 6.0, trang mặc định
├── tools/                             # Kiểm thử, xem trước GUI (không phải module)
├── run-demo.bat
└── README-Nguyen.md
```

## Phạm vi của Nguyên (theo Form 02A)

| UC | Giao diện |
| --- | --- |
| UC01 | Đăng nhập, đăng ký, đăng xuất, hồ sơ, đổi mật khẩu, địa chỉ, ví nội bộ, bổ sung số dư |
| UC02 | Danh sách, tìm kiếm, lọc, sắp xếp, chi tiết sản phẩm và đánh giá |
| UC03 | Giỏ hàng, voucher, địa chỉ, COD/Ví TechZone, thông báo giao dịch |
| UC04 | Đơn hàng cá nhân, hủy, xác nhận nhận hàng theo trạng thái mẫu, đánh giá, phiếu bán hàng |
| UC05 (Customer) | Xem, lưu và sử dụng voucher |
| UC06 | Khách gửi phản hồi và xem reply, Sales Staff tiếp nhận/phản hồi |
| UC07 | Sales Staff kiểm duyệt, ẩn/hiện/xóa và reply đánh giá |
| UC11 (phần Nguyên) | Sales Staff xác minh, duyệt, hủy đơn Pending |
| UC13 (phần Nguyên) | Biểu đồ chi tiêu cá nhân, đơn hàng, điểm/voucher; KPI duyệt/hủy và phản hồi |
| UC14 (Customer) | Tra cứu, gửi và theo dõi yêu cầu bảo hành/đổi trả |

Không triển khai quản trị sản phẩm, nhập/xuất kho, giao hàng, tạo đơn tại quầy hoặc thực hiện/đánh giá bảo hành của thành viên khác.

## Chạy thử

- Trang đầu là chế độ Customer và có dữ liệu mẫu của Bùi Mỹ Nguyên.
- Chọn sản phẩm, vào giỏ hàng, dùng `TECHZONE500` hoặc `WELCOME100`, thanh toán COD hoặc Ví TechZone.
- Chuyển chế độ Sales Staff ở đầu trang để xác minh/duyệt/hủy đơn chờ duyệt, xử lý phản hồi và kiểm duyệt đánh giá.
- Dữ liệu chạy thử lưu localStorage; muốn reset, xóa khóa `techzone-nguyen-ui-v2` rồi refresh. Bản mới dùng khóa v2 để tên thiết bị mới không làm sai đơn hàng cũ; dữ liệu v1 không bị xóa nhưng không hiển thị ở bản này.

Đây là GUI demo (HTML/CSS/JS + JSP), chưa kết nối Database/EJB/API, không xác thực thực, không xử lý tiền/thẻ thật. Backend dùng chung của nhóm phải cung cấp nghiệp vụ, xác thực và API sau này. Giá và thông tin sản phẩm demo không phải dữ liệu giao dịch thật.

## Kiểm thử

`node tools/smoke-test.js` kiểm tra 13 trang và các luồng demo (cần Node.js). Kiểm tra XML, đường dẫn tài nguyên và bảo toàn các file gốc. Chưa chạy trực tiếp được NetBeans hoặc GlassFish trong môi trường tạo ZIP; cần chạy thử trên máy của Nguyên.

## Cập nhật ảnh và giao diện cửa hàng

- Thư mục ảnh: `TechZone-user-war/web/assets/images/`. Tích hợp đúng 12 JPEG gốc (600 × 600) do Nguyên cung cấp.
- Danh mục gồm 12 điện thoại có ảnh do Nguyên cung cấp và 16 phụ kiện có hình minh họa sản phẩm tách từ ảnh contact sheet được tạo bằng AI.
- Ảnh hiển thị trong banner trang chủ, danh sách, chi tiết và giỏ hàng. Giá, tồn kho và thông số được khai báo trong `assets/app.js` để chạy thử; không phải báo giá hay số liệu kho thực tế.
- Để thay ảnh phụ kiện riêng, đặt JPEG/PNG vào thư mục images, bỏ thuộc tính `tile` và thêm `image: "assets/images/ten-anh.jpg"` vào sản phẩm tương ứng. Dữ liệu hiện tại dùng `tile` 0–15 trỏ đến `Accessories_Catalog.png` qua CSS.
- Nội dung hiển thị đã bỏ các nhãn đồ án và demo. Ví TechZone là ví nội bộ mô phỏng, không liên kết ngân hàng hay thu tiền thật. Đăng nhập/chuyển vai trò chỉ là chức năng giao diện; chưa triển khai xác thực máy chủ.

## Cơ sở dữ liệu
Xem `DATABASE-PLAN.md` để thống nhất schema MySQL chung, các bảng, API và hướng tích hợp JDBC/JPA/Servlet/EJB với nhóm. Phiên bản hiện tại chỉ thay đổi GUI, giữ khóa localStorage v2 và không sửa backend.

## Chọn phiên bản sản phẩm
- Khi chọn phiên bản trong chi tiết, ảnh và dung lượng (GB/TB) tự cập nhật, không làm mất số lượng đã nhập.
- Hình ảnh trong giỏ hàng và chi tiết đơn hàng dựa vào phiên bản đã chọn. Ảnh gốc vẫn giữ trong thư mục images; ảnh các biến thể bổ sung là hình minh họa được tạo bằng AI, lưu cục bộ trong ba file atlas.
- Danh sách ánh xạ nằm ở `variantPhotos` trong `assets/app.js`; giá và tồn kho vẫn dùng dữ liệu chung theo sản phẩm vì chưa có dữ liệu riêng cho từng phiên bản. Khi tích hợp database, nên đưa ảnh, giá, tồn kho và mã SKU vào dữ liệu phiên bản.

## Nâng cấp giao diện – Mantine UI, banner và bản đồ (21/12/2026)

- Dùng `@mantine/core@8.3.2` **Button thật**, render HTML tĩnh từ component React tại bước build (SSR), kèm CSS chính thức và bộ icon Tabler. Các nút native giữ nguyên onclick, type=submit, ID và trạng thái disabled; không cần React/Node.js khi chạy project NetBeans hoặc GlassFish.
- File đã build sẵn: `TechZone-user-war/web/assets/vendor/mantine.css`, `mantine-theme.css`, `mantine-templates.js`. Không tải thư viện từ CDN.
- Nếu muốn đổi màu/kích thước/theme Mantine, sửa `tools/mantine-ui/build.mjs`, vào thư mục `tools/mantine-ui`, chạy `npm ci` rồi `node build.mjs` (chỉ lúc tạo lại tài nguyên; không phải bước chạy ứng dụng).
- Banner gồm iPhone, Samsung và phụ kiện, tự chuyển sau 5,5 giây, có chấm chọn, nút trước/sau và tạm dừng/phát. Hỗ trợ vuốt trên mobile, phím mũi tên, tạm dừng khi rê/focus, tự giảm chuyển động nếu hệ điều hành yêu cầu.
- Tab điều hướng có icon, chỉ báo tab đang mở, cuộn ngang và nút cuộn trên màn hình hẹp; hiệu ứng chuyển trang, hover sản phẩm và nút về đầu trang.
- Footer hiển thị Trung tâm Công nghệ Phần mềm, Khu III – Trường Đại học Cần Thơ, số 01 Lý Tự Trọng, phường Ninh Kiều, TP. Cần Thơ. Nguồn đối chiếu: https://cusc.ctu.edu.vn/cms/trang/lien-he. Bản đồ dùng Google Maps iframe tải chậm, kèm liên kết mở bản đồ/chỉ đường. Chỉ bản đồ cần Internet; nếu không tải được, địa chỉ vẫn hiện.
- Kiểm thử `node tools/smoke-test.js` và test thực tế Chromium với `tools/browser-smoke-test.cjs` (cần Playwright/Chromium; chỉ bản đồ ngoài được giả lập lúc kiểm thử vì mạng môi trường không truy cập được Google Maps). Kiểm tra tự chuyển/vuốt banner, Button và form, tab, giỏ hàng, ảnh phiên bản và giao diện mobile. Chưa triển khai lên GlassFish tại máy người dùng.
- Không sửa dữ liệu sản phẩm, cơ sở dữ liệu, API, module EJB hay cấu hình NetBeans của nhóm. Dữ liệu hiện tại vẫn lưu localStorage với khóa v2.
