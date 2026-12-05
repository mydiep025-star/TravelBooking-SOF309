-- ============================================================================
-- TravelBookingDB - SQL Server Schema & Seed Data
-- Khớp 100% với các JPA Entity trong com.TravelBooking.entity
-- ============================================================================

IF DB_ID(N'TravelBookingDB') IS NULL
BEGIN
    CREATE DATABASE TravelBookingDB;
END
GO

USE TravelBookingDB;
GO

-- 1. Bảng Role
IF OBJECT_ID(N'dbo.Role', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Role (
        RoleID   INT IDENTITY(1,1) PRIMARY KEY,
        RoleName NVARCHAR(50) NOT NULL UNIQUE
    );
END
GO

-- 2. Bảng Account
IF OBJECT_ID(N'dbo.Account', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Account (
        AccountID               INT IDENTITY(1,1) PRIMARY KEY,
        Username                NVARCHAR(100) NOT NULL UNIQUE,
        Password                NVARCHAR(255) NOT NULL,
        Email                   NVARCHAR(150) NOT NULL UNIQUE,
        Status                  BIT NOT NULL DEFAULT 1,
        EmailVerified           BIT NOT NULL DEFAULT 0,
        VerificationTokenHash   VARCHAR(64) NULL,
        VerificationTokenExpiry BIGINT NULL,
        RoleID                  INT NOT NULL,
        CONSTRAINT FK_Account_Role FOREIGN KEY (RoleID) REFERENCES dbo.Role(RoleID)
    );
END
GO

-- 3. Bảng Customer
IF OBJECT_ID(N'dbo.Customer', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Customer (
        CustomerID  INT IDENTITY(1,1) PRIMARY KEY,
        FullName    NVARCHAR(150) NOT NULL,
        Gender      BIT NULL,
        Phone       VARCHAR(20) NULL,
        Address     NVARCHAR(255) NULL,
        DateOfBirth DATE NULL,
        AccountID   INT UNIQUE NULL,
        CONSTRAINT FK_Customer_Account FOREIGN KEY (AccountID) REFERENCES dbo.Account(AccountID)
    );
END
GO

-- 4. Bảng Employee
IF OBJECT_ID(N'dbo.Employee', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Employee (
        EmployeeID INT IDENTITY(1,1) PRIMARY KEY,
        FullName   NVARCHAR(150) NOT NULL,
        Phone      VARCHAR(20) NULL,
        Address    NVARCHAR(255) NULL,
        Position   NVARCHAR(100) NULL,
        AccountID  INT UNIQUE NULL,
        CONSTRAINT FK_Employee_Account FOREIGN KEY (AccountID) REFERENCES dbo.Account(AccountID)
    );
END
GO

-- 5. Bảng TourCategory
IF OBJECT_ID(N'dbo.TourCategory', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.TourCategory (
        CategoryID   INT IDENTITY(1,1) PRIMARY KEY,
        CategoryName NVARCHAR(150) NOT NULL
    );
END
GO

-- 6. Bảng Tour
IF OBJECT_ID(N'dbo.Tour', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Tour (
        TourID            INT IDENTITY(1,1) PRIMARY KEY,
        TourName          NVARCHAR(255) NOT NULL,
        Destination       NVARCHAR(150) NOT NULL,
        DepartureLocation NVARCHAR(150) NOT NULL,
        Duration          INT NOT NULL,
        Price             DECIMAL(18, 2) NOT NULL,
        AvailableSeats    INT NOT NULL,
        DepartureDate     DATE NOT NULL,
        ReturnDate        DATE NOT NULL,
        Image             NVARCHAR(500) NULL,
        Description       NVARCHAR(MAX) NULL,
        Status            BIT NOT NULL DEFAULT 1,
        CategoryID        INT NULL,
        CONSTRAINT FK_Tour_Category FOREIGN KEY (CategoryID) REFERENCES dbo.TourCategory(CategoryID)
    );
END
GO

-- 7. Bảng Promotion
IF OBJECT_ID(N'dbo.Promotion', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Promotion (
        PromotionID     INT IDENTITY(1,1) PRIMARY KEY,
        PromotionName   NVARCHAR(150) NOT NULL,
        DiscountPercent INT NOT NULL,
        StartDate       DATE NOT NULL,
        EndDate         DATE NOT NULL
    );
END
GO

-- 8. Bảng TourPromotion
IF OBJECT_ID(N'dbo.TourPromotion', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.TourPromotion (
        TourID      INT NOT NULL,
        PromotionID INT NOT NULL,
        CONSTRAINT PK_TourPromotion PRIMARY KEY (TourID, PromotionID),
        CONSTRAINT FK_TourPromotion_Tour FOREIGN KEY (TourID) REFERENCES dbo.Tour(TourID),
        CONSTRAINT FK_TourPromotion_Promotion FOREIGN KEY (PromotionID) REFERENCES dbo.Promotion(PromotionID)
    );
END
GO

-- 9. Bảng Booking
IF OBJECT_ID(N'dbo.Booking', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Booking (
        BookingID   INT IDENTITY(1,1) PRIMARY KEY,
        BookingDate DATETIME NOT NULL DEFAULT GETDATE(),
        TotalAmount DECIMAL(18, 2) NOT NULL,
        Status      NVARCHAR(50) NOT NULL,
        CustomerID  INT NOT NULL,
        CONSTRAINT FK_Booking_Customer FOREIGN KEY (CustomerID) REFERENCES dbo.Customer(CustomerID)
    );
END
GO

-- 10. Bảng BookingDetail
IF OBJECT_ID(N'dbo.BookingDetail', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.BookingDetail (
        BookingDetailID INT IDENTITY(1,1) PRIMARY KEY,
        BookingID       INT NOT NULL,
        TourID          INT NOT NULL,
        Quantity        INT NOT NULL,
        UnitPrice       DECIMAL(18, 2) NOT NULL,
        CONSTRAINT FK_BookingDetail_Booking FOREIGN KEY (BookingID) REFERENCES dbo.Booking(BookingID),
        CONSTRAINT FK_BookingDetail_Tour FOREIGN KEY (TourID) REFERENCES dbo.Tour(TourID)
    );
END
GO

-- 11. Bảng Payment
IF OBJECT_ID(N'dbo.Payment', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Payment (
        PaymentID     INT IDENTITY(1,1) PRIMARY KEY,
        BookingID     INT UNIQUE NOT NULL,
        PaymentDate   DATETIME NOT NULL DEFAULT GETDATE(),
        PaymentMethod NVARCHAR(100) NOT NULL,
        PaymentStatus NVARCHAR(50) NOT NULL,
        CONSTRAINT FK_Payment_Booking FOREIGN KEY (BookingID) REFERENCES dbo.Booking(BookingID)
    );
END
GO

-- ============================================================================
-- SEED DATA (Dữ liệu mẫu - khớp luôn với tài khoản test Selenium & Login)
-- ============================================================================

IF NOT EXISTS (SELECT 1 FROM dbo.Role WHERE RoleName = N'Admin')
    INSERT INTO dbo.Role (RoleName) VALUES (N'Admin');
IF NOT EXISTS (SELECT 1 FROM dbo.Role WHERE RoleName = N'Employee')
    INSERT INTO dbo.Role (RoleName) VALUES (N'Employee');
IF NOT EXISTS (SELECT 1 FROM dbo.Role WHERE RoleName = N'Customer')
    INSERT INTO dbo.Role (RoleName) VALUES (N'Customer');
GO

DECLARE @AdminRoleId INT = (SELECT TOP 1 RoleID FROM dbo.Role WHERE RoleName = N'Admin');
DECLARE @EmpRoleId   INT = (SELECT TOP 1 RoleID FROM dbo.Role WHERE RoleName = N'Employee');
DECLARE @CusRoleId   INT = (SELECT TOP 1 RoleID FROM dbo.Role WHERE RoleName = N'Customer');

-- Tài khoản Admin: admin / Admin@123
IF NOT EXISTS (SELECT 1 FROM dbo.Account WHERE Username = N'admin')
    INSERT INTO dbo.Account (Username, Password, Email, Status, EmailVerified, RoleID)
    VALUES (N'admin', N'Admin@123', N'admin@travelbooking.vn', 1, 1, @AdminRoleId);

-- Tài khoản Employee: employee01 / Emp@1234
IF NOT EXISTS (SELECT 1 FROM dbo.Account WHERE Username = N'employee01')
BEGIN
    INSERT INTO dbo.Account (Username, Password, Email, Status, EmailVerified, RoleID)
    VALUES (N'employee01', N'Emp@1234', N'employee01@travelbooking.vn', 1, 1, @EmpRoleId);

    DECLARE @EmpAccId INT = SCOPE_IDENTITY();
    INSERT INTO dbo.Employee (FullName, Phone, Address, Position, AccountID)
    VALUES (N'Trần Minh Nhân', '0901112233', N'TP. Hồ Chí Minh', N'Điều hành Tour', @EmpAccId);
END

-- Tài khoản Customer: customer01 / Pass1234
IF NOT EXISTS (SELECT 1 FROM dbo.Account WHERE Username = N'customer01')
BEGIN
    INSERT INTO dbo.Account (Username, Password, Email, Status, EmailVerified, RoleID)
    VALUES (N'customer01', N'Pass1234', N'customer01@travelbooking.vn', 1, 1, @CusRoleId);

    DECLARE @CusAccId INT = SCOPE_IDENTITY();
    INSERT INTO dbo.Customer (FullName, Gender, Phone, Address, DateOfBirth, AccountID)
    VALUES (N'Nguyễn Văn An', 1, '0909123456', N'Quận 1, TP. Hồ Chí Minh', '2000-05-15', @CusAccId);
END
GO

-- Loại tour
IF NOT EXISTS (SELECT 1 FROM dbo.TourCategory)
BEGIN
    INSERT INTO dbo.TourCategory (CategoryName) VALUES
        (N'Tour Biển Đảo'),
        (N'Tour Núi Rừng'),
        (N'Tour Văn Hóa - Di Sản');
END
GO

-- Dữ liệu Tour mẫu
IF NOT EXISTS (SELECT 1 FROM dbo.Tour)
BEGIN
    DECLARE @CatBien INT = (SELECT TOP 1 CategoryID FROM dbo.TourCategory WHERE CategoryName = N'Tour Biển Đảo');
    DECLARE @CatNui  INT = (SELECT TOP 1 CategoryID FROM dbo.TourCategory WHERE CategoryName = N'Tour Núi Rừng');
    DECLARE @CatVH   INT = (SELECT TOP 1 CategoryID FROM dbo.TourCategory WHERE CategoryName = N'Tour Văn Hóa - Di Sản');

    INSERT INTO dbo.Tour (TourName, Destination, DepartureLocation, Duration, Price, AvailableSeats, DepartureDate, ReturnDate, Image, Description, Status, CategoryID)
    VALUES
        (N'Phú Quốc Đảo Ngọc 4N3Đ', N'Phú Quốc', N'TP. Hồ Chí Minh', 4, 4890000, 20, '2026-12-15', '2026-12-18',
         N'https://images.unsplash.com/photo-1589394815804-964ed0be2eb5?w=900',
         N'Khám phá Nam Đảo, cáp treo Hòn Thơm, lặn ngắm san hô và chợ đêm Dinh Cậu.', 1, @CatBien),
        (N'Đà Lạt Thành Phố Ngàn Hoa 3N2Đ', N'Đà Lạt', N'TP. Hồ Chí Minh', 3, 2690000, 15, '2026-12-20', '2026-12-22',
         N'https://images.unsplash.com/photo-1559592413-7cec4d0cae2b?w=900',
         N'Săn mây Cầu Đất, thung lũng Tình Yêu, thiền viện Trúc Lâm và ẩm thực đêm Đà Lạt.', 1, @CatNui),
        (N'Đà Nẵng - Hội An - Bà Nà Hills 3N2Đ', N'Đà Nẵng', N'Hà Nội', 3, 4290000, 18, '2026-12-22', '2026-12-24',
         N'https://images.unsplash.com/photo-1559592413-7cec4d0cae2b?w=900',
         N'Trải nghiệm Cầu Vàng Bà Nà Hills, phố cổ Hội An lung linh đèn lồng và bán đảo Sơn Trà.', 1, @CatVH),
        (N'Vịnh Hạ Long Du Thuyền 2N1Đ', N'Hạ Long', N'Hà Nội', 2, 2950000, 24, '2026-12-25', '2026-12-26',
         N'https://images.unsplash.com/photo-1528127269322-539801943592?w=900',
         N'Nghỉ đêm trên du thuyền 4 sao, chèo kayak hang Luồn và thăm hang Sửng Sốt.', 1, @CatBien),
        (N'Sapa Chinh Phục Fansipan 3N2Đ', N'Sapa', N'Hà Nội', 3, 3650000, 12, '2026-12-28', '2026-12-30',
         N'https://images.unsplash.com/photo-1504457047772-27faf1c00561?w=900',
         N'Chinh phục nóc nhà Đông Dương Fansipan, bản Cát Cát và đèo Ô Quy Hồ.', 1, @CatNui);
END
GO

-- Khuyến mãi mẫu
IF NOT EXISTS (SELECT 1 FROM dbo.Promotion)
BEGIN
    INSERT INTO dbo.Promotion (PromotionName, DiscountPercent, StartDate, EndDate)
    VALUES
        (N'Ưu đãi mùa lễ hội 2026', 15, '2026-11-01', '2026-12-31'),
        (N'Giảm giá đặt sớm cuối tuần', 10, '2026-11-15', '2027-01-31');
END
GO

-- Booking mẫu
IF NOT EXISTS (SELECT 1 FROM dbo.Booking)
BEGIN
    DECLARE @CusId INT = (SELECT TOP 1 CustomerID FROM dbo.Customer);
    DECLARE @TourId INT = (SELECT TOP 1 TourID FROM dbo.Tour);
    DECLARE @Price DECIMAL(18,2) = (SELECT Price FROM dbo.Tour WHERE TourID = @TourId);

    IF @CusId IS NOT NULL AND @TourId IS NOT NULL
    BEGIN
        INSERT INTO dbo.Booking (BookingDate, TotalAmount, Status, CustomerID)
        VALUES (GETDATE(), @Price * 2, N'Confirmed', @CusId);

        DECLARE @BkId INT = SCOPE_IDENTITY();
        INSERT INTO dbo.BookingDetail (BookingID, TourID, Quantity, UnitPrice)
        VALUES (@BkId, @TourId, 2, @Price);

        INSERT INTO dbo.Payment (BookingID, PaymentDate, PaymentMethod, PaymentStatus)
        VALUES (@BkId, GETDATE(), N'VNPay', N'Paid');
    END
END
GO
