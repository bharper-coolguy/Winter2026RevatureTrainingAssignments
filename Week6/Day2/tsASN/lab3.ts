export {};

interface Book {
    id: number;
    title: string;
    author: string;
    price: number;
}

// Create Partial utility type
type UpdateBook = Partial<Book>;

// Create original book object
const book1 : Book = {id : 11235, title: "The Forever War", author: "Joe Haldeman", price : 500};

// Create update object
const updateBook : UpdateBook = {price: 600}

// Display updated details
console.log(`Original Book Price: ${book1["price"]}`);
console.log(`Updated Book Price: ${{...book1, ...updateBook}["price"]}`);
// Note that this doesn't actually update book1, it creates a new object

// Compiler says this is missing id, title, and author.
//const updateBook2 : Book = {price:600};