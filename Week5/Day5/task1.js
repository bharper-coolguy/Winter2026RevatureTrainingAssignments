class Object {
    constructor(id, name, price, inStock, tags) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.inStock = inStock;
        this.tags = tags;
        this.discount = undefined;
        this.createdOn = new Date();
    }

    getLabel(){
        return `Label for item number ${this.id}`;
    }
}

let obj = new Object(1, "item1", 55.55, true, ["outdoors", "cooking", "camping"]);
console.log(obj);
let objStringified = JSON.stringify(obj);
console.log(objStringified);
let convertedObj = JSON.parse(objStringified);
console.log(convertedObj);
// getLabel was removed because functions are not included in stringify()
// discount was removed because undefined values are also (apparently) not included in stringify()
// createdOn was converted to a string during stringify(), and wasn't properly converted back to a 
// Date during the parse, instead remaining a string.