class Student{
    constructor(name, rollNo, marks) {
        this.name = name;
        this.rollNo = rollNo;
        this.marks = marks;
    }

    getAverage(){
        // Get the sum of the grades
        let total = this.marks.reduce((total, n) => total + n, 0);
        // Divide the total by three (marks is guaranteed to have 3 elements.)
        return total / 3;
    }

    printDetails(){
        console.log(`Student Name: ${this.name}, Roll Number: ${this.rollNo}, Average Grade: ${this.getAverage()}`);
    }
}

// Example student and printed details
let s = new Student("Mark", 5504, [90, 85, 80]);
s.printDetails();