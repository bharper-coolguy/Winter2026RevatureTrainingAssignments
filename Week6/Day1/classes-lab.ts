export {};

class Book {
    title : string;
    author : string;

    constructor(title : string, author : string) {
        this.title = title;
        this.author = author;
    }

    getInfo() : string {
        return `${this.title} by ${this.author}`;
    }
}

const book : Book = new Book("TypeScript Basics", "Asha");
console.log(book.getInfo());

class LibraryMember {
    readonly memberId : string;
    private borrowedCount : number = 0;

    constructor(memberId : string ) {
        this.memberId = memberId;
    }

    borrow() : void{
        // Strictly speaking, could be ===3, but this also works and catches anything weird
        if (this.borrowedCount >= 3) {
            console.log("Limit reached: you can borrow only 3 books");
        } else {
            this.borrowedCount++;
        }
    }

    getBorrowedCount() : number {
        return this.borrowedCount;
    }
}

const lb : LibraryMember = new LibraryMember("M-101");
lb.borrow();
lb.borrow();
lb.borrow();
lb.borrow();
console.log(`${lb.memberId} has borrowed ${lb.getBorrowedCount()}`);

//lb.memberId = "52454" // Error: Cannot assign to 'memberId' because it is a read-only property.
//lb.borrowedCount; // Property 'borrowedCount' is private and only accessible within class 'LibraryMember'.

class Laptop {
    public brand : string;
    private price : number;

    constructor(brand : string, price : number) {
        this.brand = brand;
        this.price = price;
    }

    priceAfterDiscount(percent : number) : number {
        return this.price - (this.price * percent);
    }
}

const lp : Laptop = new Laptop("Dell", 50000);
console.log(`${lp.brand} after 10% discount: ${lp.priceAfterDiscount(0.1)}`);

class Result {
    private _score : number = 0;

    set score(value: number) {
        if (value > 100 || value < 0) {
            console.log(`Invalid score: ${value}`);
        } else {
            this._score = value;
        }
    }

    get grade() : string {
        if (this._score >= 90) {
            return "A";
        } else if (this._score >= 75) {
            return "B";
        } else if (this._score >= 50) {
            return "C";
        } else {
            return "F";
        }
    }
}

let rs : Result = new Result();
rs.score = 120;
rs.score = 82;
console.log(`Grade: ${rs.grade}`);

class IdGenerator {
    static nextId = 1;

    static generate() : string {
        const currentId = IdGenerator.nextId;
        IdGenerator.nextId++;
        return `EMP-${currentId}`;
    }
}

console.log(IdGenerator.generate(), IdGenerator.generate(), IdGenerator.generate());

class Employee {
    name : string;
    salary : number;

    constructor(name : string, salary : number) {
        this.name = name;
        this.salary = salary;
    }

    describe() : string {
        return `${this.name} earns ₹${this.salary}`;
    }
}

class Manager extends Employee {
    teamSize : number;

    constructor(name : string, salary : number, teamSize : number) {
        super(name, salary);
        this.teamSize = teamSize;
    }

    describe() : string {
        return `${super.describe()} and manages ${this.teamSize} people`;
    }
}

const e1 : Employee = new Employee("Ravi", 40000);
const m1 : Manager = new Manager("Meera", 90000, 5);
console.log(e1.describe());
console.log(m1.describe());

abstract class Vehicle {
    name : string;

    constructor(name : string) {
        this.name = name;
    }

    abstract wheels() : number;

    info() : string{
        return `${this.name} has ${this.wheels()} wheels`
    }
}

class Car extends Vehicle {
    wheels() : number {
        return 4;
    }
}

class Bike extends Vehicle {
    wheels() : number {
        return 2;
    }
}

let vehicles : Vehicle[] = [new Car("Swift"), new Bike("Pulsar")];
vehicles.forEach((v) => console.log(v.info()));

// new Vehicle("test") // Error: Cannot create an instance of an abstract class.

interface Payable {
    pay(amount : number) : string;
}

class UpiPayment implements Payable{
    upiId : string;

    constructor(upiId : string) {
        this.upiId = upiId;
    }

    pay(amount : number) : string {
        return `Paid ₹${amount} using UPI (${this.upiId})`;
    }
}

class CardPayment implements Payable{
    last4 : number;

    constructor(last4 : number) {
        this.last4 = last4;
    }

    pay(amount : number) : string {
        return `Paid ₹${amount} using card ending ${this.last4}`;
    }
}

const payables : Payable[] = [new UpiPayment("asha@okbank"), new CardPayment(4321)];
payables.forEach((payable) => console.log(payable.pay(500)));

// The difference between an abstract class and an interface is that an abstract class can have implemented code in it, while an interface cannot. Both cannot be instantiated
// as objects. A class can only extend one other class, but it can implement multiple interfaces.