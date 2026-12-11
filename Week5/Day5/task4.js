let stock = {pen:10, book: 3, bag:0};

async function checkStock(item, qty){
    return new Promise(function(resolve, reject) {
        if (stock[item] >= qty){
            setTimeout(()=> resolve(`${qty} ${item}(s) available`), 1000);
        } else {
            setTimeout(() => reject(new Error(`Out of Stock: ${item}`)), 1000);
        }
    });
}

console.log("Checking stock... (then)");
checkStock("pen", 5).then(function(result){
    console.log(result);
})

console.log("Checking stock... (catch)");
checkStock("bag", 5).catch(function(error){
    console.log(error.message);
})

console.log("Checking stock... (finally)");
checkStock("book", 1).finally(console.log("Stock check complete"));

// The order will be somewhat non-deterministic, but the order I had was as follows:
// Checking stock... (then)
// Checking stock... (catch)
// Checking stock... (finally)
// Stock check complete
// 5 pen(s) available
// Out of Stock: bag
// The occurrence of the non-fetch console.logs in order makes sense, as they are not on any delay.
// "Stock check complete" happening next was somewhat surprising, but I think that the order of that
// and the other two is likely to be non-deterministic, and will likely vary from run to run given that
// they are all on the same delay.