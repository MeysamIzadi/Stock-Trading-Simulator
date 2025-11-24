## اولین افکار برای طراحی UML
### کلاس‌های مورد نیاز
برای پروژه حداقل به کلاس‌های زیر نیاز داریم:
- کاربر
	- کاربرد معمولی
	- کاربرد بروکر (یا همون کارگزاری)
	- کاربرد ادمین سازمان بورس
- سهم
- بازار
- سفارش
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
class User{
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
class RegularUser{
	- BigDecimal balance^[1]
	+ depositToBalance(BigDecimal amount)  boolean
	+ withdrawaFromBalance(BigDecimal amount)  boolean
	+ createSellOrder(BigDecimal price, int volume)
	+ createBuyOreder(BigDecimal price, int volume)
}
User <|-- RegularUser
class BrokerUser{
	+ addRegularUser(Name, lastName,postId, address) RegularUser
	+ changeUserName(name)
	+ changeUserLastName(lastName)
	+ getUserLog(name, id)
	+ banUser(name, id)
	+ unbanUser(name, id)
	+ getUserInfo(anem, id)
}
class AdminUser{
	+ closeMarket()
	+ openMarket()
	+ setschedule(Date date, Time time)
	+ getMarketlog()^[2]
}
User <|-- BrokerUser
User <|-- AdminUser
%% -------------------- STOCK --------------------
class Stock{
    - String symbol
    - String name
    - double currentPrice
    - int availableQuantity
    - ArrayList~Double~ priceHistory
    + Stock(symbol:String, name:String,currentPrice:double, availableQuantity:int)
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
AdminUser --> Stock

%% -------------------- ORDER --------------------

class Order {
    - String orderId
    - Stock stock
    - double price
    - Date timestamp
    - OrderType type
    - OrderStatus status
    - RegularUser owner

    + Order(orderId:String, stock:Stock, type:OrderType, owner:RegularUser)
    + getOrderId() String
    + getStock() Stock
    + setPrice(price:double) void
    + getQuantity() int
    + setQuantity(qty:int) void
    + getTimestamp() Date
    + getType() OrderType
    + getStatus() OrderStatus
    + setStatus(status:OrderStatus) void
    + toString() String
}

class OrderType {
    <<enumeration>>
    BUY
    SELL
}

class OrderStatus {
    <<enumeration>>
    OPEN
    FILLED
    CANCELLED
}

Order --> RegularUser
Order --> Stock
Order --> OrderStatus
Order --> OrderType
```
%% -------------------- MARKET --------------------

۱. برای اینکه به مشکل تبدیل مبنا نخوریم
۲. توضیح درباره $\text{getMarketlog()}$ : خروجی این فایل باید ساخت یک فایل باشد که در آن اطلاعات نوشته میشود
