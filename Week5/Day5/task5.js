async function login(username){
    console.log(`Logging in ${username}...`);
    return new Promise(function(resolve, reject){
        if (username === undefined || username === "" || username === null) {
            reject(new Error("Empty username!"));
        } else{
            resolve({id: 1, name: username});
        }
    });
}

async function getCart(user) {
    console.log(`Getting cart for ${user}...`);
    return new Promise(function(resolve, reject){
        if (user.id === 1) {
            resolve(["waterBottle", "waterBottle", "basketball", "hoop", "sneakers"]);
        }
    });
}

async function placeOrder(cart) {
    console.log(`Placing order of ${cart}`);
    return new Promise(function(resolve, reject){
        console.log(`Your order: `);
        let numItems = 0;
        cart.forEach(element => {
            numItems++;
            console.log(`${element}`);
        });
        console.log(`Number of Items: ${numItems}`);
        console.log(`Total Price: $${numItems * 5.50}`); // This hypothetical store charges $5.50 for every product
    })
}

login("username")
    .then((result) => getCart(result))
    .then((result => placeOrder(result)))
    .catch((error) => console.log(error.message));

login("")
    .then((result) => getCart(result))
    .then((result => placeOrder(result)))
    .catch((error) => console.log(error.message));