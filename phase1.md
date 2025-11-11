## اولین افکار برای طراجی UML
### کلاس‌های مورد نیاز
رای پروژه حداقل به کلاس‌های زیر نیاز داریم:
- کاربر
	- کاربرد معمولی
	- کاربرد بوکر (یا همون کارگزاری)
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

class User{
	- String name
	- Strign lastName
	- int id
	- String postid
	- String adress
	+ setName(String name)
	+ getName()  String
	+ setLastName(String lastName)
	+ getLastName()  String lastName
	+ getId()  int
}
class RegularUser{
	- BigDecimal blance^[1]
	+ depositToBalance(BigDeceimal amount)  boolean^[2]
	+ withdrawaFromBalance(BigDecimal amount)  boolean^[2]
	+ createSellOrder(BigDecimal price, int volume)
	+ createBuyOreder(BigDecimal price, int volume)
}
User <|-- RegularUser
```

1: برای اینکه داده‌ها در تبدیل مبنایی دچار مشکل نشوند از BigDecimal استفاده میکنیم
2: اگر به خویس سفارش ساخته شد True برگرداند.