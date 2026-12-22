-- ============================================================================
-- TECHZONE STORE - FULL SQL SERVER DATABASE SCRIPT (SCHEMA + DATA)
-- Exported at: 2026-12-22 15:18:16
-- Tables: 30
-- ============================================================================

IF DB_ID(N'TechZoneStore') IS NULL
BEGIN
    CREATE DATABASE [TechZoneStore];
END
GO

USE [TechZoneStore];
GO

-- ============================================================================
-- 1. CREATE TABLES & CONSTRAINTS (PK, UNIQUE, DEFAULT, CHECK)
-- ============================================================================

CREATE TABLE [dbo].[Admin] (
    [admin_id] VARCHAR(10) NOT NULL,
    [admin_full_name] NVARCHAR(100) NOT NULL,
    [admin_birth] DATE NOT NULL,
    [admin_address] NVARCHAR(255) NOT NULL,
    [admin_phone] VARCHAR(15) NOT NULL,
    [admin_email] VARCHAR(255) NOT NULL,
    CONSTRAINT [PK_Admin] PRIMARY KEY ([admin_id]),
    CONSTRAINT [UQ_Admin_email] UNIQUE ([admin_email]),
    CONSTRAINT [UQ_Admin_phone] UNIQUE ([admin_phone])
);
GO

CREATE TABLE [dbo].[Categories] (
    [category_id] VARCHAR(10) NOT NULL,
    [category_name] NVARCHAR(100) NOT NULL,
    [active] BIT NOT NULL CONSTRAINT [DF_Categories_active] DEFAULT ((1)),
    CONSTRAINT [PK_Categories] PRIMARY KEY ([category_id]),
    CONSTRAINT [UQ_Categories_name] UNIQUE ([category_name])
);
GO

CREATE TABLE [dbo].[Customers] (
    [customer_id] VARCHAR(10) NOT NULL,
    [customer_full_name] NVARCHAR(100) NOT NULL,
    [customer_birth] DATE NOT NULL,
    [customer_phone] VARCHAR(15) NOT NULL,
    [customer_email] VARCHAR(255) NOT NULL,
    [customer_address] NVARCHAR(255) NULL,
    [loyalty_points] INT NOT NULL CONSTRAINT [DF_Customers_points] DEFAULT ((0)),
    CONSTRAINT [PK_Customers] PRIMARY KEY ([customer_id]),
    CONSTRAINT [UQ_Customers_email] UNIQUE ([customer_email]),
    CONSTRAINT [UQ_Customers_phone] UNIQUE ([customer_phone]),
    CONSTRAINT [CK_Customers_points] CHECK ([loyalty_points]>=(0))
);
GO

CREATE TABLE [dbo].[Discounts] (
    [discount_id] VARCHAR(10) NOT NULL,
    [discount_code] VARCHAR(30) NOT NULL,
    [discount_description] NVARCHAR(255) NOT NULL,
    [discount_type] VARCHAR(20) NOT NULL CONSTRAINT [DF_Discounts_type] DEFAULT ('Percent'),
    [discount_percent] DECIMAL(5, 2) NULL,
    [discount_amount] DECIMAL(18, 2) NULL,
    [min_order_amount] DECIMAL(18, 2) NOT NULL CONSTRAINT [DF_Discounts_min_order] DEFAULT ((0)),
    [max_discount_amount] DECIMAL(18, 2) NULL,
    [start_date] DATETIME NOT NULL,
    [end_date] DATETIME NOT NULL,
    [usage_limit] INT NOT NULL CONSTRAINT [DF_Discounts_limit] DEFAULT ((100)),
    [used_count] INT NOT NULL CONSTRAINT [DF_Discounts_used] DEFAULT ((0)),
    [active] BIT NOT NULL CONSTRAINT [DF_Discounts_active] DEFAULT ((1)),
    CONSTRAINT [PK_Discounts] PRIMARY KEY ([discount_id]),
    CONSTRAINT [UQ_Discounts_code] UNIQUE ([discount_code]),
    CONSTRAINT [CK_Discounts_amount] CHECK ([discount_amount] IS NULL OR [discount_amount]>(0)),
    CONSTRAINT [CK_Discounts_dates] CHECK ([end_date]>=[start_date]),
    CONSTRAINT [CK_Discounts_percent] CHECK ([discount_percent] IS NULL OR [discount_percent]>(0) AND [discount_percent]<=(100)),
    CONSTRAINT [CK_Discounts_type] CHECK ([discount_type]='Fixed' OR [discount_type]='Percent'),
    CONSTRAINT [CK_Discounts_usage] CHECK ([used_count]>=(0) AND [used_count]<=[usage_limit])
);
GO

CREATE TABLE [dbo].[Employees] (
    [employee_id] VARCHAR(10) NOT NULL,
    [employee_full_name] NVARCHAR(100) NOT NULL,
    [employee_birth] DATE NOT NULL,
    [employee_address] NVARCHAR(255) NOT NULL,
    [employee_phone] VARCHAR(15) NOT NULL,
    [employee_email] VARCHAR(255) NOT NULL,
    [position] NVARCHAR(50) NOT NULL,
    CONSTRAINT [PK_Employees] PRIMARY KEY ([employee_id]),
    CONSTRAINT [UQ_Employees_email] UNIQUE ([employee_email]),
    CONSTRAINT [UQ_Employees_phone] UNIQUE ([employee_phone])
);
GO

CREATE TABLE [dbo].[Orders] (
    [order_id] VARCHAR(20) NOT NULL,
    [order_date] DATETIME NOT NULL CONSTRAINT [DF_Orders_order_date] DEFAULT (getdate()),
    [order_address] NVARCHAR(255) NOT NULL,
    [order_type] VARCHAR(20) NOT NULL CONSTRAINT [DF_Orders_type] DEFAULT ('Online'),
    [order_status] VARCHAR(40) NOT NULL CONSTRAINT [DF_Orders_status] DEFAULT ('Pending'),
    [sub_total] DECIMAL(18, 2) NOT NULL CONSTRAINT [DF_Orders_sub_total] DEFAULT ((0)),
    [discount_amount] DECIMAL(18, 2) NOT NULL CONSTRAINT [DF_Orders_discount] DEFAULT ((0)),
    [total_amount] DECIMAL(18, 2) NOT NULL CONSTRAINT [DF_Orders_total] DEFAULT ((0)),
    [customer_id] VARCHAR(10) NOT NULL,
    [employee_id] VARCHAR(10) NULL,
    [discount_id] VARCHAR(10) NULL,
    CONSTRAINT [PK_Orders] PRIMARY KEY ([order_id]),
    CONSTRAINT [CK_Orders_amounts] CHECK ([sub_total]>=(0) AND [discount_amount]>=(0) AND [total_amount]>=(0)),
    CONSTRAINT [CK_Orders_status] CHECK ([order_status]='Cancelled' OR [order_status]='Completed' OR [order_status]='Delivering' OR [order_status]='Ready to Ship' OR [order_status]='Awaiting Dispatch' OR [order_status]='Pending'),
    CONSTRAINT [CK_Orders_type] CHECK ([order_type]='Counter' OR [order_type]='Online')
);
GO

CREATE TABLE [dbo].[Payment_Methods] (
    [payment_method_id] VARCHAR(15) NOT NULL,
    [method_name] NVARCHAR(50) NOT NULL,
    [description] NVARCHAR(255) NULL,
    [is_active] BIT NOT NULL CONSTRAINT [DF_Payment_Methods_active] DEFAULT ((1)),
    CONSTRAINT [PK_Payment_Methods] PRIMARY KEY ([payment_method_id])
);
GO

CREATE TABLE [dbo].[Payments] (
    [payment_id] VARCHAR(15) NOT NULL,
    [order_id] VARCHAR(20) NOT NULL,
    [payment_method_id] VARCHAR(15) NOT NULL,
    [payment_amount] DECIMAL(18, 2) NOT NULL,
    [payment_status] VARCHAR(30) NOT NULL CONSTRAINT [DF_Payments_status] DEFAULT ('Unpaid'),
    [payment_date] DATETIME NULL,
    [transaction_code] VARCHAR(100) NULL,
    [payment_provider] NVARCHAR(50) NULL,
    CONSTRAINT [PK_Payments] PRIMARY KEY ([payment_id]),
    CONSTRAINT [CK_Payments_amount] CHECK ([payment_amount]>=(0)),
    CONSTRAINT [CK_Payments_status] CHECK ([payment_status]='Refunded' OR [payment_status]='Refund Pending' OR [payment_status]='Failed' OR [payment_status]='Paid' OR [payment_status]='Unpaid')
);
GO

CREATE TABLE [dbo].[Role] (
    [role_id] VARCHAR(10) NOT NULL,
    [role_name] NVARCHAR(50) NOT NULL,
    CONSTRAINT [PK_Role] PRIMARY KEY ([role_id]),
    CONSTRAINT [UQ_Role_role_name] UNIQUE ([role_name])
);
GO

CREATE TABLE [dbo].[Stocktaking] (
    [stocktake_id] VARCHAR(15) NOT NULL,
    [employee_id] VARCHAR(10) NOT NULL,
    [stocktake_date] DATETIME NOT NULL CONSTRAINT [DF_Stocktaking_date] DEFAULT (getdate()),
    [stocktake_status] VARCHAR(30) NOT NULL CONSTRAINT [DF_Stocktaking_status] DEFAULT ('Draft'),
    [note] NVARCHAR(255) NULL,
    [closed_at] DATETIME NULL,
    CONSTRAINT [PK_Stocktaking] PRIMARY KEY ([stocktake_id]),
    CONSTRAINT [CK_Stocktaking_status] CHECK ([stocktake_status]='Closed' OR [stocktake_status]='Reconciled' OR [stocktake_status]='Draft')
);
GO

CREATE TABLE [dbo].[Suppliers] (
    [supplier_id] VARCHAR(10) NOT NULL,
    [supplier_name] NVARCHAR(100) NOT NULL,
    [supplier_address] NVARCHAR(255) NOT NULL,
    [supplier_phone] VARCHAR(15) NOT NULL,
    [supplier_email] VARCHAR(255) NOT NULL,
    [active] BIT NOT NULL CONSTRAINT [DF_Suppliers_active] DEFAULT ((1)),
    CONSTRAINT [PK_Suppliers] PRIMARY KEY ([supplier_id])
);
GO

CREATE TABLE [dbo].[Accounts] (
    [account_id] VARCHAR(10) NOT NULL,
    [username] VARCHAR(100) NOT NULL,
    [password] VARCHAR(255) NOT NULL,
    [active] BIT NOT NULL CONSTRAINT [DF_Accounts_active] DEFAULT ((1)),
    [admin_id] VARCHAR(10) NULL,
    [employee_id] VARCHAR(10) NULL,
    [customer_id] VARCHAR(10) NULL,
    [role_id] VARCHAR(10) NOT NULL,
    CONSTRAINT [PK_Accounts] PRIMARY KEY ([account_id]),
    CONSTRAINT [UQ_Accounts_username] UNIQUE ([username]),
    CONSTRAINT [CK_Accounts_OneOwner] CHECK (((case when [admin_id] IS NULL then (0) else (1) end+case when [employee_id] IS NULL then (0) else (1) end)+case when [customer_id] IS NULL then (0) else (1) end)=(1))
);
GO

CREATE TABLE [dbo].[Cart] (
    [cart_id] VARCHAR(15) NOT NULL,
    [customer_id] VARCHAR(10) NOT NULL,
    CONSTRAINT [PK_Cart] PRIMARY KEY ([cart_id]),
    CONSTRAINT [UQ_Cart_customer] UNIQUE ([customer_id])
);
GO

CREATE TABLE [dbo].[Customer_Returns] (
    [return_id] VARCHAR(15) NOT NULL,
    [order_id] VARCHAR(20) NOT NULL,
    [employee_id] VARCHAR(10) NULL,
    [return_date] DATETIME NOT NULL CONSTRAINT [DF_Customer_Returns_date] DEFAULT (getdate()),
    [return_reason] NVARCHAR(255) NOT NULL,
    [return_status] VARCHAR(30) NOT NULL CONSTRAINT [DF_Customer_Returns_status] DEFAULT ('Pending'),
    [refund_amount] DECIMAL(18, 2) NOT NULL CONSTRAINT [DF_Customer_Returns_refund] DEFAULT ((0)),
    [note] NVARCHAR(255) NULL,
    CONSTRAINT [PK_Customer_Returns] PRIMARY KEY ([return_id]),
    CONSTRAINT [CK_Customer_Returns_refund] CHECK ([refund_amount]>=(0)),
    CONSTRAINT [CK_Customer_Returns_status] CHECK ([return_status]='Cancelled' OR [return_status]='Completed' OR [return_status]='Rejected' OR [return_status]='Approved' OR [return_status]='Pending')
);
GO

CREATE TABLE [dbo].[Goods_Receipts] (
    [receipt_id] VARCHAR(15) NOT NULL,
    [supplier_id] VARCHAR(10) NOT NULL,
    [employee_id] VARCHAR(10) NOT NULL,
    [supplier_delivery_note] VARCHAR(50) NULL,
    [receipt_date] DATETIME NOT NULL CONSTRAINT [DF_Goods_Receipts_date] DEFAULT (getdate()),
    [receipt_status] VARCHAR(30) NOT NULL CONSTRAINT [DF_Goods_Receipts_status] DEFAULT ('Draft'),
    [note] NVARCHAR(255) NULL,
    [confirmed_at] DATETIME NULL,
    CONSTRAINT [PK_Goods_Receipts] PRIMARY KEY ([receipt_id]),
    CONSTRAINT [CK_Goods_Receipts_status] CHECK ([receipt_status]='Cancelled' OR [receipt_status]='Confirmed' OR [receipt_status]='Inspecting' OR [receipt_status]='Draft')
);
GO

CREATE TABLE [dbo].[Payment_Details] (
    [payment_detail_id] VARCHAR(15) NOT NULL,
    [payment_id] VARCHAR(15) NOT NULL,
    [cardholder_name] NVARCHAR(100) NULL,
    [card_last_four] VARCHAR(4) NULL,
    [card_brand] VARCHAR(30) NULL,
    [card_type] VARCHAR(30) NULL,
    [payment_token] VARCHAR(255) NULL,
    [bank_name] NVARCHAR(100) NULL,
    CONSTRAINT [PK_Payment_Details] PRIMARY KEY ([payment_detail_id]),
    CONSTRAINT [UQ_Payment_Details_payment] UNIQUE ([payment_id])
);
GO

CREATE TABLE [dbo].[Products] (
    [product_id] VARCHAR(15) NOT NULL,
    [product_name] NVARCHAR(150) NOT NULL,
    [brand_name] NVARCHAR(50) NOT NULL,
    [product_description] NVARCHAR(MAX) NULL,
    [selling_price] DECIMAL(18, 2) NOT NULL CONSTRAINT [DF_Products_price] DEFAULT ((0)),
    [image_url] VARCHAR(255) NULL,
    [is_serialized] BIT NOT NULL CONSTRAINT [DF_Products_serialized] DEFAULT ((1)),
    [active] BIT NOT NULL CONSTRAINT [DF_Products_active] DEFAULT ((1)),
    [approval_status] VARCHAR(40) NOT NULL CONSTRAINT [DF_Products_approval_status] DEFAULT ('Approved'),
    [approval_at] DATETIME NULL,
    [category_id] VARCHAR(10) NOT NULL,
    [supplier_id] VARCHAR(10) NOT NULL,
    CONSTRAINT [PK_Products] PRIMARY KEY ([product_id]),
    CONSTRAINT [CK_Products_approval_status] CHECK ([approval_status]='Rejected' OR [approval_status]='Approved' OR [approval_status]='Pending'),
    CONSTRAINT [CK_Products_selling_price] CHECK ([selling_price]>=(0))
);
GO

CREATE TABLE [dbo].[Stocktaking_Details] (
    [stocktake_detail_id] VARCHAR(20) NOT NULL,
    [stocktake_id] VARCHAR(15) NOT NULL,
    [product_id] VARCHAR(15) NOT NULL,
    [book_quantity] INT NOT NULL,
    [actual_quantity] INT NOT NULL,
    [reason] NVARCHAR(255) NULL,
    CONSTRAINT [PK_Stocktaking_Details] PRIMARY KEY ([stocktake_detail_id]),
    CONSTRAINT [CK_Stocktaking_Details_qty] CHECK ([book_quantity]>=(0) AND [actual_quantity]>=(0))
);
GO

CREATE TABLE [dbo].[Supplier_Returns] (
    [return_id] VARCHAR(15) NOT NULL,
    [supplier_id] VARCHAR(10) NOT NULL,
    [receipt_id] VARCHAR(15) NOT NULL,
    [employee_id] VARCHAR(10) NOT NULL,
    [return_date] DATETIME NOT NULL CONSTRAINT [DF_Supplier_Returns_date] DEFAULT (getdate()),
    [return_status] VARCHAR(30) NOT NULL,
    [reason] NVARCHAR(255) NULL,
    CONSTRAINT [PK_Supplier_Returns] PRIMARY KEY ([return_id])
);
GO

CREATE TABLE [dbo].[Cart_Details] (
    [cart_id] VARCHAR(15) NOT NULL,
    [product_id] VARCHAR(15) NOT NULL,
    [quantity] INT NOT NULL,
    CONSTRAINT [PK_Cart_Details] PRIMARY KEY ([cart_id], [product_id]),
    CONSTRAINT [CK_Cart_Details_quantity] CHECK ([quantity]>(0))
);
GO

CREATE TABLE [dbo].[Goods_Receipt_Details] (
    [receipt_detail_id] VARCHAR(20) NOT NULL,
    [receipt_id] VARCHAR(15) NOT NULL,
    [product_id] VARCHAR(15) NOT NULL,
    [quantity_received] INT NOT NULL,
    [quantity_accepted] INT NOT NULL,
    [quantity_rejected] INT NOT NULL,
    [unit_cost] DECIMAL(18, 2) NOT NULL,
    [inspection_note] NVARCHAR(255) NULL,
    CONSTRAINT [PK_Goods_Receipt_Details] PRIMARY KEY ([receipt_detail_id]),
    CONSTRAINT [CK_Goods_Receipt_Details_quantities] CHECK ([quantity_received]>=(0) AND [quantity_accepted]>=(0) AND [quantity_rejected]>=(0) AND [quantity_received]=([quantity_accepted]+[quantity_rejected])),
    CONSTRAINT [CK_Goods_Receipt_Details_unit_cost] CHECK ([unit_cost]>=(0))
);
GO

CREATE TABLE [dbo].[Inventory] (
    [inventory_id] VARCHAR(10) NOT NULL,
    [in_stock] INT NOT NULL CONSTRAINT [DF_Inventory_in_stock] DEFAULT ((0)),
    [reserved_stock] INT NOT NULL CONSTRAINT [DF_Inventory_reserved] DEFAULT ((0)),
    [updated_at] DATETIME NOT NULL CONSTRAINT [DF_Inventory_updated] DEFAULT (getdate()),
    [product_id] VARCHAR(15) NOT NULL,
    CONSTRAINT [PK_Inventory] PRIMARY KEY ([inventory_id]),
    CONSTRAINT [UQ_Inventory_product] UNIQUE ([product_id]),
    CONSTRAINT [CK_Inventory_in_stock] CHECK ([in_stock]>=(0)),
    CONSTRAINT [CK_Inventory_reserved] CHECK ([reserved_stock]>=(0) AND [reserved_stock]<=[in_stock])
);
GO

CREATE TABLE [dbo].[Order_Details] (
    [order_detail_id] VARCHAR(20) NOT NULL,
    [quantity] INT NOT NULL,
    [price] DECIMAL(18, 2) NOT NULL,
    [order_id] VARCHAR(20) NOT NULL,
    [product_id] VARCHAR(15) NOT NULL,
    CONSTRAINT [PK_Order_Details] PRIMARY KEY ([order_detail_id]),
    CONSTRAINT [CK_Order_Details_price] CHECK ([price]>=(0)),
    CONSTRAINT [CK_Order_Details_quantity] CHECK ([quantity]>(0))
);
GO

CREATE TABLE [dbo].[Price_History] (
    [history_id] VARCHAR(15) NOT NULL,
    [product_id] VARCHAR(15) NOT NULL,
    [old_price] DECIMAL(18, 2) NOT NULL,
    [new_price] DECIMAL(18, 2) NOT NULL,
    [day_apply] DATETIME NOT NULL CONSTRAINT [DF_Price_History_day] DEFAULT (getdate()),
    [approval_status] VARCHAR(40) NOT NULL CONSTRAINT [DF_Price_History_status] DEFAULT ('Approved'),
    CONSTRAINT [PK_Price_History] PRIMARY KEY ([history_id]),
    CONSTRAINT [CK_Price_History_new_price] CHECK ([new_price]>(0)),
    CONSTRAINT [CK_Price_History_old_price] CHECK ([old_price]>=(0)),
    CONSTRAINT [CK_Price_History_status] CHECK ([approval_status]='Rejected' OR [approval_status]='Approved' OR [approval_status]='Pending')
);
GO

CREATE TABLE [dbo].[Product_IMEI] (
    [imei_id] VARCHAR(20) NOT NULL,
    [product_id] VARCHAR(15) NOT NULL,
    [receipt_detail_id] VARCHAR(20) NOT NULL,
    [order_detail_id] VARCHAR(20) NULL,
    [imei_number] VARCHAR(20) NOT NULL,
    [imei_status] VARCHAR(30) NOT NULL CONSTRAINT [DF_Product_IMEI_status] DEFAULT ('In_Stock'),
    [import_date] DATETIME NOT NULL CONSTRAINT [DF_Product_IMEI_import] DEFAULT (getdate()),
    [warranty_start_date] DATETIME NULL,
    [warranty_end_date] DATETIME NULL,
    CONSTRAINT [PK_Product_IMEI] PRIMARY KEY ([imei_id]),
    CONSTRAINT [UQ_Product_IMEI_number] UNIQUE ([imei_number]),
    CONSTRAINT [CK_Product_IMEI_status] CHECK ([imei_status]='Returned_To_Supplier' OR [imei_status]='Defective' OR [imei_status]='Warranty' OR [imei_status]='Sold' OR [imei_status]='Reserved' OR [imei_status]='In_Stock'),
    CONSTRAINT [CK_Product_IMEI_warranty_dates] CHECK ([warranty_end_date] IS NULL OR [warranty_start_date] IS NULL OR [warranty_end_date]>=[warranty_start_date])
);
GO

CREATE TABLE [dbo].[Supplier_Return_Details] (
    [return_detail_id] VARCHAR(20) NOT NULL,
    [return_id] VARCHAR(15) NOT NULL,
    [receipt_detail_id] VARCHAR(20) NOT NULL,
    [product_id] VARCHAR(15) NOT NULL,
    [quantity_returned] INT NOT NULL,
    [return_note] NVARCHAR(255) NULL,
    CONSTRAINT [PK_Supplier_Return_Details] PRIMARY KEY ([return_detail_id]),
    CONSTRAINT [CK_Supplier_Return_Details_quantity] CHECK ([quantity_returned]>(0))
);
GO

CREATE TABLE [dbo].[Warranty_Ticket] (
    [ticket_id] VARCHAR(30) NOT NULL,
    [imei_id] VARCHAR(20) NOT NULL,
    [employee_id] VARCHAR(10) NULL,
    [warranty_description] NVARCHAR(255) NOT NULL,
    [warranty_status] VARCHAR(40) NOT NULL CONSTRAINT [DF_Warranty_Ticket_status] DEFAULT ('Pending Reception'),
    [warranty_fee] DECIMAL(18, 2) NOT NULL CONSTRAINT [DF_Warranty_Ticket_fee] DEFAULT ((0)),
    [received_date] DATETIME NOT NULL CONSTRAINT [DF_Warranty_Ticket_received] DEFAULT (getdate()),
    [completed_date] DATETIME NULL,
    [resolution] NVARCHAR(255) NULL,
    CONSTRAINT [PK_Warranty_Ticket] PRIMARY KEY ([ticket_id]),
    CONSTRAINT [CK_Warranty_Ticket_fee] CHECK ([warranty_fee]>=(0)),
    CONSTRAINT [CK_Warranty_Ticket_status] CHECK ([warranty_status]='Rejected' OR [warranty_status]='Completed' OR [warranty_status]='In Repair' OR [warranty_status]='Accepted for Reception' OR [warranty_status]='Pending Reception')
);
GO

CREATE TABLE [dbo].[Customer_Return_Details] (
    [return_detail_id] VARCHAR(20) NOT NULL,
    [return_id] VARCHAR(15) NOT NULL,
    [order_detail_id] VARCHAR(20) NOT NULL,
    [quantity_returned] INT NOT NULL,
    [condition_status] NVARCHAR(50) NOT NULL,
    [refund_amount] DECIMAL(18, 2) NOT NULL,
    CONSTRAINT [PK_Customer_Return_Details] PRIMARY KEY ([return_detail_id]),
    CONSTRAINT [CK_Customer_Return_Details_quantity] CHECK ([quantity_returned]>(0)),
    CONSTRAINT [CK_Customer_Return_Details_refund] CHECK ([refund_amount]>=(0))
);
GO

CREATE TABLE [dbo].[Feedbacks] (
    [feedback_id] VARCHAR(15) NOT NULL,
    [feedback_description] NVARCHAR(500) NOT NULL,
    [rated] INT NOT NULL,
    [allowed] VARCHAR(40) NOT NULL CONSTRAINT [DF_Feedbacks_allowed] DEFAULT ('Approved'),
    [created_at] DATETIME NOT NULL CONSTRAINT [DF_Feedbacks_created] DEFAULT (getdate()),
    [customer_id] VARCHAR(10) NOT NULL,
    [order_detail_id] VARCHAR(20) NOT NULL,
    CONSTRAINT [PK_Feedbacks] PRIMARY KEY ([feedback_id]),
    CONSTRAINT [UQ_Feedbacks_order_detail] UNIQUE ([order_detail_id]),
    CONSTRAINT [CK_Feedbacks_allowed] CHECK ([allowed]='Rejected' OR [allowed]='Hidden' OR [allowed]='Approved' OR [allowed]='Pending'),
    CONSTRAINT [CK_Feedbacks_rated] CHECK ([rated]>=(1) AND [rated]<=(5))
);
GO

CREATE TABLE [dbo].[Feedback_Responses] (
    [feedback_response_id] VARCHAR(15) NOT NULL,
    [feedback_id] VARCHAR(15) NOT NULL,
    [employee_id] VARCHAR(10) NULL,
    [feedback_response_description] NVARCHAR(500) NOT NULL,
    [responded_at] DATETIME NOT NULL CONSTRAINT [DF_Feedback_Responses_date] DEFAULT (getdate()),
    CONSTRAINT [PK_Feedback_Responses] PRIMARY KEY ([feedback_response_id])
);
GO

-- ============================================================================
-- 2. FOREIGN KEY CONSTRAINTS
-- ============================================================================

ALTER TABLE [dbo].[Accounts] ADD CONSTRAINT [FK_Accounts_Admin] FOREIGN KEY ([admin_id]) REFERENCES [dbo].[Admin] ([admin_id]);
ALTER TABLE [dbo].[Accounts] ADD CONSTRAINT [FK_Accounts_Customers] FOREIGN KEY ([customer_id]) REFERENCES [dbo].[Customers] ([customer_id]);
ALTER TABLE [dbo].[Accounts] ADD CONSTRAINT [FK_Accounts_Employees] FOREIGN KEY ([employee_id]) REFERENCES [dbo].[Employees] ([employee_id]);
ALTER TABLE [dbo].[Accounts] ADD CONSTRAINT [FK_Accounts_Role] FOREIGN KEY ([role_id]) REFERENCES [dbo].[Role] ([role_id]);
ALTER TABLE [dbo].[Cart] ADD CONSTRAINT [FK_Cart_Customers] FOREIGN KEY ([customer_id]) REFERENCES [dbo].[Customers] ([customer_id]);
ALTER TABLE [dbo].[Cart_Details] ADD CONSTRAINT [FK_Cart_Details_Cart] FOREIGN KEY ([cart_id]) REFERENCES [dbo].[Cart] ([cart_id]);
ALTER TABLE [dbo].[Cart_Details] ADD CONSTRAINT [FK_Cart_Details_Products] FOREIGN KEY ([product_id]) REFERENCES [dbo].[Products] ([product_id]);
ALTER TABLE [dbo].[Customer_Return_Details] ADD CONSTRAINT [FK_Customer_Return_Details_Order_Details] FOREIGN KEY ([order_detail_id]) REFERENCES [dbo].[Order_Details] ([order_detail_id]);
ALTER TABLE [dbo].[Customer_Return_Details] ADD CONSTRAINT [FK_Customer_Return_Details_Returns] FOREIGN KEY ([return_id]) REFERENCES [dbo].[Customer_Returns] ([return_id]);
ALTER TABLE [dbo].[Customer_Returns] ADD CONSTRAINT [FK_Customer_Returns_Employees] FOREIGN KEY ([employee_id]) REFERENCES [dbo].[Employees] ([employee_id]);
ALTER TABLE [dbo].[Customer_Returns] ADD CONSTRAINT [FK_Customer_Returns_Orders] FOREIGN KEY ([order_id]) REFERENCES [dbo].[Orders] ([order_id]);
ALTER TABLE [dbo].[Feedback_Responses] ADD CONSTRAINT [FK_Feedback_Responses_Employees] FOREIGN KEY ([employee_id]) REFERENCES [dbo].[Employees] ([employee_id]);
ALTER TABLE [dbo].[Feedback_Responses] ADD CONSTRAINT [FK_Feedback_Responses_Feedbacks] FOREIGN KEY ([feedback_id]) REFERENCES [dbo].[Feedbacks] ([feedback_id]);
ALTER TABLE [dbo].[Feedbacks] ADD CONSTRAINT [FK_Feedbacks_Customers] FOREIGN KEY ([customer_id]) REFERENCES [dbo].[Customers] ([customer_id]);
ALTER TABLE [dbo].[Feedbacks] ADD CONSTRAINT [FK_Feedbacks_Order_Details] FOREIGN KEY ([order_detail_id]) REFERENCES [dbo].[Order_Details] ([order_detail_id]);
ALTER TABLE [dbo].[Goods_Receipt_Details] ADD CONSTRAINT [FK_Goods_Receipt_Details_Products] FOREIGN KEY ([product_id]) REFERENCES [dbo].[Products] ([product_id]);
ALTER TABLE [dbo].[Goods_Receipt_Details] ADD CONSTRAINT [FK_Goods_Receipt_Details_Receipts] FOREIGN KEY ([receipt_id]) REFERENCES [dbo].[Goods_Receipts] ([receipt_id]);
ALTER TABLE [dbo].[Goods_Receipts] ADD CONSTRAINT [FK_Goods_Receipts_Employees] FOREIGN KEY ([employee_id]) REFERENCES [dbo].[Employees] ([employee_id]);
ALTER TABLE [dbo].[Goods_Receipts] ADD CONSTRAINT [FK_Goods_Receipts_Suppliers] FOREIGN KEY ([supplier_id]) REFERENCES [dbo].[Suppliers] ([supplier_id]);
ALTER TABLE [dbo].[Inventory] ADD CONSTRAINT [FK_Inventory_Products] FOREIGN KEY ([product_id]) REFERENCES [dbo].[Products] ([product_id]);
ALTER TABLE [dbo].[Order_Details] ADD CONSTRAINT [FK_Order_Details_Orders] FOREIGN KEY ([order_id]) REFERENCES [dbo].[Orders] ([order_id]);
ALTER TABLE [dbo].[Order_Details] ADD CONSTRAINT [FK_Order_Details_Products] FOREIGN KEY ([product_id]) REFERENCES [dbo].[Products] ([product_id]);
ALTER TABLE [dbo].[Orders] ADD CONSTRAINT [FK_Orders_Customers] FOREIGN KEY ([customer_id]) REFERENCES [dbo].[Customers] ([customer_id]);
ALTER TABLE [dbo].[Orders] ADD CONSTRAINT [FK_Orders_Discounts] FOREIGN KEY ([discount_id]) REFERENCES [dbo].[Discounts] ([discount_id]);
ALTER TABLE [dbo].[Orders] ADD CONSTRAINT [FK_Orders_Employees] FOREIGN KEY ([employee_id]) REFERENCES [dbo].[Employees] ([employee_id]);
ALTER TABLE [dbo].[Payment_Details] ADD CONSTRAINT [FK_Payment_Details_Payments] FOREIGN KEY ([payment_id]) REFERENCES [dbo].[Payments] ([payment_id]);
ALTER TABLE [dbo].[Payments] ADD CONSTRAINT [FK_Payments_Orders] FOREIGN KEY ([order_id]) REFERENCES [dbo].[Orders] ([order_id]);
ALTER TABLE [dbo].[Payments] ADD CONSTRAINT [FK_Payments_Payment_Methods] FOREIGN KEY ([payment_method_id]) REFERENCES [dbo].[Payment_Methods] ([payment_method_id]);
ALTER TABLE [dbo].[Price_History] ADD CONSTRAINT [FK_Price_History_Products] FOREIGN KEY ([product_id]) REFERENCES [dbo].[Products] ([product_id]);
ALTER TABLE [dbo].[Product_IMEI] ADD CONSTRAINT [FK_Product_IMEI_Order_Details] FOREIGN KEY ([order_detail_id]) REFERENCES [dbo].[Order_Details] ([order_detail_id]);
ALTER TABLE [dbo].[Product_IMEI] ADD CONSTRAINT [FK_Product_IMEI_Products] FOREIGN KEY ([product_id]) REFERENCES [dbo].[Products] ([product_id]);
ALTER TABLE [dbo].[Product_IMEI] ADD CONSTRAINT [FK_Product_IMEI_Receipt_Details] FOREIGN KEY ([receipt_detail_id]) REFERENCES [dbo].[Goods_Receipt_Details] ([receipt_detail_id]);
ALTER TABLE [dbo].[Products] ADD CONSTRAINT [FK_Products_Categories] FOREIGN KEY ([category_id]) REFERENCES [dbo].[Categories] ([category_id]);
ALTER TABLE [dbo].[Products] ADD CONSTRAINT [FK_Products_Suppliers] FOREIGN KEY ([supplier_id]) REFERENCES [dbo].[Suppliers] ([supplier_id]);
ALTER TABLE [dbo].[Stocktaking] ADD CONSTRAINT [FK_Stocktaking_Employees] FOREIGN KEY ([employee_id]) REFERENCES [dbo].[Employees] ([employee_id]);
ALTER TABLE [dbo].[Stocktaking_Details] ADD CONSTRAINT [FK_Stocktaking_Details_Products] FOREIGN KEY ([product_id]) REFERENCES [dbo].[Products] ([product_id]);
ALTER TABLE [dbo].[Stocktaking_Details] ADD CONSTRAINT [FK_Stocktaking_Details_Stocktaking] FOREIGN KEY ([stocktake_id]) REFERENCES [dbo].[Stocktaking] ([stocktake_id]);
ALTER TABLE [dbo].[Supplier_Return_Details] ADD CONSTRAINT [FK_Supplier_Return_Details_Products] FOREIGN KEY ([product_id]) REFERENCES [dbo].[Products] ([product_id]);
ALTER TABLE [dbo].[Supplier_Return_Details] ADD CONSTRAINT [FK_Supplier_Return_Details_Receipt_Details] FOREIGN KEY ([receipt_detail_id]) REFERENCES [dbo].[Goods_Receipt_Details] ([receipt_detail_id]);
ALTER TABLE [dbo].[Supplier_Return_Details] ADD CONSTRAINT [FK_Supplier_Return_Details_Returns] FOREIGN KEY ([return_id]) REFERENCES [dbo].[Supplier_Returns] ([return_id]);
ALTER TABLE [dbo].[Supplier_Returns] ADD CONSTRAINT [FK_Supplier_Returns_Employees] FOREIGN KEY ([employee_id]) REFERENCES [dbo].[Employees] ([employee_id]);
ALTER TABLE [dbo].[Supplier_Returns] ADD CONSTRAINT [FK_Supplier_Returns_Receipts] FOREIGN KEY ([receipt_id]) REFERENCES [dbo].[Goods_Receipts] ([receipt_id]);
ALTER TABLE [dbo].[Supplier_Returns] ADD CONSTRAINT [FK_Supplier_Returns_Suppliers] FOREIGN KEY ([supplier_id]) REFERENCES [dbo].[Suppliers] ([supplier_id]);
ALTER TABLE [dbo].[Warranty_Ticket] ADD CONSTRAINT [FK_Warranty_Ticket_Employees] FOREIGN KEY ([employee_id]) REFERENCES [dbo].[Employees] ([employee_id]);
ALTER TABLE [dbo].[Warranty_Ticket] ADD CONSTRAINT [FK_Warranty_Ticket_Product_IMEI] FOREIGN KEY ([imei_id]) REFERENCES [dbo].[Product_IMEI] ([imei_id]);
GO

-- ============================================================================
-- 3. ADDITIONAL INDEXES
-- ============================================================================

CREATE INDEX [IX_Order_Details_order_id] ON [dbo].[Order_Details] ([order_id] ASC);
CREATE INDEX [IX_Order_Details_product_id] ON [dbo].[Order_Details] ([product_id] ASC);
CREATE INDEX [IX_Orders_customer_id] ON [dbo].[Orders] ([customer_id] ASC);
CREATE INDEX [IX_Orders_employee_id] ON [dbo].[Orders] ([employee_id] ASC);
CREATE INDEX [IX_Price_History_product_id] ON [dbo].[Price_History] ([product_id] ASC);
CREATE INDEX [IX_Product_IMEI_order_detail_id] ON [dbo].[Product_IMEI] ([order_detail_id] ASC);
CREATE INDEX [IX_Product_IMEI_product_id] ON [dbo].[Product_IMEI] ([product_id] ASC);
CREATE INDEX [IX_Products_category_id] ON [dbo].[Products] ([category_id] ASC);
CREATE INDEX [IX_Products_supplier_id] ON [dbo].[Products] ([supplier_id] ASC);
CREATE INDEX [IX_Warranty_Ticket_imei_id] ON [dbo].[Warranty_Ticket] ([imei_id] ASC);
GO

-- ============================================================================
-- 4. CURRENT DATA
-- ============================================================================

-- Table: [dbo].[Admin] (1 rows)
INSERT INTO [dbo].[Admin] ([admin_id], [admin_full_name], [admin_birth], [admin_address], [admin_phone], [admin_email]) VALUES ('ADM01', N'Nguyễn Thế Vinh', '2004-05-15', N'Quận Ninh Kiều, TP. Cần Thơ', '0901234567', 'admin@techzone.vn');
GO

-- Table: [dbo].[Categories] (7 rows)
INSERT INTO [dbo].[Categories] ([category_id], [category_name], [active]) VALUES ('002', N'Sam Sung', 1);
INSERT INTO [dbo].[Categories] ([category_id], [category_name], [active]) VALUES ('003', N'Realmi', 1);
INSERT INTO [dbo].[Categories] ([category_id], [category_name], [active]) VALUES ('004', N'Tai Nghe', 1);
INSERT INTO [dbo].[Categories] ([category_id], [category_name], [active]) VALUES ('CAT01', N'Điện thoại thông minh', 1);
INSERT INTO [dbo].[Categories] ([category_id], [category_name], [active]) VALUES ('CAT02', N'Cáp sạc & Củ sạc nhanh', 1);
INSERT INTO [dbo].[Categories] ([category_id], [category_name], [active]) VALUES ('CAT03', N'Tai nghe không dây', 1);
INSERT INTO [dbo].[Categories] ([category_id], [category_name], [active]) VALUES ('CAT04', N'Ốp lưng & Kính cường lực', 1);
GO

-- Table: [dbo].[Customers] (2 rows)
INSERT INTO [dbo].[Customers] ([customer_id], [customer_full_name], [customer_birth], [customer_phone], [customer_email], [customer_address], [loyalty_points]) VALUES ('CUS01', N'Bùi Mỹ Nguyên', '2004-09-12', '0911222333', 'nguyen.bui@gmail.com', N'123 Đường 3/2, Phường Xuân Khánh, Quận Ninh Kiều, TP. Cần Thơ', 250);
INSERT INTO [dbo].[Customers] ([customer_id], [customer_full_name], [customer_birth], [customer_phone], [customer_email], [customer_address], [loyalty_points]) VALUES ('CUS02', N'Lê Hoàng Nam', '2001-03-25', '0912333444', 'nam.le@gmail.com', N'45 Nguyễn Văn Cừ, Phường An Khánh, Quận Ninh Kiều, TP. Cần Thơ', 80);
GO

-- Table: [dbo].[Discounts] (2 rows)
INSERT INTO [dbo].[Discounts] ([discount_id], [discount_code], [discount_description], [discount_type], [discount_percent], [discount_amount], [min_order_amount], [max_discount_amount], [start_date], [end_date], [usage_limit], [used_count], [active]) VALUES ('DSC01', 'TECHZONE10', N'Giảm 10% tối đa 1.000.000đ cho đơn hàng từ 15.000.000đ', 'Percent', 10.00, NULL, 15000000.00, 1000000.00, '2026-11-01 00:00:00.000', '2027-03-31 00:00:00.000', 100, 1, 1);
INSERT INTO [dbo].[Discounts] ([discount_id], [discount_code], [discount_description], [discount_type], [discount_percent], [discount_amount], [min_order_amount], [max_discount_amount], [start_date], [end_date], [usage_limit], [used_count], [active]) VALUES ('DSC02', 'PHUKIEN100K', N'Giảm trực tiếp 100.000đ khi mua phụ kiện từ 500.000đ', 'Fixed', NULL, 100000.00, 500000.00, 100000.00, '2026-11-01 00:00:00.000', '2027-03-31 00:00:00.000', 200, 0, 1);
GO

-- Table: [dbo].[Employees] (2 rows)
INSERT INTO [dbo].[Employees] ([employee_id], [employee_full_name], [employee_birth], [employee_address], [employee_phone], [employee_email], [position]) VALUES ('EMP01', N'Trương Tấn Thịnh', '2004-08-20', N'Quận Bình Thủy, TP. Cần Thơ', '0902345678', 'thinh.sales@techzone.vn', N'Nhân viên bán hàng');
INSERT INTO [dbo].[Employees] ([employee_id], [employee_full_name], [employee_birth], [employee_address], [employee_phone], [employee_email], [position]) VALUES ('EMP02', N'Trần Minh Khoa', '2003-11-10', N'Quận Cái Răng, TP. Cần Thơ', '0903456789', 'khoa.warehouse@techzone.vn', N'Nhân viên kho');
GO

-- Table: [dbo].[Orders] (1 rows)
INSERT INTO [dbo].[Orders] ([order_id], [order_date], [order_address], [order_type], [order_status], [sub_total], [discount_amount], [total_amount], [customer_id], [employee_id], [discount_id]) VALUES ('ORD20261205001', '2026-12-05 14:30:00.000', N'123 Đường 3/2, Phường Xuân Khánh, Quận Ninh Kiều, TP. Cần Thơ', 'Online', 'Completed', 34990000.00, 1000000.00, 33990000.00, 'CUS01', 'EMP01', 'DSC01');
GO

-- Table: [dbo].[Payment_Methods] (2 rows)
INSERT INTO [dbo].[Payment_Methods] ([payment_method_id], [method_name], [description], [is_active]) VALUES ('PM_CARD', N'Thẻ ngân hàng nội địa / Quốc tế', N'Thanh toán trực tuyến qua thẻ liên kết trên hệ thống TechZone', 1);
INSERT INTO [dbo].[Payment_Methods] ([payment_method_id], [method_name], [description], [is_active]) VALUES ('PM_COD', N'Thanh toán khi nhận hàng (COD)', N'Khách hàng thanh toán tiền mặt trực tiếp khi nhận máy và kiểm tra IMEI', 1);
GO

-- Table: [dbo].[Payments] (1 rows)
INSERT INTO [dbo].[Payments] ([payment_id], [order_id], [payment_method_id], [payment_amount], [payment_status], [payment_date], [transaction_code], [payment_provider]) VALUES ('PAY001', 'ORD20261205001', 'PM_CARD', 33990000.00, 'Paid', '2026-12-05 14:31:00.000', 'TXN-TZ-998877', N'TechZone DemoPay');
GO

-- Table: [dbo].[Role] (4 rows)
INSERT INTO [dbo].[Role] ([role_id], [role_name]) VALUES ('ROL01', N'Admin');
INSERT INTO [dbo].[Role] ([role_id], [role_name]) VALUES ('ROL04', N'Customer');
INSERT INTO [dbo].[Role] ([role_id], [role_name]) VALUES ('ROL02', N'Sales Staff');
INSERT INTO [dbo].[Role] ([role_id], [role_name]) VALUES ('ROL03', N'Warehouse Staff');
GO

-- Table: [dbo].[Suppliers] (3 rows)
INSERT INTO [dbo].[Suppliers] ([supplier_id], [supplier_name], [supplier_address], [supplier_phone], [supplier_email], [active]) VALUES ('SUP01', N'Công ty TNHH Phân Phối Digiworld', N'Quận 1, TP. Hồ Chí Minh', '02839290059', 'sales@dgw.com.vn', 1);
INSERT INTO [dbo].[Suppliers] ([supplier_id], [supplier_name], [supplier_address], [supplier_phone], [supplier_email], [active]) VALUES ('SUP02', N'Công ty CP Bán Lẻ Kỹ Thuật Số FPT Trading', N'Quận 7, TP. Hồ Chí Minh', '02873000911', 'contact@synnexfpt.com', 1);
INSERT INTO [dbo].[Suppliers] ([supplier_id], [supplier_name], [supplier_address], [supplier_phone], [supplier_email], [active]) VALUES ('SUP03', N'Nhà Phân Phối Phụ Kiện Anker Việt Nam', N'Quận Cầu Giấy, Hà Nội', '02437958899', 'partner@anker.vn', 1);
GO

-- Table: [dbo].[Accounts] (5 rows)
INSERT INTO [dbo].[Accounts] ([account_id], [username], [password], [active], [admin_id], [employee_id], [customer_id], [role_id]) VALUES ('ACC01', 'admin', 'Admin@123', 1, 'ADM01', NULL, NULL, 'ROL01');
INSERT INTO [dbo].[Accounts] ([account_id], [username], [password], [active], [admin_id], [employee_id], [customer_id], [role_id]) VALUES ('ACC02', 'sales_thinh', 'Sales@123', 1, NULL, 'EMP01', NULL, 'ROL02');
INSERT INTO [dbo].[Accounts] ([account_id], [username], [password], [active], [admin_id], [employee_id], [customer_id], [role_id]) VALUES ('ACC03', 'warehouse_khoa', 'Ware@123', 1, NULL, 'EMP02', NULL, 'ROL03');
INSERT INTO [dbo].[Accounts] ([account_id], [username], [password], [active], [admin_id], [employee_id], [customer_id], [role_id]) VALUES ('ACC04', 'mynguyen', 'Cust@123', 1, NULL, NULL, 'CUS01', 'ROL04');
INSERT INTO [dbo].[Accounts] ([account_id], [username], [password], [active], [admin_id], [employee_id], [customer_id], [role_id]) VALUES ('ACC05', 'hoangnam', 'Cust@123', 1, NULL, NULL, 'CUS02', 'ROL04');
GO

-- Table: [dbo].[Cart] (2 rows)
INSERT INTO [dbo].[Cart] ([cart_id], [customer_id]) VALUES ('CRT001', 'CUS01');
INSERT INTO [dbo].[Cart] ([cart_id], [customer_id]) VALUES ('CRT002', 'CUS02');
GO

-- Table: [dbo].[Goods_Receipts] (3 rows)
INSERT INTO [dbo].[Goods_Receipts] ([receipt_id], [supplier_id], [employee_id], [supplier_delivery_note], [receipt_date], [receipt_status], [note], [confirmed_at]) VALUES ('REC001', 'SUP01', 'EMP02', 'DGW-2026-8891', '2026-12-01 09:00:00.000', 'Confirmed', N'Nhập lô iPhone 16 Pro Max đợt 1', '2026-12-01 10:15:00.000');
INSERT INTO [dbo].[Goods_Receipts] ([receipt_id], [supplier_id], [employee_id], [supplier_delivery_note], [receipt_date], [receipt_status], [note], [confirmed_at]) VALUES ('REC002', 'SUP02', 'EMP02', 'FPT-2026-4412', '2026-12-02 14:00:00.000', 'Confirmed', N'Nhập lô Samsung Galaxy S24 Ultra', '2026-12-02 15:00:00.000');
INSERT INTO [dbo].[Goods_Receipts] ([receipt_id], [supplier_id], [employee_id], [supplier_delivery_note], [receipt_date], [receipt_status], [note], [confirmed_at]) VALUES ('REC003', 'SUP03', 'EMP02', 'ANK-2026-1102', '2026-12-03 10:00:00.000', 'Confirmed', N'Nhập phụ kiện sạc nhanh Anker', '2026-12-03 10:30:00.000');
GO

-- Table: [dbo].[Payment_Details] (1 rows)
INSERT INTO [dbo].[Payment_Details] ([payment_detail_id], [payment_id], [cardholder_name], [card_last_four], [card_brand], [card_type], [payment_token], [bank_name]) VALUES ('PAYD001', 'PAY001', N'BUI MY NGUYEN', '4589', 'VISA', 'Debit', 'tok_demo_tz_001', N'Vietcombank Cần Thơ');
GO

-- Table: [dbo].[Products] (6 rows)
INSERT INTO [dbo].[Products] ([product_id], [product_name], [brand_name], [product_description], [selling_price], [image_url], [is_serialized], [active], [approval_status], [approval_at], [category_id], [supplier_id]) VALUES ('001', N'Iphone 17 Pro', N'Apple', N'[Phiên bản: Màu Trắng 512GB] gaghfgjshf', 30000000.00, '', 1, 1, 'Approved', '2026-12-16 09:07:51.823', 'CAT01', 'SUP02');
INSERT INTO [dbo].[Products] ([product_id], [product_name], [brand_name], [product_description], [selling_price], [image_url], [is_serialized], [active], [approval_status], [approval_at], [category_id], [supplier_id]) VALUES ('PRD001', N'iPhone 16 Pro Max 256GB - Titan Sa Mạc', N'Apple', N'Chip A18 Pro, màn hình Super Retina XDR 6.9 inch, camera Fusion 48MP, hỗ trợ Apple Intelligence.', 34990000.00, 'iphone-16-pro-max.jpg', 1, 1, 'Approved', '2026-12-15 15:14:05.787', 'CAT01', 'SUP01');
INSERT INTO [dbo].[Products] ([product_id], [product_name], [brand_name], [product_description], [selling_price], [image_url], [is_serialized], [active], [approval_status], [approval_at], [category_id], [supplier_id]) VALUES ('PRD002', N'Samsung Galaxy S24 Ultra 5G 256GB - Xám Titan', N'Samsung', N'Snapdragon 8 Gen 3 for Galaxy, bút S-Pen tích hợp, camera 200MP zoom quang học 5x.', 29990000.00, 'galaxy-s24-ultra.jpg', 1, 1, 'Approved', '2026-12-15 15:14:05.787', 'CAT01', 'SUP02');
INSERT INTO [dbo].[Products] ([product_id], [product_name], [brand_name], [product_description], [selling_price], [image_url], [is_serialized], [active], [approval_status], [approval_at], [category_id], [supplier_id]) VALUES ('PRD003', N'Xiaomi 14T Pro 5G 12GB/512GB - Đen Titan', N'Xiaomi', N'Ống kính Leica Summilux, màn hình AMOLED 144Hz, sạc siêu nhanh HyperCharge 120W.', 16990000.00, 'xiaomi-14t-pro.jpg', 1, 1, 'Approved', '2026-12-15 15:14:05.787', 'CAT01', 'SUP01');
INSERT INTO [dbo].[Products] ([product_id], [product_name], [brand_name], [product_description], [selling_price], [image_url], [is_serialized], [active], [approval_status], [approval_at], [category_id], [supplier_id]) VALUES ('PRD004', N'Củ sạc nhanh Anker Nano II 65W GaN II', N'Anker', N'Công nghệ GaN II siêu nhỏ gọn, hỗ trợ PD/PPS sạc nhanh cho iPhone, Samsung và MacBook.', 750000.00, 'anker-nano-65w.jpg', 0, 1, 'Approved', '2026-12-15 15:14:05.787', 'CAT02', 'SUP03');
INSERT INTO [dbo].[Products] ([product_id], [product_name], [brand_name], [product_description], [selling_price], [image_url], [is_serialized], [active], [approval_status], [approval_at], [category_id], [supplier_id]) VALUES ('PRD005', N'Tai nghe Apple AirPods Pro 2 (USB-C)', N'Apple', N'Chip H2 chống ồn chủ động gấp 2 lần, âm thanh thích ứng, hộp sạc MagSafe chuẩn USB-C.', 5790000.00, 'airpods-pro-2.jpg', 1, 1, 'Approved', '2026-12-15 15:14:05.787', 'CAT03', 'SUP01');
GO

-- Table: [dbo].[Cart_Details] (1 rows)
INSERT INTO [dbo].[Cart_Details] ([cart_id], [product_id], [quantity]) VALUES ('CRT001', 'PRD004', 1);
GO

-- Table: [dbo].[Goods_Receipt_Details] (3 rows)
INSERT INTO [dbo].[Goods_Receipt_Details] ([receipt_detail_id], [receipt_id], [product_id], [quantity_received], [quantity_accepted], [quantity_rejected], [unit_cost], [inspection_note]) VALUES ('RECD001', 'REC001', 'PRD001', 6, 6, 0, 31500000.00, N'Nguyên seal chính hãng VN/A');
INSERT INTO [dbo].[Goods_Receipt_Details] ([receipt_detail_id], [receipt_id], [product_id], [quantity_received], [quantity_accepted], [quantity_rejected], [unit_cost], [inspection_note]) VALUES ('RECD002', 'REC002', 'PRD002', 4, 4, 0, 26500000.00, N'Đủ phụ kiện, hộp nguyên vẹn');
INSERT INTO [dbo].[Goods_Receipt_Details] ([receipt_detail_id], [receipt_id], [product_id], [quantity_received], [quantity_accepted], [quantity_rejected], [unit_cost], [inspection_note]) VALUES ('RECD003', 'REC003', 'PRD004', 25, 25, 0, 520000.00, N'Đạt chuẩn kiểm định');
GO

-- Table: [dbo].[Inventory] (6 rows)
INSERT INTO [dbo].[Inventory] ([inventory_id], [in_stock], [reserved_stock], [updated_at], [product_id]) VALUES ('IN871855', 0, 0, '2026-12-16 09:07:51.857', '001');
INSERT INTO [dbo].[Inventory] ([inventory_id], [in_stock], [reserved_stock], [updated_at], [product_id]) VALUES ('INV01', 5, 0, '2026-12-22 10:54:28.470', 'PRD001');
INSERT INTO [dbo].[Inventory] ([inventory_id], [in_stock], [reserved_stock], [updated_at], [product_id]) VALUES ('INV02', 4, 0, '2026-12-15 15:14:05.817', 'PRD002');
INSERT INTO [dbo].[Inventory] ([inventory_id], [in_stock], [reserved_stock], [updated_at], [product_id]) VALUES ('INV03', 6, 0, '2026-12-15 15:14:05.817', 'PRD003');
INSERT INTO [dbo].[Inventory] ([inventory_id], [in_stock], [reserved_stock], [updated_at], [product_id]) VALUES ('INV04', 25, 0, '2026-12-15 15:14:05.817', 'PRD004');
INSERT INTO [dbo].[Inventory] ([inventory_id], [in_stock], [reserved_stock], [updated_at], [product_id]) VALUES ('INV05', 10, 0, '2026-12-15 15:14:05.817', 'PRD005');
GO

-- Table: [dbo].[Order_Details] (1 rows)
INSERT INTO [dbo].[Order_Details] ([order_detail_id], [quantity], [price], [order_id], [product_id]) VALUES ('ORDD20261205001', 1, 34990000.00, 'ORD20261205001', 'PRD001');
GO

-- Table: [dbo].[Price_History] (2 rows)
INSERT INTO [dbo].[Price_History] ([history_id], [product_id], [old_price], [new_price], [day_apply], [approval_status]) VALUES ('HIS001', 'PRD001', 35990000.00, 34990000.00, '2026-12-15 15:14:05.807', 'Approved');
INSERT INTO [dbo].[Price_History] ([history_id], [product_id], [old_price], [new_price], [day_apply], [approval_status]) VALUES ('HIS002', 'PRD002', 31990000.00, 29990000.00, '2026-12-15 15:14:05.807', 'Approved');
GO

-- Table: [dbo].[Product_IMEI] (10 rows)
INSERT INTO [dbo].[Product_IMEI] ([imei_id], [product_id], [receipt_detail_id], [order_detail_id], [imei_number], [imei_status], [import_date], [warranty_start_date], [warranty_end_date]) VALUES ('IMEI001', 'PRD001', 'RECD001', 'ORDD20261205001', '356891110000011', 'Sold', '2026-12-01 10:15:00.000', '2026-12-06 16:00:00.000', '2027-12-06 16:00:00.000');
INSERT INTO [dbo].[Product_IMEI] ([imei_id], [product_id], [receipt_detail_id], [order_detail_id], [imei_number], [imei_status], [import_date], [warranty_start_date], [warranty_end_date]) VALUES ('IMEI002', 'PRD001', 'RECD001', NULL, '356891110000012', 'In_Stock', '2026-12-01 10:15:00.000', NULL, NULL);
INSERT INTO [dbo].[Product_IMEI] ([imei_id], [product_id], [receipt_detail_id], [order_detail_id], [imei_number], [imei_status], [import_date], [warranty_start_date], [warranty_end_date]) VALUES ('IMEI003', 'PRD001', 'RECD001', NULL, '356891110000013', 'In_Stock', '2026-12-01 10:15:00.000', NULL, NULL);
INSERT INTO [dbo].[Product_IMEI] ([imei_id], [product_id], [receipt_detail_id], [order_detail_id], [imei_number], [imei_status], [import_date], [warranty_start_date], [warranty_end_date]) VALUES ('IMEI004', 'PRD001', 'RECD001', NULL, '356891110000014', 'In_Stock', '2026-12-01 10:15:00.000', NULL, NULL);
INSERT INTO [dbo].[Product_IMEI] ([imei_id], [product_id], [receipt_detail_id], [order_detail_id], [imei_number], [imei_status], [import_date], [warranty_start_date], [warranty_end_date]) VALUES ('IMEI005', 'PRD001', 'RECD001', NULL, '356891110000015', 'In_Stock', '2026-12-01 10:15:00.000', NULL, NULL);
INSERT INTO [dbo].[Product_IMEI] ([imei_id], [product_id], [receipt_detail_id], [order_detail_id], [imei_number], [imei_status], [import_date], [warranty_start_date], [warranty_end_date]) VALUES ('IMEI006', 'PRD001', 'RECD001', NULL, '356891110000016', 'In_Stock', '2026-12-01 10:15:00.000', NULL, NULL);
INSERT INTO [dbo].[Product_IMEI] ([imei_id], [product_id], [receipt_detail_id], [order_detail_id], [imei_number], [imei_status], [import_date], [warranty_start_date], [warranty_end_date]) VALUES ('IMEI007', 'PRD002', 'RECD002', NULL, '358902220000021', 'In_Stock', '2026-12-02 15:00:00.000', NULL, NULL);
INSERT INTO [dbo].[Product_IMEI] ([imei_id], [product_id], [receipt_detail_id], [order_detail_id], [imei_number], [imei_status], [import_date], [warranty_start_date], [warranty_end_date]) VALUES ('IMEI008', 'PRD002', 'RECD002', NULL, '358902220000022', 'In_Stock', '2026-12-02 15:00:00.000', NULL, NULL);
INSERT INTO [dbo].[Product_IMEI] ([imei_id], [product_id], [receipt_detail_id], [order_detail_id], [imei_number], [imei_status], [import_date], [warranty_start_date], [warranty_end_date]) VALUES ('IMEI009', 'PRD002', 'RECD002', NULL, '358902220000023', 'In_Stock', '2026-12-02 15:00:00.000', NULL, NULL);
INSERT INTO [dbo].[Product_IMEI] ([imei_id], [product_id], [receipt_detail_id], [order_detail_id], [imei_number], [imei_status], [import_date], [warranty_start_date], [warranty_end_date]) VALUES ('IMEI010', 'PRD002', 'RECD002', NULL, '358902220000024', 'In_Stock', '2026-12-02 15:00:00.000', NULL, NULL);
GO

-- Table: [dbo].[Feedbacks] (1 rows)
INSERT INTO [dbo].[Feedbacks] ([feedback_id], [feedback_description], [rated], [allowed], [created_at], [customer_id], [order_detail_id]) VALUES ('FBK001', N'Máy nguyên seal chính hãng, nhân viên kiểm tra IMEI và giao hàng tại Ninh Kiều rất nhanh!', 5, 'Approved', '2026-12-07 09:00:00.000', 'CUS01', 'ORDD20261205001');
GO

-- Table: [dbo].[Feedback_Responses] (1 rows)
INSERT INTO [dbo].[Feedback_Responses] ([feedback_response_id], [feedback_id], [employee_id], [feedback_response_description], [responded_at]) VALUES ('FBR001', 'FBK001', 'EMP01', N'TechZone cảm ơn bạn Mỹ Nguyên đã tin tưởng ủng hộ! Chúc bạn có trải nghiệm tuyệt vời cùng iPhone 16 Pro Max.', '2026-12-07 10:15:00.000');
GO

