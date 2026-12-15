export {};

interface LibraryItem {
    id: number;
    title: string;
    author: string;
    copies: number;
    isbn?: string;
}

// Derived types: NewItem, ItemUpdate, ItemSummary, CatalogRecord
type NewItem = Omit<LibraryItem, "id">;
type ItemUpdate = Partial<NewItem>;
type ItemSummary = Pick<LibraryItem, "title" | "author">;
type CatalogRecord = Readonly<Required<LibraryItem>>;

// Loan tuple type
type Loan = [itemid: number, borrower: string, days: number];

const inventory: LibraryItem[] = [];
let nextId = 1;

// addItem(), updateItem(), getField()
function addItem(item: NewItem) : void{
    let itemWithId : LibraryItem = {id: nextId, ...item};
    nextId++;
    inventory.push(itemWithId);
}

function updateItem(id: number, changes: ItemUpdate) : void{
    let itemIndex = inventory.findIndex((item) => item.id === id);
    let originalItem = inventory.at(itemIndex);
    if (originalItem !== undefined){
        let updatedItem : LibraryItem = {...originalItem, ...changes};
        inventory[itemIndex] = updatedItem;
    }
}

function getField(item: LibraryItem, key: keyof LibraryItem) {
    return item[key];
}

// Add items and print inventory
addItem({title : "Clean Code", author: "Robert C. Martin", copies: 3, isbn: "9780132350884"});
addItem({title: "Refactoring", author: "Martin Fowler", copies: 2});
for (let i = 0; i < inventory.length; i++) {
    let curBk = inventory.at(i);
    if (curBk !== undefined) {
        console.log(`${i+1}. ${curBk.title} by ${curBk.author} (${curBk.copies} copies)}`);
    }
}

// Update copies
let refactoringUpdate : ItemUpdate = {copies: 5};
updateItem(2, refactoringUpdate);
let refactoring = inventory.at(1);
if (refactoring !== undefined) {
    console.log(`Updated copies of "Refactoring": ${refactoring.copies}`);
}

// Print loans
let loan1 : Loan = [1, "Amit", 14];
let loan2 : Loan = [2, "Priya", 7];
let [loan1BookNum, loan1Name, loan1Days] = loan1;
let [loan2BookNum, loan2Name, loan2Days] = loan2;
let loan1Book = inventory.at(inventory.findIndex((item) => item.id === loan1BookNum));
let loan2Book = inventory.at(inventory.findIndex((item) => item.id === loan2BookNum));
if (loan1Book !== undefined) {
    console.log(`${loan1Name} borrowed ${loan1Book.title} for ${loan1Days} days`);
}
if (loan2Book !== undefined) {
    console.log(`${loan2Name} borrowed ${loan2Book.title} for ${loan2Days} days`);
}
// Print a read-only catalog record

refactoring = inventory.at(1);
if (refactoring !== undefined) {
    let isbn = refactoring.isbn;
    if (isbn === undefined) {
        isbn = "N/A";
    }
    const refactoringRecord : CatalogRecord = {id: refactoring.id, title: refactoring.title, 
        author: refactoring.author, copies: refactoring.copies, isbn: isbn};
    console.log(`Catalog Record: ${refactoringRecord.id} | ${refactoringRecord.title} | ISBN: ${refactoringRecord.isbn}`);
}