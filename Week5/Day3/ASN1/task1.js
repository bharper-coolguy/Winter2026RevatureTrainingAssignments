function simpleInterest(principle, roi, timePeriod) {
    // Calculate the interest
    let interest = (principle * roi * timePeriod) / 100;
    // Calculate the total
    let total = principle + interest;
    //Print the simple interest amount and the total amount
    console.log(`Simple interest amount: ${interest}`);
    console.log(`Total amount with interest: ${total}`);
}


// Call the function a couple of times to demonstrate functionality
simpleInterest(1000, 1.2, 5);
simpleInterest(10000, 1.5, 3);