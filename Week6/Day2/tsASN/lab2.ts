export {};
interface Product {
    id: number;
    name: string;
    price: number;
    category: string;
}

// Create ProductKeys using keyof
type ProductKeys = keyof Product;

// Create product object
let prod : Product = {id: 1, name: "Indoor Standing Lamp", price: 34.99, category: "Furniture"};

// Create displayProductProperty() function
function displayProductProperty(product : Product, prop : ProductKeys) : void {
    console.log(`Product Property: ${prop}`);
    console.log(`Value: ${product[prop]}`);
    console.log() // For the blank space at the end
}

// Call the function

displayProductProperty(prod, "name");
displayProductProperty(prod, "price");

// "brand" isn't a property of Product, so this fails.
// displayProductProperty(prod, "brand");