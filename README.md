# Restaurant Management System

A Java Swing application for managing a menu, taking orders, reserving tables and simulating payments.

## Try the two roles

Start as a **Waiter** and view the menu. Then restart as an **Admin** and add a dish. Both roles use the same menu service. A proxy checks permission before forwarding a change.

Role selection is a classroom exercise. It provides no account authentication. The payment flow uses a simulated card machine.

## Build and run

Open [RestaurantManagementSystem](RestaurantManagementSystem) in NetBeans, or use PowerShell with a JDK on the path.

```powershell
$src = Get-ChildItem RestaurantManagementSystem/src -Recurse -Filter *.java
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -encoding UTF-8 -d out $src.FullName
java -cp out restaurant.RestaurantApp
```

## Design decisions

| Question | Pattern | Implementation |
| --- | --- | --- |
| Who can edit dishes? | Proxy | [MenuServiceProxy](RestaurantManagementSystem/src/restaurant/proxy/MenuServiceProxy.java) checks the role before a write. |
| How does a reservation take shape? | Builder | [ReservationBuilder](RestaurantManagementSystem/src/restaurant/builder/ReservationBuilder.java) collects the booking fields. |
| How can one payment flow accept cards? | Adapter | [CardPaymentAdapter](RestaurantManagementSystem/src/restaurant/adapter/CardPaymentAdapter.java) wraps the card machine. |
| Which concrete dish gets created? | Factory | [MenuItemFactory](RestaurantManagementSystem/src/restaurant/factory/MenuItemFactory.java) selects a menu item type. |
| How do panels share orders? | Singleton | [OrderManager](RestaurantManagementSystem/src/restaurant/singleton/OrderManager.java) holds the active orders. |

The [entry point](RestaurantManagementSystem/src/restaurant/RestaurantApp.java) creates the menu service and passes the proxy to the main window.
