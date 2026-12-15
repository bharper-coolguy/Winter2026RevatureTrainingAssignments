export {};

interface Vehicle {
    id?: number;
    brand?: string;
    model?: string;
}

// Use Required
type RequiredVehicle = Required<Vehicle>

// Use Readonly
type ReadonlyRequiredVehicle = Readonly<RequiredVehicle>

// Create vehicle object
let vehi : ReadonlyRequiredVehicle = {id: 1928374, brand: "Toyota", model: "Forerunner"};

// Display vehicle details
console.log(`Vehicle ID: ${vehi.id}`);
console.log(`Vehicle Brand: ${vehi.brand}`);
console.log(`Vehicle Model: ${vehi.model}`);

// Try modifying vehicle brand
// Cannot assign to brand because it is a read-only property.
//vehi.brand = "Nissan";
//vehi['miles'] = 10000;

// Freezing the object would make vehi completely immutable, whereas it seems like Readonly would mean that an error might be thrown during runtime, as best I can tell.