export {};

//Declare a tuple
let student : [studentID: number, studentName: string, marks: number] = [101, "Amit", 85];

// Display student details
console.log(`Student ID: ${student[0]}`);
console.log(`Student Name: ${student[1]}`);
console.log(`Marks: ${student[2]}`);
// Use destructuring
let [id, name, marks] = student;
// Display name in uppercase
console.log(`Student Name in Uppercase: ${name.toUpperCase()}`);

// string is not assignable to number, and number is not assignable to string. For tuples, order matters.
//student = ["Amit", 101, 85]