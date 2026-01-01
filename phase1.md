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
	+ addRegularUser(Name, lastName,postId, adress) domain.user.RegularUser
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
	+ addBrokerUser(name, lastName, id, postID, adress) : boolean
	+ removeBrokerUser(id)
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

## Design CLI interface
### BrokerUser commands
- `login -username <id> -pass <pass>`
	- out1: `Successful login.`
	- out2: `Password or id incorrect`
	- note: here we should have a counter that count how many times someone want to login to system.
- `logout`
	- out: got to login page
- `addRegularUser -name <name> -lastName <lastName> -id <id> -postId <postId> -address "<address>" -balance <balance> -pass <pass>`
	- `IllegalArgumentException` : if name or lastName or postId or address balance has incorrect format!
	  #TODO for balance (should be posetive)
- `changePass -currentPassword <pass> -newPassword <pass>`
	- `IlegalArgumentException` : if pass format is not ok
	- `yout successfuly change.`
	- `current password is incorrect.`
- `changeUserName -userId <id> userNewName <new name>`
	- `IllegalArgumentException`: if name format is incorrect
	- out2: User id is not fount (`key in hashmap is not founed`). here the `get` method return `null`
- `changeUserLastName  -userId <id> userNewLastName <LastName>`
	- `IllegalArgumentException` : if new last name has incorrect format 
- `ban -userId <id>`
	- out: user not found
- `unban -userId <id>`
	- out: user not found


### AdminUser commands

- `login -username <id> -pass <pass>`
  - out1: `Successful login.`
  - out2: `Password or id incorrect.`
  - out3: `Too many failed attempts. Try again later.`

- `logout`
  - out: `Logged out successfully. Returning to login page.`

- `openmarket`
  - out1: `Market is now OPEN.`
  - out2: `Market is already open.`

- `closemarket`
  - out1: `Market is now CLOSED.`
  - out2: `Market is already closed.`

- `addstock -symbol <symbol> -name "<stock name>" -price <price> -qty <quantity>`
  - out1: `Stock added successfully: <symbol>`
  - out2: `Stock with symbol <symbol> already exists.`
  - `IllegalArgumentException`: if symbol/name is missing, price ≤ 0, quantity < 0, or format is invalid

- `removestock -symbol <symbol>`
  - out1: `Stock removed successfully: <symbol>`
  - out2: `Stock not found: <symbol>`
  - `IllegalArgumentException`: if symbol is missing or invalid

- `viewmarketlog`
  - out: `Market log generated: market_log_<current_date>.txt`
  - (Displays path to generated log file; actual content viewing can be extended later)

- `changepass -currentpass <current> -newpass <new>`
  - out1: `Password changed successfully.`
  - out2: `Current password is incorrect.`
  - `IllegalArgumentException`: if new password does not meet complexity requirements (min 8 characters, at least one letter, one digit, one special character)

- `help`
  - out: Displays complete list of available commands with usage examples

### RegularUser commands
- `login -username <id> -pass <pass>`
	- out1: `Successful login.`
 	- out2: `Password or id incorrect.`
	- out3: `Too many failed attempts. Try again later.`
- `logout`
	- out: `Logged out successfully. Returning to login page.`
- `viewStocks`
 	- out: display all stocks in market: `Symbol: <symbol>    Price: <currentPrice>    Available Quantity: <availableQuantity>`
- `marketStatus`
  	- out1: `OPEN` : if Market.isMarketOpen() == true
  	- out2: `CLOSE`
- `buy -symbol <symbol> -price <price> -qty <quantity>`
	- out1: `Buy order placed successfully`
 	- out2: `Market is closed.`
  	- out3: `Insufficient balance.`
  	- `IllegalArgumentException` : if symbol not found or price/quantity format is invalid
- `sell -symbol <symbol> -price <price> -qty <quantity>`
	- out1: `Sell order placed successfully`
 	- out2: `Market is closed.`
  	- out3: `Not enough shares to sell.`
  	- `IllegalArgumentException` : if symbol not found or price/quantity format is invalid
- `portfolio`
	- out: display user's portfolio:
   	`SYMBOL    AVG PRICE    QTY    LAST PRICE    P/L`
    `<symbol>    <avgPrice>    <quantity>    <currentPrice>    <p/l>`
- `export -format <csv|json>`
	- out: `Portfolio exported successfully`
 	- `IllegalArgumentException` : if format is not csv or json
- `changePass -currentPass <pass> -newPass <pass>`
	- out1: `Password changed successfully.`
    - out2: `Current password is incorrect.`
    - `IllegalArgumentException` : if new password format is invalid
- `changeUserName -id <id> -userNewName <new name>`
    - out1: `Username updated successfully.`
    - out2: `User not found.`
    - `IllegalArgumentException` : if new name format is invalid
