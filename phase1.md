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
	- BigDecimal blance^[1]
	+ depositToBalance(BigDeceimal amount)  boolean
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
	+ getMarketlog()^[2][StockUML.drawio](https://github.com/user-attachments/files/23563617/StockUML.drawio)

}
User <|-- BrokerUser
User <|-- AdminUser
```

۱. برای اینکه به مشکل تبدیل مبنا نخوریم
۲. توضیح درباره $\text{getMarketlog()}$ : خروجی این فایل باید ساخت یک فایل باشد که در آن اطلاعات نوشته میشود

[Uploading StockUML.drawio…]()
<mxfile host="app.diagrams.net" agent="Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.1 Safari/605.1.15" version="29.0.2">
  <diagram name="Page-1" id="8c0HgoWTywtQAoFVpUtX">
    <mxGraphModel dx="414" dy="620" grid="1" gridSize="10" guides="1" tooltips="1" connect="1" arrows="1" fold="1" page="1" pageScale="1" pageWidth="850" pageHeight="1100" math="0" shadow="0">
      <root>
        <mxCell id="0" />
        <mxCell id="1" parent="0" />
        <mxCell id="X1AtYqJYV8iK4M0QKd61-17" value="Stock" style="swimlane;fontStyle=0;childLayout=stackLayout;horizontal=1;startSize=26;fillColor=none;horizontalStack=0;resizeParent=1;resizeParentMax=0;resizeLast=0;collapsible=1;marginBottom=0;whiteSpace=wrap;html=1;" parent="1" vertex="1">
          <mxGeometry x="245" y="40" width="480" height="290" as="geometry" />
        </mxCell>
        <mxCell id="X1AtYqJYV8iK4M0QKd61-18" value="&lt;div&gt;&lt;div&gt;- symbol : String&lt;br&gt;&lt;/div&gt;&lt;div&gt;- name : String&lt;/div&gt;&lt;/div&gt;&lt;div&gt;- currentPrice : double&lt;br&gt;&lt;/div&gt;&lt;div&gt;- availableQuantity : int&lt;/div&gt;&lt;div&gt;- priceHistory :ArrayList&amp;lt;Double&amp;gt;&lt;br&gt;&lt;/div&gt;&lt;div&gt;&lt;br&gt;&lt;/div&gt;" style="text;strokeColor=none;fillColor=none;align=left;verticalAlign=top;spacingLeft=4;spacingRight=4;overflow=hidden;rotatable=0;points=[[0,0.5],[1,0.5]];portConstraint=eastwest;whiteSpace=wrap;html=1;" parent="X1AtYqJYV8iK4M0QKd61-17" vertex="1">
          <mxGeometry y="26" width="480" height="84" as="geometry" />
        </mxCell>
        <mxCell id="X1AtYqJYV8iK4M0QKd61-22" value="" style="line;strokeWidth=1;fillColor=none;align=left;verticalAlign=middle;spacingTop=-1;spacingLeft=3;spacingRight=3;rotatable=0;labelPosition=right;points=[];portConstraint=eastwest;strokeColor=inherit;" parent="X1AtYqJYV8iK4M0QKd61-17" vertex="1">
          <mxGeometry y="110" width="480" height="8" as="geometry" />
        </mxCell>
        <mxCell id="X1AtYqJYV8iK4M0QKd61-20" value="&lt;div&gt;+ Stock(symbol:String, name:String,currentPrice:double, availableQuantity:int)&lt;/div&gt;&lt;div&gt;+ getName() : String&lt;br&gt;&lt;/div&gt;&lt;div&gt;+ getSymbol() : String&lt;br&gt;&lt;/div&gt;&lt;div&gt;+ getCurrentPrice() : double&lt;br&gt;&lt;/div&gt;&lt;div&gt;+ getAvailableQuantity() : int&amp;nbsp;&lt;br&gt;&lt;/div&gt;&lt;div&gt;+ setCurrentPrice(price:double) : void&lt;br&gt;&lt;/div&gt;&lt;div&gt;+ adjustQuantity(amount:int) : void&lt;br&gt;&lt;/div&gt;&lt;div&gt;+ updatePrice(newPrice:double) : void&lt;br&gt;&lt;/div&gt;&lt;div&gt;+ addToHistory(price:double) : void&lt;br&gt;&lt;/div&gt;&lt;div&gt;+ getAveragePrice() : double&lt;/div&gt;+ toString() : String" style="text;strokeColor=none;fillColor=none;align=left;verticalAlign=top;spacingLeft=4;spacingRight=4;overflow=hidden;rotatable=0;points=[[0,0.5],[1,0.5]];portConstraint=eastwest;whiteSpace=wrap;html=1;" parent="X1AtYqJYV8iK4M0QKd61-17" vertex="1">
          <mxGeometry y="118" width="480" height="172" as="geometry" />
        </mxCell>
        <mxCell id="X1AtYqJYV8iK4M0QKd61-25" value="Admin" style="html=1;whiteSpace=wrap;" parent="1" vertex="1">
          <mxGeometry x="470" y="400" width="110" height="50" as="geometry" />
        </mxCell>
        <mxCell id="X1AtYqJYV8iK4M0QKd61-26" value="" style="endArrow=open;endFill=1;endSize=12;html=1;rounded=0;exitX=0.434;exitY=0.041;exitDx=0;exitDy=0;exitPerimeter=0;entryX=0.572;entryY=1.009;entryDx=0;entryDy=0;entryPerimeter=0;" parent="1" source="X1AtYqJYV8iK4M0QKd61-25" target="X1AtYqJYV8iK4M0QKd61-20" edge="1">
          <mxGeometry width="160" relative="1" as="geometry">
            <mxPoint x="425" y="380" as="sourcePoint" />
            <mxPoint x="435" y="340" as="targetPoint" />
          </mxGeometry>
        </mxCell>
      </root>
    </mxGraphModel>
  </diagram>
</mxfile>

