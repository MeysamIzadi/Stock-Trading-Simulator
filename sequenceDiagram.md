```mermaid
sequenceDiagram
<<<<<<< HEAD
    autonumber
    actor U as Regular User
    participant C as Socket Client
    participant S as Socket Server (Listener)
    participant M as Market (Singleton)
    participant OB as OrderBook (for Stock X)
    participant T as Transaction (Record)
    participant Portfolio/Balance@{"type":"database"}
=======
actor domain.user.User
participant socket
participant backEnd
participant DB@{"type":"database"}
>>>>>>> d3d9c261a26be12013ee1c5fb5243bad51a5e7e7

    Note over U, C: لایه رابط کاربری و شبکه
    U->>C: ثبت سفارش خرید (Symbol, Price, Vol)
    C->>S: ارسال داده‌های سریالیزه شده (JSON/Object) via Socket
    
    Note over M: لایه منطق بیزینس
    S->>M: درخواست بررسی و ثبت (processOrder)
    
    alt بازار بسته است (isOpen == false)
        M-->>S: Return MarketClosed Error
        S-->>C: ارسال پیام خطا (Market is Closed)
        C-->>U: نمایش پیام: بازار در حال حاضر بسته است
    else بازار باز است
        activate Portfolio/Balance
        M->>Portfolio/Balance: بررسی موجودی نقد کاربر (RegularUser.balance)
        alt موجودی ناکافی
            Portfolio/Balance-->>M: Insufficient Balance
            deactivate Portfolio/Balance
            M-->>S: Return Error 
            S-->>C: ارسال خطا (Low Balance)
            C-->>U: موجودی کافی نیست
        else موجودی کافی
            M->>M: ایجاد شیء Order (Status: OPEN)
            M->>OB: اضافه کردن به صف (addOrder)
            OB->>OB: MatchOrders() منطق تطبیق
            
            alt سفارشی برای مچ شدن پیدا نشد
                OB-->>M: Order Placed in Queue
                M-->>S: Success (Placed)
                S-->>C: آپدیت وضعیت: سفارش در صف انتظار
            else تطبیق موفق (Match Found)
                OB->>T: ایجاد شیء Transaction
                T->>Portfolio/Balance: به‌روزرسانی موجودی خریدار و فروشنده
                T->>M: ثبت در transactionLog
                OB->>M: تغییر وضعیت سفارش به FILLED
                M-->>S: Success (Matched & Executed)
                S-->>C: ارسال نوتیفیکیشن موفقیت (Trade Executed)
                C-->>U: نمایش پیام: معامله با موفقیت انجام شد
            end
        end
    end
```