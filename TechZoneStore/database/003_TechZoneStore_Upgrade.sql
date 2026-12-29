-- TECHZONE STORE - one corrected upgrade for the provided 30-table schema.
-- Execute in SSMS. Do NOT rerun the old 001 or 002 scripts.
USE [TechZoneStore];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
SET ANSI_NULLS ON;
SET ANSI_PADDING ON;
SET ANSI_WARNINGS ON;
SET ARITHABORT ON;
SET CONCAT_NULL_YIELDS_NULL ON;
SET QUOTED_IDENTIFIER ON;
SET NUMERIC_ROUNDABORT OFF;
IF DB_NAME() <> N'TechZoneStore' OR OBJECT_ID(N'dbo.Payment_Methods',N'U') IS NULL
 OR OBJECT_ID(N'dbo.Accounts',N'U') IS NULL OR OBJECT_ID(N'dbo.Discounts',N'U') IS NULL
 THROW 50001,'Select the existing TechZoneStore database from the provided schema.',1;
BEGIN TRY
BEGIN TRANSACTION;
IF OBJECT_ID(N'dbo.TZ_MockCards', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.TZ_MockCards (
        card_id NVARCHAR(36) NOT NULL PRIMARY KEY,
        account_id VARCHAR(10) NOT NULL REFERENCES dbo.Accounts(account_id),
        card_last4 CHAR(4) NOT NULL,
        bank_name NVARCHAR(50) NOT NULL,
        holder_name NVARCHAR(100) NOT NULL,
        expiry_month CHAR(7) NOT NULL,
        balance BIGINT NOT NULL CONSTRAINT CK_TZ_MockCards_Balance CHECK (balance >= 0),
        is_default BIT NOT NULL,
        is_active BIT NOT NULL,
        created_at DATETIME2 NOT NULL,
        CONSTRAINT UQ_TZ_MockCards_OwnerNumber UNIQUE (account_id, card_last4)
    );
    CREATE UNIQUE INDEX UX_TZ_MockCards_Default
        ON dbo.TZ_MockCards(account_id) WHERE is_default = 1 AND is_active = 1;
END;
IF OBJECT_ID(N'dbo.TZ_MockTransactions', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.TZ_MockTransactions (
        transaction_id NVARCHAR(36) NOT NULL PRIMARY KEY,
        account_id VARCHAR(10) NOT NULL,
        card_id NVARCHAR(36) NOT NULL REFERENCES dbo.TZ_MockCards(card_id),
        order_id VARCHAR(20) NULL,
        request_id NVARCHAR(64) NULL,
        transaction_type VARCHAR(12) NOT NULL CONSTRAINT CK_TZ_MockTransactions_Type
            CHECK (transaction_type IN ('TOPUP','PAYMENT','REFUND')),
        amount BIGINT NOT NULL,
        balance_before BIGINT NOT NULL,
        balance_after BIGINT NOT NULL,
        created_at DATETIME2 NOT NULL,
        CONSTRAINT CK_TZ_MockTransactions_Arithmetic CHECK (balance_after = balance_before + amount),
        CONSTRAINT CK_TZ_MockTransactions_Direction CHECK (
            (transaction_type = 'PAYMENT' AND amount <= 0) OR
            (transaction_type IN ('TOPUP','REFUND') AND amount >= 0))
    );
    CREATE UNIQUE INDEX UX_TZ_MockTransactions_Request
        ON dbo.TZ_MockTransactions(account_id, request_id) WHERE request_id IS NOT NULL;
    CREATE UNIQUE INDEX UX_TZ_MockTransactions_OrderType
        ON dbo.TZ_MockTransactions(order_id, transaction_type) WHERE order_id IS NOT NULL;
    CREATE INDEX IX_TZ_MockTransactions_Account
        ON dbo.TZ_MockTransactions(account_id, created_at DESC);
END;

-- Use the EXISTING methods from the provided database, enabling them for this assignment.
IF NOT EXISTS(SELECT 1 FROM dbo.Payment_Methods WHERE payment_method_id='PM_CARD')
 INSERT dbo.Payment_Methods(payment_method_id,method_name,description,is_active)
 VALUES('PM_CARD',N'Thẻ ngân hàng giả lập',N'Chỉ dùng số dư mô phỏng TechZone.',1);
ELSE UPDATE dbo.Payment_Methods SET is_active=1 WHERE payment_method_id='PM_CARD' AND is_active=0;
IF NOT EXISTS(SELECT 1 FROM dbo.Payment_Methods WHERE payment_method_id='PM_COD')
 INSERT dbo.Payment_Methods(payment_method_id,method_name,description,is_active)
 VALUES('PM_COD',N'Thanh toán khi nhận hàng (COD)',N'Trả tiền khi nhận sản phẩm.',1);
ELSE UPDATE dbo.Payment_Methods SET is_active=1 WHERE payment_method_id='PM_COD' AND is_active=0;

-- Discounts remains the source of vouchers; this table only records account-voucher links.
IF OBJECT_ID(N'dbo.TZ_SavedVouchers',N'U') IS NULL
BEGIN
    CREATE TABLE dbo.TZ_SavedVouchers (
        saved_id NVARCHAR(36) NOT NULL PRIMARY KEY,
        account_id VARCHAR(10) NOT NULL REFERENCES dbo.Accounts(account_id) ON DELETE CASCADE,
        discount_id VARCHAR(10) NOT NULL REFERENCES dbo.Discounts(discount_id) ON DELETE CASCADE,
        CONSTRAINT UQ_TZ_SavedVouchers UNIQUE(account_id, discount_id)
    );
END;


COMMIT TRANSACTION;
SELECT DB_NAME() AS DatabaseName, 'PAYMENT_AND_VOUCHER_STORAGE_READY' AS Result;
END TRY
BEGIN CATCH
 IF @@TRANCOUNT>0 ROLLBACK TRANSACTION;
 THROW;
END CATCH;
GO

-- Separate transaction: a catalog error must not undo card/voucher storage.
SET NOCOUNT ON;
SET XACT_ABORT ON;
IF DB_NAME() <> N'TechZoneStore' OR OBJECT_ID(N'dbo.Products',N'U') IS NULL
 OR OBJECT_ID(N'dbo.Inventory',N'U') IS NULL OR OBJECT_ID(N'dbo.Discounts',N'U') IS NULL
 THROW 50002,'Select the existing TechZoneStore database.',1;
BEGIN TRY
BEGIN TRANSACTION;
-- Seed records are illustrative, with distinct IDs and no changes to existing supplier data.
IF NOT EXISTS(SELECT 1 FROM dbo.Suppliers WHERE supplier_id='TZSUP01')
    INSERT dbo.Suppliers(supplier_id,supplier_name,supplier_address,supplier_phone,supplier_email,active)
    VALUES ('TZSUP01',N'Kho sản phẩm mô phỏng TechZone',N'Dữ liệu mô phỏng',N'0000000000',N'catalog@example.invalid',1);

DECLARE @categories TABLE(category_id VARCHAR(10), category_name NVARCHAR(100));
INSERT @categories VALUES
('TZCAT01',N'Điện thoại'),
('TZCAT02',N'Ốp lưng'),
('TZCAT03',N'Kính cường lực'),
('TZCAT04',N'Sạc & cáp'),
('TZCAT05',N'Pin dự phòng'),
('TZCAT06',N'Tai nghe'),
('TZCAT07',N'Giá đỡ'),
('TZCAT08',N'Đồng hồ'),
('TZCAT09',N'Hub USB'),
('TZCAT10',N'Sạc không dây'),
('TZCAT11',N'Tai nghe có dây'),
('TZCAT12',N'Phụ kiện ô tô'),
('TZCAT13',N'Cáp chuyển đổi'),
('TZCAT14',N'Tai nghe Bluetooth');
INSERT dbo.Categories(category_id,category_name,active)
SELECT c.category_id,c.category_name,1 FROM @categories c
WHERE NOT EXISTS(SELECT 1 FROM dbo.Categories existing WHERE existing.category_name=c.category_name OR existing.category_id=c.category_id);

DECLARE @seed TABLE(product_id VARCHAR(15) PRIMARY KEY, product_name NVARCHAR(150), brand_name NVARCHAR(50),
    category_name NVARCHAR(100), description NVARCHAR(255), image_url NVARCHAR(255), price DECIMAL(18,2), quantity INT, serialized BIT);
INSERT @seed VALUES
('TZC0001',N'iPhone 16 Pro Max 256GB',N'Apple',N'Điện thoại',N'256 GB · A18 Pro',N'assets/images/Apple_iPhone_16_Pro_Max.jpg',27990000,8,1),
('TZC0002',N'iPhone 16 Pro Max 512GB',N'Apple',N'Điện thoại',N'512 GB · A18 Pro',N'assets/images/Apple_iPhone_16_Pro_Max.jpg',32990000,8,1),
('TZC0003',N'iPhone 15 Pro 128GB',N'Apple',N'Điện thoại',N'128 GB · A17 Pro',N'assets/images/Apple_iPhone_15_Pro.jpg',21990000,8,1),
('TZC0004',N'iPhone 15 Pro 256GB',N'Apple',N'Điện thoại',N'256 GB · A17 Pro',N'assets/images/Apple_iPhone_15_Pro.jpg',23490000,8,1),
('TZC0005',N'iPhone 15 128GB',N'Apple',N'Điện thoại',N'128 GB · A16 Bionic',N'assets/images/Apple_iPhone_15.jpg',15990000,8,1),
('TZC0006',N'iPhone 14 Pro 128GB',N'Apple',N'Điện thoại',N'128 GB · A16 Bionic',N'assets/images/Apple_iPhone_14_Pro.jpg',16990000,8,1),
('TZC0007',N'Galaxy S24 Ultra 256GB',N'Samsung',N'Điện thoại',N'256 GB · S Pen',N'assets/images/Samsung_Galaxy_S24_Ultra.jpg',22990000,8,1),
('TZC0008',N'Galaxy S24 Ultra 512GB',N'Samsung',N'Điện thoại',N'512 GB · S Pen',N'assets/images/Samsung_Galaxy_S24_Ultra.jpg',25990000,8,1),
('TZC0009',N'Galaxy S23 Ultra 256GB',N'Samsung',N'Điện thoại',N'256 GB · S Pen',N'assets/images/Samsung_Galaxy_S23_Ultra.jpg',16490000,8,1),
('TZC0010',N'Galaxy Z Fold6 256GB',N'Samsung',N'Điện thoại',N'256 GB · Màn hình gập',N'assets/images/Samsung_Galaxy_Z_Fold6.jpg',32490000,8,1),
('TZC0011',N'Galaxy Z Flip6 256GB',N'Samsung',N'Điện thoại',N'256 GB · Màn hình gập',N'assets/images/Samsung_Galaxy_Z_Flip6.jpg',17990000,8,1),
('TZC0012',N'Xiaomi 14 Ultra 512GB',N'Xiaomi',N'Điện thoại',N'512 GB · Camera Leica',N'assets/images/Xiaomi_14_Ultra.jpg',23990000,8,1),
('TZC0013',N'Xiaomi 14 256GB',N'Xiaomi',N'Điện thoại',N'256 GB · Camera Leica',N'assets/images/Xiaomi_14.jpg',15490000,8,1),
('TZC0014',N'Xiaomi 13 Pro 256GB',N'Xiaomi',N'Điện thoại',N'256 GB · Camera Leica',N'assets/images/Xiaomi_13_Pro.jpg',13990000,8,1),
('TZC0015',N'Redmi Note 13 Pro 256GB',N'Xiaomi',N'Điện thoại',N'256 GB · Màn hình AMOLED',N'assets/images/Xiaomi_Redmi_Note_13_Pro.jpg',7490000,8,1),
('TZC0016',N'Ốp lưng trong suốt iPhone 16 Pro Max',N'TechZone',N'Ốp lưng',N'Ốp TPU trong suốt · Chống va chạm',N'assets/images/Accessories_Catalog.png#tile=6',149000,40,0),
('TZC0017',N'Ốp lưng silicone iPhone 16 Pro Max',N'TechZone',N'Ốp lưng',N'Silicone mềm · Bảo vệ cạnh máy',N'assets/images/Accessories_Catalog.png#tile=7',219000,40,0),
('TZC0018',N'Kính cường lực iPhone 16 Pro Max',N'TechZone',N'Kính cường lực',N'Kính bảo vệ màn hình · Hạn chế trầy xước',N'assets/images/Accessories_Catalog.png#tile=8',99000,40,0),
('TZC0019',N'Ốp lưng trong suốt iPhone 15',N'TechZone',N'Ốp lưng',N'Ốp TPU trong suốt · Chống va chạm',N'assets/images/Accessories_Catalog.png#tile=6',149000,40,0),
('TZC0020',N'Ốp lưng silicone iPhone 15',N'TechZone',N'Ốp lưng',N'Silicone mềm · Bảo vệ cạnh máy',N'assets/images/Accessories_Catalog.png#tile=7',219000,40,0),
('TZC0021',N'Kính cường lực iPhone 15',N'TechZone',N'Kính cường lực',N'Kính bảo vệ màn hình · Hạn chế trầy xước',N'assets/images/Accessories_Catalog.png#tile=8',99000,40,0),
('TZC0022',N'Ốp lưng trong suốt iPhone 15 Pro',N'TechZone',N'Ốp lưng',N'Ốp TPU trong suốt · Chống va chạm',N'assets/images/Accessories_Catalog.png#tile=6',149000,40,0),
('TZC0023',N'Ốp lưng silicone iPhone 15 Pro',N'TechZone',N'Ốp lưng',N'Silicone mềm · Bảo vệ cạnh máy',N'assets/images/Accessories_Catalog.png#tile=7',219000,40,0),
('TZC0024',N'Kính cường lực iPhone 15 Pro',N'TechZone',N'Kính cường lực',N'Kính bảo vệ màn hình · Hạn chế trầy xước',N'assets/images/Accessories_Catalog.png#tile=8',99000,40,0),
('TZC0025',N'Ốp lưng trong suốt iPhone 14 Pro',N'TechZone',N'Ốp lưng',N'Ốp TPU trong suốt · Chống va chạm',N'assets/images/Accessories_Catalog.png#tile=6',149000,40,0),
('TZC0026',N'Ốp lưng silicone iPhone 14 Pro',N'TechZone',N'Ốp lưng',N'Silicone mềm · Bảo vệ cạnh máy',N'assets/images/Accessories_Catalog.png#tile=7',219000,40,0),
('TZC0027',N'Kính cường lực iPhone 14 Pro',N'TechZone',N'Kính cường lực',N'Kính bảo vệ màn hình · Hạn chế trầy xước',N'assets/images/Accessories_Catalog.png#tile=8',99000,40,0),
('TZC0028',N'Ốp lưng trong suốt Galaxy S24 Ultra',N'TechZone',N'Ốp lưng',N'Ốp TPU trong suốt · Chống va chạm',N'assets/images/Accessories_Catalog.png#tile=6',149000,40,0),
('TZC0029',N'Ốp lưng silicone Galaxy S24 Ultra',N'TechZone',N'Ốp lưng',N'Silicone mềm · Bảo vệ cạnh máy',N'assets/images/Accessories_Catalog.png#tile=7',219000,40,0),
('TZC0030',N'Kính cường lực Galaxy S24 Ultra',N'TechZone',N'Kính cường lực',N'Kính bảo vệ màn hình · Hạn chế trầy xước',N'assets/images/Accessories_Catalog.png#tile=8',99000,40,0),
('TZC0031',N'Ốp lưng trong suốt Galaxy S23 Ultra',N'TechZone',N'Ốp lưng',N'Ốp TPU trong suốt · Chống va chạm',N'assets/images/Accessories_Catalog.png#tile=6',149000,40,0),
('TZC0032',N'Ốp lưng silicone Galaxy S23 Ultra',N'TechZone',N'Ốp lưng',N'Silicone mềm · Bảo vệ cạnh máy',N'assets/images/Accessories_Catalog.png#tile=7',219000,40,0),
('TZC0033',N'Kính cường lực Galaxy S23 Ultra',N'TechZone',N'Kính cường lực',N'Kính bảo vệ màn hình · Hạn chế trầy xước',N'assets/images/Accessories_Catalog.png#tile=8',99000,40,0),
('TZC0034',N'Ốp lưng trong suốt Xiaomi 14',N'TechZone',N'Ốp lưng',N'Ốp TPU trong suốt · Chống va chạm',N'assets/images/Accessories_Catalog.png#tile=6',149000,40,0),
('TZC0035',N'Ốp lưng silicone Xiaomi 14',N'TechZone',N'Ốp lưng',N'Silicone mềm · Bảo vệ cạnh máy',N'assets/images/Accessories_Catalog.png#tile=7',219000,40,0),
('TZC0036',N'Kính cường lực Xiaomi 14',N'TechZone',N'Kính cường lực',N'Kính bảo vệ màn hình · Hạn chế trầy xước',N'assets/images/Accessories_Catalog.png#tile=8',99000,40,0),
('TZC0037',N'Ốp lưng trong suốt Redmi Note 13 Pro',N'TechZone',N'Ốp lưng',N'Ốp TPU trong suốt · Chống va chạm',N'assets/images/Accessories_Catalog.png#tile=6',149000,40,0),
('TZC0038',N'Ốp lưng silicone Redmi Note 13 Pro',N'TechZone',N'Ốp lưng',N'Silicone mềm · Bảo vệ cạnh máy',N'assets/images/Accessories_Catalog.png#tile=7',219000,40,0),
('TZC0039',N'Kính cường lực Redmi Note 13 Pro',N'TechZone',N'Kính cường lực',N'Kính bảo vệ màn hình · Hạn chế trầy xước',N'assets/images/Accessories_Catalog.png#tile=8',99000,40,0),
('TZC0040',N'Củ sạc USB-C 20W',N'TechZone',N'Sạc & cáp',N'Sạc nhanh 20W · 1 cổng USB-C',N'assets/images/Accessories_Catalog.png#tile=1',249000,45,0),
('TZC0041',N'Củ sạc GaN USB-C 30W',N'TechZone',N'Sạc & cáp',N'Thiết kế nhỏ gọn · 30W',N'assets/images/Accessories_Catalog.png#tile=1',399000,36,0),
('TZC0042',N'Cáp USB-C to USB-C 60W 1m',N'TechZone',N'Sạc & cáp',N'Cáp sạc 1 m · USB-C hai đầu',N'assets/images/Accessories_Catalog.png#tile=3',149000,65,0),
('TZC0043',N'Cáp USB-C to USB-C 100W 2m',N'TechZone',N'Sạc & cáp',N'Cáp sạc 2 m · USB-C hai đầu',N'assets/images/Accessories_Catalog.png#tile=3',249000,45,0),
('TZC0044',N'Đế sạc từ tính không dây 15W',N'TechZone',N'Sạc & cáp',N'Sạc không dây · 15W',N'assets/images/Accessories_Catalog.png#tile=5',399000,25,0),
('TZC0045',N'Đế sạc không dây 3 trong 1',N'TechZone',N'Sạc & cáp',N'Sạc điện thoại, tai nghe và đồng hồ tương thích',N'assets/images/Accessories_Catalog.png#tile=15',799000,18,0),
('TZC0046',N'Pin dự phòng USB-C 10.000 mAh',N'TechZone',N'Pin dự phòng',N'10.000 mAh · 20W',N'assets/images/Accessories_Catalog.png#tile=4',449000,25,0),
('TZC0047',N'Pin dự phòng USB-C 20.000 mAh',N'TechZone',N'Pin dự phòng',N'20.000 mAh · 22,5W',N'assets/images/Accessories_Catalog.png#tile=4',649000,20,0),
('TZC0048',N'Tai nghe Bluetooth TWS trắng',N'TechZone',N'Tai nghe',N'Tai nghe không dây · Bluetooth',N'assets/images/Accessories_Catalog.png#tile=0',599000,32,0),
('TZC0049',N'Tai nghe Bluetooth TWS đen',N'TechZone',N'Tai nghe',N'Tai nghe không dây · Bluetooth',N'assets/images/Accessories_Catalog.png#tile=2',599000,30,0),
('TZC0050',N'Tai nghe chụp tai Bluetooth',N'TechZone',N'Tai nghe',N'Chụp tai · Đệm mềm',N'assets/images/Accessories_Catalog.png#tile=11',899000,21,0),
('TZC0051',N'Tai nghe có dây USB-C',N'TechZone',N'Tai nghe',N'USB-C · Micro đàm thoại',N'assets/images/Accessories_Catalog.png#tile=14',199000,40,0),
('TZC0052',N'Giá đỡ điện thoại gập gọn',N'TechZone',N'Giá đỡ',N'Gập gọn · Điều chỉnh góc',N'assets/images/Accessories_Catalog.png#tile=9',169000,35,0),
('TZC0053',N'Giá đỡ điện thoại ô tô',N'TechZone',N'Giá đỡ',N'Kẹp khe điều hòa · Xoay linh hoạt',N'assets/images/Accessories_Catalog.png#tile=10',249000,28,0),
('TZC0054',N'Đồng hồ thông minh dây silicone',N'TechZone',N'Đồng hồ',N'Màn hình cảm ứng · Bluetooth',N'assets/images/Accessories_Catalog.png#tile=12',1290000,18,0),
('TZC0055',N'Hub USB-C 5 cổng',N'TechZone',N'Hub USB',N'USB-C · HDMI · USB-A',N'assets/images/Accessories_Catalog.png#tile=13',549000,20,0),
('TZC0056',N'OPPO Reno12 F 256GB',N'OPPO',N'Điện thoại',N'Phiên bản bộ nhớ ghi trong tên · Dữ liệu danh mục mô phỏng',N'',7990000,8,1),
('TZC0057',N'OPPO A78 128GB',N'OPPO',N'Điện thoại',N'Phiên bản bộ nhớ ghi trong tên · Dữ liệu danh mục mô phỏng',N'',4990000,8,1),
('TZC0058',N'OPPO A60 128GB',N'OPPO',N'Điện thoại',N'Phiên bản bộ nhớ ghi trong tên · Dữ liệu danh mục mô phỏng',N'',4390000,8,1),
('TZC0059',N'vivo V40 Lite 256GB',N'vivo',N'Điện thoại',N'Phiên bản bộ nhớ ghi trong tên · Dữ liệu danh mục mô phỏng',N'',6990000,8,1),
('TZC0060',N'vivo Y28 128GB',N'vivo',N'Điện thoại',N'Phiên bản bộ nhớ ghi trong tên · Dữ liệu danh mục mô phỏng',N'',4490000,8,1),
('TZC0061',N'vivo Y18 128GB',N'vivo',N'Điện thoại',N'Phiên bản bộ nhớ ghi trong tên · Dữ liệu danh mục mô phỏng',N'',3690000,8,1),
('TZC0062',N'realme 12 5G 256GB',N'realme',N'Điện thoại',N'Phiên bản bộ nhớ ghi trong tên · Dữ liệu danh mục mô phỏng',N'',5990000,8,1),
('TZC0063',N'realme C67 128GB',N'realme',N'Điện thoại',N'Phiên bản bộ nhớ ghi trong tên · Dữ liệu danh mục mô phỏng',N'',3990000,8,1),
('TZC0064',N'realme C65 128GB',N'realme',N'Điện thoại',N'Phiên bản bộ nhớ ghi trong tên · Dữ liệu danh mục mô phỏng',N'',3490000,8,1),
('TZC0065',N'HONOR X9b 256GB',N'HONOR',N'Điện thoại',N'Phiên bản bộ nhớ ghi trong tên · Dữ liệu danh mục mô phỏng',N'',7490000,8,1),
('TZC0066',N'HONOR X7b 128GB',N'HONOR',N'Điện thoại',N'Phiên bản bộ nhớ ghi trong tên · Dữ liệu danh mục mô phỏng',N'',4590000,8,1),
('TZC0067',N'HONOR 200 256GB',N'HONOR',N'Điện thoại',N'Phiên bản bộ nhớ ghi trong tên · Dữ liệu danh mục mô phỏng',N'',9990000,8,1),
('TZC0068',N'Ốp lưng TPU OPPO Reno12 F',N'TechZone',N'Ốp lưng',N'Phụ kiện bảo vệ · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=6',129000,35,0),
('TZC0069',N'Kính cường lực OPPO Reno12 F',N'TechZone',N'Kính cường lực',N'Phụ kiện bảo vệ · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=8',99000,35,0),
('TZC0070',N'Ốp lưng TPU OPPO A78',N'TechZone',N'Ốp lưng',N'Phụ kiện bảo vệ · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=6',129000,35,0),
('TZC0071',N'Kính cường lực OPPO A78',N'TechZone',N'Kính cường lực',N'Phụ kiện bảo vệ · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=8',99000,35,0),
('TZC0072',N'Ốp lưng TPU vivo V40 Lite',N'TechZone',N'Ốp lưng',N'Phụ kiện bảo vệ · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=6',129000,35,0),
('TZC0073',N'Kính cường lực vivo V40 Lite',N'TechZone',N'Kính cường lực',N'Phụ kiện bảo vệ · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=8',99000,35,0),
('TZC0074',N'Ốp lưng TPU vivo Y28',N'TechZone',N'Ốp lưng',N'Phụ kiện bảo vệ · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=6',129000,35,0),
('TZC0075',N'Kính cường lực vivo Y28',N'TechZone',N'Kính cường lực',N'Phụ kiện bảo vệ · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=8',99000,35,0),
('TZC0076',N'Ốp lưng TPU realme C67',N'TechZone',N'Ốp lưng',N'Phụ kiện bảo vệ · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=6',129000,35,0),
('TZC0077',N'Kính cường lực realme C67',N'TechZone',N'Kính cường lực',N'Phụ kiện bảo vệ · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=8',99000,35,0),
('TZC0078',N'Ốp lưng TPU HONOR X9b',N'TechZone',N'Ốp lưng',N'Phụ kiện bảo vệ · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=6',129000,35,0),
('TZC0079',N'Kính cường lực HONOR X9b',N'TechZone',N'Kính cường lực',N'Phụ kiện bảo vệ · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=8',99000,35,0),
('TZC0080',N'Củ sạc Anker 30W USB-C',N'Anker',N'Sạc & cáp',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=1',399000,30,0),
('TZC0081',N'Củ sạc Anker 65W GaN',N'Anker',N'Sạc & cáp',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=1',749000,30,0),
('TZC0082',N'Cáp Anker USB-C 100W 1m',N'Anker',N'Sạc & cáp',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=3',249000,30,0),
('TZC0083',N'Pin dự phòng Anker 10.000mAh',N'Anker',N'Pin dự phòng',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=4',699000,30,0),
('TZC0084',N'Cáp UGREEN USB-C 60W',N'UGREEN',N'Sạc & cáp',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=3',179000,30,0),
('TZC0085',N'Hub UGREEN 5 trong 1',N'UGREEN',N'Hub USB',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=13',649000,30,0),
('TZC0086',N'Cáp chuyển UGREEN USB-C sang USB-A',N'UGREEN',N'Cáp chuyển đổi',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=13',169000,30,0),
('TZC0087',N'Củ sạc UGREEN GaN 45W',N'UGREEN',N'Sạc & cáp',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=1',499000,30,0),
('TZC0088',N'Pin dự phòng Baseus 20.000mAh',N'Baseus',N'Pin dự phòng',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=4',699000,30,0),
('TZC0089',N'Đế sạc không dây Baseus 15W',N'Baseus',N'Sạc không dây',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=5',449000,30,0),
('TZC0090',N'Giá đỡ Baseus trên ô tô',N'Baseus',N'Phụ kiện ô tô',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=10',329000,30,0),
('TZC0091',N'Đế sạc 3 trong 1 Belkin',N'Belkin',N'Sạc không dây',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=15',1299000,30,0),
('TZC0092',N'Cáp USB-C Belkin 1m',N'Belkin',N'Sạc & cáp',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=3',299000,30,0),
('TZC0093',N'Tai nghe JBL Wave Buds',N'JBL',N'Tai nghe Bluetooth',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=2',1190000,30,0),
('TZC0094',N'Tai nghe chụp tai JBL Tune',N'JBL',N'Tai nghe Bluetooth',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=11',1490000,30,0),
('TZC0095',N'Tai nghe chụp tai Sony Bluetooth',N'Sony',N'Tai nghe Bluetooth',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=11',1890000,30,0),
('TZC0096',N'Tai nghe USB-C Samsung',N'Samsung',N'Tai nghe có dây',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=14',399000,30,0),
('TZC0097',N'Tai nghe EarPods USB-C Apple',N'Apple',N'Tai nghe có dây',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=14',549000,30,0),
('TZC0098',N'Ốp lưng Spigen iPhone 16 Pro Max',N'Spigen',N'Ốp lưng',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=7',499000,30,0),
('TZC0099',N'Ốp lưng Spigen Galaxy S24 Ultra',N'Spigen',N'Ốp lưng',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=6',499000,30,0),
('TZC0100',N'Kính cường lực ESR iPhone 15',N'ESR',N'Kính cường lực',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=8',219000,30,0),
('TZC0101',N'Kính cường lực ESR Galaxy S24 Ultra',N'ESR',N'Kính cường lực',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=8',219000,30,0),
('TZC0102',N'Giá đỡ ESR để bàn',N'ESR',N'Giá đỡ',N'Sản phẩm danh mục mô phỏng · ảnh minh họa cùng loại',N'assets/images/Accessories_Catalog.png#tile=9',299000,30,0);

DECLARE @employee VARCHAR(10);
-- Receipt records need an existing employee. No staff accounts are fabricated.
SELECT TOP(1) @employee=employee_id FROM dbo.Employees
ORDER BY CASE WHEN LOWER([position]) LIKE N'%kho%' OR LOWER([position]) LIKE '%warehouse%' THEN 0 ELSE 1 END, employee_id;
IF @employee IS NULL AND EXISTS(SELECT 1 FROM @seed s WHERE NOT EXISTS(SELECT 1 FROM dbo.Products p WHERE p.product_id=s.product_id OR p.product_name=s.product_name))
    THROW 50003,'Create an employee in TechZone before seeding inventory with receipt records.',1;

DECLARE @new TABLE(product_id VARCHAR(15) PRIMARY KEY);
INSERT dbo.Products(product_id,product_name,brand_name,product_description,selling_price,image_url,is_serialized,active,approval_status,approval_at,category_id,supplier_id)
OUTPUT inserted.product_id INTO @new
SELECT s.product_id,s.product_name,s.brand_name,s.description,s.price,s.image_url,s.serialized,1,'Approved',GETDATE(),c.category_id,'TZSUP01'
FROM @seed s
CROSS APPLY(SELECT TOP(1) category_id FROM dbo.Categories WHERE category_name=s.category_name AND active=1 ORDER BY category_id) c
WHERE NOT EXISTS(SELECT 1 FROM dbo.Products p WHERE p.product_id=s.product_id OR p.product_name=s.product_name);

-- Seed original inventory/receipt and synthetic IMEIs for newly inserted phones, once only.
IF EXISTS(SELECT 1 FROM @new)
BEGIN
    DECLARE @receipt VARCHAR(15)='TZR'+LEFT(REPLACE(CONVERT(VARCHAR(36),NEWID()),'-',''),12);
    INSERT dbo.Goods_Receipts(receipt_id,supplier_delivery_note,receipt_date,receipt_status,note,confirmed_at,employee_id,supplier_id)
    VALUES(@receipt,'TZ-CATALOG-002',GETDATE(),'Confirmed',N'Khởi tạo tồn kho sản phẩm mô phỏng, script 002',GETDATE(),@employee,'TZSUP01');
    INSERT dbo.Goods_Receipt_Details(receipt_detail_id,quantity_received,quantity_accepted,quantity_rejected,unit_cost,inspection_note,receipt_id,product_id)
    SELECT 'TZGD'+RIGHT(s.product_id,4),s.quantity,s.quantity,0,ROUND(s.price*0.75,0),N'Hàng mẫu mô phỏng',@receipt,s.product_id
    FROM @seed s JOIN @new n ON n.product_id=s.product_id;
    INSERT dbo.Inventory(inventory_id,in_stock,reserved_stock,updated_at,product_id)
    SELECT 'TZINV'+RIGHT(s.product_id,4),s.quantity,0,GETDATE(),s.product_id
    FROM @seed s JOIN @new n ON n.product_id=s.product_id;
    -- Synthetic 15-digit identifiers reserved for demo data, not taken from real devices.
    INSERT dbo.Product_IMEI(imei_id,imei_number,imei_status,import_date,warranty_start_date,warranty_end_date,receipt_detail_id,order_detail_id,product_id)
    SELECT 'TZIM'+RIGHT(s.product_id,4)+RIGHT('000'+CONVERT(VARCHAR(3),v.num),3),
           '99000000'+RIGHT(s.product_id,4)+RIGHT('000'+CONVERT(VARCHAR(3),v.num),3),
           'In_Stock',GETDATE(),NULL,NULL,'TZGD'+RIGHT(s.product_id,4),NULL,s.product_id
    FROM @seed s JOIN @new n ON n.product_id=s.product_id
    CROSS JOIN (VALUES(1),(2),(3),(4),(5),(6),(7),(8)) v(num)
    WHERE s.serialized=1 AND v.num<=s.quantity;
END;

DECLARE @campaigns TABLE(id NVARCHAR(10),code NVARCHAR(30),description NVARCHAR(255),kind NVARCHAR(20),
    percent DECIMAL(10,2),amount DECIMAL(18,2),min_order DECIMAL(18,2),max_discount DECIMAL(18,2));
INSERT @campaigns VALUES
('TZVC01','TZSAVE20',N'Giảm 20.000 đ cho đơn từ 100.000 đ','Fixed',NULL,20000,100000,NULL),
('TZVC02','TZSAVE50',N'Giảm 50.000 đ cho đơn từ 500.000 đ','Fixed',NULL,50000,500000,NULL),
('TZVC03','TZSALE5',N'Giảm 5% cho đơn từ 200.000 đ, tối đa 100.000 đ','Percent',5,NULL,200000,100000),
('TZVC04','TZPHONE300',N'Giảm 300.000 đ cho đơn từ 5.000.000 đ','Fixed',NULL,300000,5000000,NULL),
('TZVC05','TZVIP10',N'Giảm 10% cho đơn từ 10.000.000 đ, tối đa 800.000 đ','Percent',10,NULL,10000000,800000),
('TZVC06','TZSALE100',N'Giảm 100.000 đ cho đơn từ 1.000.000 đ','Fixed',NULL,100000,1000000,NULL);
INSERT dbo.Discounts(discount_id,discount_code,discount_description,discount_type,discount_percent,discount_amount,min_order_amount,max_discount_amount,start_date,end_date,usage_limit,used_count,active)
SELECT id,code,description,kind,percent,amount,min_order,max_discount,DATEADD(day,-1,GETDATE()),DATEADD(day,365,GETDATE()),1000,0,1
FROM @campaigns c WHERE NOT EXISTS(SELECT 1 FROM dbo.Discounts d WHERE d.discount_id=c.id OR d.discount_code=c.code);

COMMIT TRANSACTION;
SELECT DB_NAME() AS DatabaseName,(SELECT COUNT(*) FROM @new) AS ProductsAdded,
 (SELECT COUNT(*) FROM dbo.Products WHERE active=1) AS ActiveProducts,
 (SELECT COUNT(DISTINCT brand_name) FROM dbo.Products WHERE active=1) AS Brands,
 (SELECT COUNT(*) FROM dbo.Discounts WHERE active=1 AND GETDATE() BETWEEN start_date AND end_date AND used_count<usage_limit) AS AvailableVouchers;
END TRY
BEGIN CATCH
 IF @@TRANCOUNT>0 ROLLBACK TRANSACTION;
 THROW;
END CATCH;
GO
-- Final check: both results should be 1; active products should be greater than the old six.
SELECT CASE WHEN OBJECT_ID(N'dbo.TZ_MockCards',N'U') IS NOT NULL AND OBJECT_ID(N'dbo.TZ_MockTransactions',N'U') IS NOT NULL THEN 1 ELSE 0 END AS CardsReady,
 CASE WHEN OBJECT_ID(N'dbo.TZ_SavedVouchers',N'U') IS NOT NULL THEN 1 ELSE 0 END AS VoucherStorageReady,
 (SELECT COUNT(*) FROM dbo.Products WHERE active=1) AS ActiveProducts;
