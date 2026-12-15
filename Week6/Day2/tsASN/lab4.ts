export {};

interface Customer {
    id: number;
    name: string;
    email: string;
    password: string;
}

// Use Pick
type nameEmailOnly = Pick<Customer, "name" | "email">

// Use Omit
type noPassword = Omit<Customer, "password">

// Create objects
let nECust : nameEmailOnly = {name: "Jeoffrey", email: "fancy@pants.com"}
let noPasswordCust : noPassword = {id: 55, name: "Doe", email: "john@test.com"};
// Display details
console.log(`Customer Contact Information: `);
console.log(`Name: ${nECust["name"]}`);
console.log(`Email: ${nECust.email}`);
console.log();

console.log(`Customer Public Information: `);
console.log(`ID: ${noPasswordCust.id}`);
console.log(`Name: ${noPasswordCust.name}`);
console.log(`Email: ${noPasswordCust.email}`);

// Property "password" doesn't exist on type noPassword.
//noPasswordCust["password"] = "definitelySecretPassword";