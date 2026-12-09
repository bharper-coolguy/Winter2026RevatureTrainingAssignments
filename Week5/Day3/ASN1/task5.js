function factorial(num) {
    // If the number is equal to or less than 0, the factorial is just 0, for simplicity at least.
    if (num <= 0) {
        return 0;
    }
    // Initialize the total at 1 (starting at zero would make every result also 0 due to multiplication)
    let total = 1;
    // Count down from the given number to 1, multiplying total each time.
    for (num; num > 0; num--) {
        total *= num;
    }
    return total;
}

// Print a couple of examples.
console.log(factorial(3));
console.log(factorial(5));