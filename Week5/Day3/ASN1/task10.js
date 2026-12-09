class Employee{
    constructor(name, id, salary){
        this.name = name;
        this.id = id;
        this.salary = salary;
    }

    displayDetails(){
        console.log(`Employee Name: ${this.name}, ID: ${this.id}, Salary: ${this.salary}`);
    }
}

class PermanentEmployee extends Employee{
    constructor(name, id, salary, bonus){
        super(name, id, salary);
        this.bonus = bonus;
    }

    displayDetails(){
        console.log(`Employee Name: ${this.name}, ID: ${this.id}, Salary: ${this.salary}, Bonus: ${this.bonus}, Total Pay: ${this.salary + this.bonus}`);
    }
}

let e = new Employee("Kelly", 44, 55000.00);
let pe = new PermanentEmployee("Andrew", 45, 50000.50, 2500);
e.displayDetails();
pe.displayDetails();