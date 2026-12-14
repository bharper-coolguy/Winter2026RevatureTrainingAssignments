export{};
enum Direction{
    Up,
    Down,
    Left,
    Right
}

console.log(`${Direction.Up} ${Direction.Down} ${Direction.Left} ${Direction.Right}`);

enum Priority {
    Low = 1,
    Medium, 
    High
}

enum HttpStatus {
    OK = 200,
    NotFound = 404,
    ServerError = 500
}

console.log(`${Priority.Low} ${Priority.Medium} ${Priority.High} | ${HttpStatus.NotFound}`);

console.log(Direction[2]);
console.log(`Saved value 3 means: ${Priority[3]}`);

function isUrgent(priority : Priority) : boolean {
    if (priority >=3) {
        return true;
    }
    return false;
}

console.log(`${isUrgent(Priority.Low)} ${isUrgent(Priority.High)}`);
//isUrgent("High"); // Argument of type "High" is not assignable to parameter of type 'Priority'

enum OrderStatus {
    Pending = "PENDING",
    Shipped = "SHIPPED",
    Delivered = "DELIVERED"
}

let status : OrderStatus = OrderStatus.Pending;
status = OrderStatus.Shipped;
console.log(status);
//status = "SHIPPED"; //Type '"SHIPPED"' is not assignable to type 'OrderStatus'

function getMessage(s: OrderStatus) : string {
    switch(s){
        case OrderStatus.Pending:
            return "Your order is being prepared";
        case OrderStatus.Shipped:
            return "Your order is on the way";
        case OrderStatus.Delivered:
            return "Your order has arrived";
    }
}
console.log(getMessage(OrderStatus.Shipped));

console.log(Object.values(OrderStatus));
console.log(Object.keys(Direction));
console.log(Object.keys(Direction).filter((key) => isNaN(Number(key))));

function toOrderStatus (input: string) : OrderStatus | undefined {
    switch (input) {
        case "PENDING":
            return OrderStatus.Pending;
        case "SHIPPED":
            return OrderStatus.Shipped;
        case "DELIVERED":
            return OrderStatus.Delivered;
        default:
            return undefined;
    }
}

console.log(`${toOrderStatus("DELIVERED")} ${toOrderStatus("LOST")}`);

// I would choose a numeric enum when the order has some intrinsic meaning (like the Admin, Manager, QA, ...) example, or the HttpStatusCode example.
// I would use a string enum when that is not the case, like OrderStatus. There's no reason to think that PENDING would necessarily be more or less 
// important than DELIVERED, or vice versa, so there's no meaning in having an associated number.