function parseOrder(order){
    let orderObj = JSON.parse(order);
    console.log(`Order from: ${orderObj.customer.name} in ${orderObj.customer.city}:`);
    console.log(`Items:`);
    orderObj.items.map((e) => console.log(`  ${e.item} x ${e.qty} = ₹${e.price * e.qty}`));
    console.log(`Order total: ₹${orderObj.items.reduce((total, nextEle) => total += (nextEle.price * nextEle.qty), 0)}`);
    orderObj.status = "PLACED";
    console.log(JSON.stringify(orderObj, null, 2));
}

const orderJSON = `{"orderId": 1042, "customer": {"name": "Ravi", "city": "Pune"},
  "items": [{"item": "Pen", "price": 20, "qty": 5},
            {"item": "Book", "price": 350, "qty": 2},
            {"item": "Bag", "price": 900, "qty": 1}]}`;

parseOrder(orderJSON);