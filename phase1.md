## Class Diagram
### کلاس‌های مورد نیاز
برای پروژه حداقل به کلاس‌های زیر نیاز داریم:
- کاربر
	- کاربرد معمولی
	- کاربرد بروکر (یا همون کارگزاری)
	- کاربرد ادمین سازمان بورس
- سهم
- بازار
- سفارش
  	- وضعیت (enum)
  	- نوع (enum)
- تراکنش
- پیش نویس (از سفارش میتواند ارث بری کند)
- $\star$بانک (به صورت اضافی)
- $\star$واسطه پرداخت (به صورت اضافی)

### متودهای اساسی هر کلاس

```mermaid
---
title: 1th eddition of class Diagram
---
classDiagram
%% -------------------- USER CLASSES --------------------
class domain.user.User{
	- String name
	- Strign lastName
	- String id
	- String postid
	- String adress
	+ setName(String name)
	+ getName()  String
	+ setLastName(String lastName)
	+ getLastName()  String lastName
	+ setId(String id)
	+ getId()  String
}
class domain.user.RegularUser{
	- BigDecimal balance^[1]
	+ depositToBalance(BigDecimal amount)  boolean
	+ withdrawaFromBalance(BigDecimal amount)  boolean
	+ createSellOrder(BigDecimal price, int volume)
	+ createBuyOreder(BigDecimal price, int volume)
}
domain.user.User <|-- domain.user.RegularUser
class domain.user.BrokerUser{
	+ addRegularUser(Name, lastName,postId, address) domain.user.RegularUser
	+ changeUserName(name)
	+ changeUserLastName(lastName)
	+ getUserLog(name, id)
	+ banUser(name, id)
	+ unbanUser(name, id)
	+ getUserInfo(anem, id)
}
class domain.user.AdminUser{
	+ closeMarket()
	+ openMarket()
	+ setschedule(Date date, Time time)
	+ getMarketlog()^[2]
}
domain.user.User <|-- domain.user.BrokerUser
domain.user.User <|-- domain.user.AdminUser
%% -------------------- STOCK --------------------
class domain.asset.Stock{
    - String symbol
    - String name
    - double currentPrice
    - int availableQuantity
    - ArrayList~Double~ priceHistory
    + domain.asset.Stock(symbol:String, name:String,currentPrice:double, availableQuantity:int)
    + getName()String
    + getSymbol()String
    + getCurrentPrice()double
    + getAvailableQuantity()int 
    + setCurrentPrice(price:double)void
    + adjustQuantity(amount:int)void
    + updatePrice(newPrice:double)void
    + addToHistory(price:double)void
    + getAveragePrice()double
    + toString()String
}
domain.user.AdminUser --> domain.asset.Stock

%% -------------------- ORDER --------------------

class domain.order.Order {
    - String orderId
    - domain.asset.Stock stock
    - double price
	- double volume
    - Date timestamp
    - domain.order.OrderType type
    - domain.order.OrderStatus status
    - domain.user.RegularUser owner

    + domain.order.Order(orderId:String, stock:domain.asset.Stock, type:domain.order.OrderType, owner:domain.user.RegularUser)
    + getOrderId() String
    + getStock() domain.asset.Stock
    + setPrice(price:double) void
    + getVolume() double
    + setVolume(vol:double) void
    + getTimestamp() Date
    + getType() domain.order.OrderType
    + getStatus() domain.order.OrderStatus
    + setStatus(status:domain.order.OrderStatus) void
    + toString() String
}

class domain.order.OrderType {
    <<enumeration>>
    BUY
    SELL
}

class domain.order.OrderStatus {
    <<enumeration>>
	CREATING
    OPEN
    FILLED
    CANCELLED
}

domain.order.Order --> domain.user.RegularUser
domain.order.Order --> domain.asset.Stock
domain.order.Order --> domain.order.OrderStatus
domain.order.Order --> domain.order.OrderType
%% -------------------- MARKET --------------------
class Market {
        <<singleton>>
        - boolean isOpen
        - Date marketDate
        - Time openingTime
        - Time closingTime
        - ArrayList~domain.asset.Stock~ stocks
        - HashMap~String,OrderBook~ allOrderBooks
        - ArrayList~Transaction~ transactionLog
        + openMarket()
        + closeMarket()
        + addStock(domain.asset.Stock stock)
        + removeStock(String symbol)
        + getOrderBook(String symbol) OrderBook
        + generateMarketLog() File
        + exportTransactionsToJSON()
        + isMarketOpen() boolean
    }

    class OrderBook {
        - PriorityQueue~domain.order.Order~ buyOrders   
        - PriorityQueue~domain.order.Order~ sellOrders  
        - String stockSymbol
        + addOrder(domain.order.Order order)
        + cancelOrder(String orderId)
        + matchOrders() ArrayList~Transaction~
        + getBestBuyPrice() double
        + getBestSellPrice() double
        + getMarketDepth() String
        + toString() String
    }

    class Transaction {
        - String transactionId
        - String buyOrderId
        - String sellOrderId
        - double executedPrice
        - int executedQuantity
        - Date executionDate
        - Time executionTime
        - domain.user.RegularUser buyer
        - domain.user.RegularUser seller
        + toString() String
    }

Market "1" --> "*" domain.asset.Stock : contains
Market "1" --> "*" OrderBook : manages
domain.asset.Stock "1" --> "1" OrderBook : has
OrderBook "1" --> "*" domain.order.Order : contains
OrderBook ..> Transaction : generates
Market "1" --> "*" Transaction : records
domain.user.AdminUser --> Market : controls
domain.user.RegularUser --> Market : trades in
```

۱. برای اینکه به مشکل تبدیل مبنا نخوریم
۲. توضیح درباره $\text{getMarketlog()}$ : خروجی این فایل باید ساخت یک فایل باشد که در آن اطلاعات نوشته میشود

## domain.user.User Case Diagram
نیازمندی‌های که در داک پروژه به آنها اشاره شده بودند به شرح زیر هستند! در اینجا لیستی این نیازمندی‌های کاربردی آورده شده است تا با آنچه دردیاگرام خود آورده‌ایم واضح تر باشد! (برای مشاهده بهتر باید همه چیز را Right To Left کنید!)

*   **FR-01:** ثبت‌نام و ورود کاربر (domain.user.User Registration & Login)
*   **FR-02:** نمایش لیست سهام موجود (View Available Stocks)
*   **FR-03:** ایجاد سفارش خرید و فروش (Create Buy/Sell domain.order.Order)
*   **FR-04:** مشاهده پرتفوی شخصی (View Personal Portfolio)
*   **FR-05:** مشاهده لیست تراکنش‌ها (View Transaction History)
*   **FR-06:** مشاهده تاریخچه معاملات سهام (View domain.asset.Stock Trade History) - این مورد ممکن است با FR-05 ادغام یا کمی متفاوت باشد. در اینجا آن را به عنوان مشاهده تاریخچه قیمت سهام (Price History) در نظر می‌گیرم.
*   **FR-07:** مشاهده تغییرات بازار (View Market Changes/Updates)
*   **FR-08:** محاسبه و نمایش ارزش کل پرتفوی (Calculate & Display Total Portfolio Value)
*   **FR-09:** مدیریت رویدادها و Logging (Manage Events & Logging) - این یک use case سیستمی/پشتیبان است.
*   **FR-10:** اتصال کلاینت از طریق سوکت (Connect via Socket) - این نیز یک use case سیستمی است.

نقش‌های زیر را نیز در Class Diagram در نظر گرفته بودیم.
1.  **domain.user.RegularUser** (کاربر عادی)
2.  **domain.user.BrokerUser** (کاربر کارگزاری) - این نقش در داک پروژه اشاره نشده بود ولی ما اضافه کردیم.
3.  **domain.user.AdminUser** (کاربر ادمین)
4.  **ExternalClientSystem** (سیستم کلاینت خارجی - برای FR-10)
5.  **System** (خود سیستم - برای use caseهای پشتیبان مانند Logging)

**دیاگرام ما:**

```mermaid
---
title: domain.asset.Stock Trading Simulator - Use Case Diagram
---
flowchart TD
    subgraph A [Actors]
        direction TB
        RU[Regular domain.user.User]
        BU[Broker domain.user.User]
        AU[Admin domain.user.User]
        ECS[External Client System]
        SYS[System]
    end

    subgraph UC [Use Cases]
        direction TB

        subgraph Authentication [احراز هویت]
            direction TB
            UC_Reg[ثبت‌نام]
            UC_Login[ورود]
        end

        subgraph MarketInteraction [تعامل با بازار]
            direction TB
            UC_ViewStocks[مشاهده سهام موجود]
            UC_ViewMarket[مشاهده تغییرات بازار]
            UC_CreateBuy[ثبت سفارش خرید]
            UC_CreateSell[ثبت سفارش فروش]
        end

        subgraph PortfolioManagement [مدیریت پرتفوی]
            direction TB
            UC_ViewPortfolio[مشاهده پرتفوی]
            UC_ViewValue[مشاهده ارزش کل]
            UC_ViewTrans[مشاهده تاریخچه تراکنش‌ها]
        end

        subgraph UserManagement [مدیریت کاربران - ایده جدید]
            direction TB
            UC_AddUser[افزودن کاربر عادی]
            UC_ModUser[تغییر اطلاعات کاربر]
            UC_ViewUserLog[مشاهده لاگ کاربر]
            UC_BanUser[مسدودسازی کاربر]
        end

        subgraph MarketControl [کنترل بازار - ایده جدید]
            direction TB
            UC_OpenMarket[باز کردن بازار]
            UC_CloseMarket[بستن بازار]
            UC_SetSchedule[تنظیم برنامه بازار]
            UC_ViewMarketLog[مشاهده لاگ بازار]
        end

        subgraph SystemManagement [مدیریت سیستم]
            direction TB
            UC_Log[ذخیره لاگ رویدادها]
            UC_Socket[برقراری ارتباط سوکتی]
        end
    end

    %% Regular domain.user.User 
    RU --> UC_Reg
    RU --> UC_Login
    RU --> UC_ViewStocks
    RU --> UC_ViewMarket
    RU --> UC_CreateBuy
    RU --> UC_CreateSell
    RU --> UC_ViewPortfolio
    RU --> UC_ViewValue
    RU --> UC_ViewTrans

    %% Broker domain.user.User 
    BU --> UC_Login
    BU --> UC_ViewStocks
    BU --> UC_ViewMarket
    BU --> UC_AddUser
    BU --> UC_ModUser
    BU --> UC_ViewUserLog
    BU --> UC_BanUser


    %% Admin domain.user.User 
    AU --> UC_Login
    AU --> UC_OpenMarket
    AU --> UC_CloseMarket
    AU --> UC_SetSchedule
    AU --> UC_ViewMarketLog



    %% System and External Client
    ECS --> UC_Socket
    SYS --> UC_Log


    %% Use Case Dependencies and other stuff
    UC_ViewValue -.->|بستگی دارد به| UC_ViewPortfolio
    UC_CreateBuy -.->|نیازمند| UC_Login
    UC_CreateSell -.->|نیازمند| UC_Login
```

### توضیحات دیاگرام Use Case:

در این دیاگرام همه نیازمندی‌های کاربردی که گفته شده بود برآورده شده اند. (تمام قسمت‌ها چک شده اگه خواستید چیزی را تغییر بدید درمیان بگذارید!)

- **یکپارچه‌سازی ایده‌های جدید با داک اولیه:**
  نقش **domain.user.BrokerUser** و Use Caseهای مربوط به آن (`افزودن کاربر عادی`, `تغییر اطلاعات کاربر` و ...) که در class diagram بود و فراتر از داک اولیه است، به طور کامل در دیاگرام آورده شده‌اند.
- «برقراری ارتباط سوکتی» یعنی چی؟
  پروژه ما شبیه به یک سرور هست و ممکنه که بعدا بخواهند اپ‌های خارجی بهتش دسترسی پیدا کنند و باهاش داده رد و بدل کنند که برای این کار باید این ارتباط سوکتی را می‌گذاشتیم که در FR10 هم آمده است!

## Activity Diagram

```mermaid
---
title: Activity Diagram - Payment Transaction
---
flowchart TD

A([Start]) --> B[domain.user.User Login]
B --> C{Authentication Successful?}
C -- No --> Z([End])
C -- Yes --> D[Select Payment Method]

D --> E{Payment Method?}
E -- Bank Card --> F[Enter Card Details]
E -- Online Gateway --> G[Redirect to Payment Gateway]

F --> H[Validate Card Information]
H --> I{Is Information Valid?}
I -- No --> J[Show Error Message]
J --> Z
I -- Yes --> K[Process Payment via Bank]

K --> L[Deduct Amount from domain.user.User Account]
L --> M[Record Payment Transaction]
M --> Z
```

```mermaid
---
title: Activity Diagram - Add or Remove domain.asset.Stock
---
flowchart TD

A([Start]) --> B[Login as domain.user.AdminUser]
B --> C{Authentication Successful?}
C -- No --> Z([End])
C -- Yes --> D[Select Market Management Operation]

D --> E{Add or Remove domain.asset.Stock?}

%% ADD STOCK
E -- Add domain.asset.Stock --> F[Enter domain.asset.Stock Details]
F --> G[Check If domain.asset.Stock Already Exists]
G --> H{Already Exists?}
H -- Yes --> I[Show Error Message]
I --> F
H -- No --> J[Add domain.asset.Stock to Market]
J --> K[Save domain.asset.Stock in System]
K --> Z

%% REMOVE STOCK
E -- Remove domain.asset.Stock --> M[Select domain.asset.Stock to Remove]
M --> N[Delete domain.asset.Stock from System]
N --> O[Update Market Records]
O --> Z
```

```mermaid
---
title: Activity Diagram - Register domain.asset.Stock Transaction
---
flowchart TD

A([Start]) --> B[Receive Match Signal from OrderBook]
B --> C{Orders Matched?}

C -- No --> D[Keep Orders in Waiting Queue]
D --> Z([End])

C -- Yes --> E[Create New Transaction]

E --> F[Fill Transaction Details]
F --> G[Assign Buyer & Seller]
G --> H[Record Executed Price & Quantity]
H --> I[Record Date & Time]

I --> J[Update Buyer/Seller Balances]
J --> K[Log Transaction in transactionLog]
K --> L[Set Orders Status to FILLED]
L --> Z
```

```mermaid
---
title:  Activity Diagram - domain.user.RegularUser Trading Flow
---
flowchart TD

A([شروع]) --> B["ورود کاربر به سیستم"]
B --> C{"کاربر احراز هویت شد؟"}
C -- خیر --> Z([پایان])
C -- بله --> D["انتخاب نوع سفارش (خرید یا فروش)"]

D --> E["انتخاب سهم"]
E --> F["وارد کردن قیمت و تعداد"]

F --> G{"سفارش معتبر است؟"}
G -- خیر --> H["نمایش پیام خطا و درخواست اصلاح"]
H --> F
G -- بله --> I["domain.order.Order ایجاد شیء"]

I --> J["OrderBook ارسال سفارش به"]

J --> K{"بازار باز است؟"}
K -- خیر --> L["CREATING ثبت سفارش با وضعیت"]
L --> M([پایان])

K -- بله --> N["OrderBook ثبت سفارش در"]

N --> O["matchOrders() اجرای"]
O --> P{"آیا مچ شد؟"}

P -- خیر --> Q["قرار گرفتن در صف انتظار"]
Q --> M([پایان])

P -- بله --> R["ایجاد Transaction"]
R --> S["به‌روزرسانی موجودی کاربران"]
S --> T["به‌روزرسانی قیمت و تعداد سهم"]
T --> U["transactionLog ثبت در"]
U --> V["FILLED تغییر وضعیت سفارش به"]
V --> M([پایان])
```

```mermaid
---
title: Activity Diagram - domain.user.AdminUser Market Control
---
flowchart TD

A([شروع]) --> B["ورود مدیر سیستم"]
B --> C{"احراز هویت شد؟"}
C -- خیر --> Z([پایان])
C -- بله --> D["انتخاب عملیات مدیریتی"]

D --> E["باز کردن بازار"]
D --> F["بستن بازار"]
D --> G["تعیین زمان‌بندی بازار"]
D --> H["مشاهده گزارش بازار"]

E --> I["openMarket() به Market تغییر وضعیت"]
I --> Z

F --> J["closeMarket() به Market تغییر وضعیت"]
J --> Z

G --> K["تنظیمschedule  برای تاریخ و زمان"]
K --> Z

H --> L["تولید فایل گزارش بازار"]
L --> Z
```

```mermaid
---
title: Activity Diagram - domain.order.Order Matching Engine
---
flowchart TD

A([شروع]) --> B[دریافت سفارش جدید]
B --> C[PriorityQueueگذاشتن در]

C --> D{آیا بهترین قیمت خرید >= بهترین قیمت فروش؟}

D -- خیر --> E([توقف: هنوز معامله انجام نمی‌شود])--> D

D -- بله --> F[BUY و BEST SELL انتخاب بهترین]
F --> G[محاسبه قیمت اجرا]
G --> H[محاسبه تعداد اجرا]

H --> I[Transaction ایجاد]
I --> J[کاهش تعداد سفارش‌ها]

J --> K{تعداد باقی‌مانده هست؟}
K -- بله --> D
K -- خیر --> L([پایان])
```

```mermaid
---
title: Activity Diagram - Create domain.user.User by Broker
---
flowchart TD

A([شروع]) --> B[Broker ورود به سیستم به عنوان]
B --> C{احراز هویت موفق؟}
C -- خیر --> Z([پایان])
C -- بله --> D[انتخاب نوع کاربر]
D --> E{نوع کاربر چیست؟}
E -- domain.user.RegularUser --> F[وارد کردن اطلاعات کاربر]
E --کاربر دیگر --> G[نمایش پیام خطا]--> B

F --> H[ذخیره اطلاعات کاربر در سیستم]
H --> I[ایجاد حساب کاربری]
I --> J[ثبت در سیستم]
J --> K[ایجاد سفارش برای کاربر]
K --> L[پایان]
```
